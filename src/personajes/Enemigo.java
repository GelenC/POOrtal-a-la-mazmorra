package personajes;

import Juego.Casilla;
import Juego.Posicion;
import java.util.ArrayList;
import logicaArmas.Resultado;
import objetos.Arma;
import objetos.Armadura;

/**
 *
 * @author gelen (y Marta) 
 */
public abstract class Enemigo extends Entidad{
    private int valorArmadura;
    private Arma arma;
    private int activacionesPorTurno;

    /* va = valorArmadura; a = arma; apt = activaciconesPorTurno; n = nombre; s = salud; c = casilla; f = fuerza; d = destreza; hm = habilidadMagica */
    public Enemigo(int va, Arma a, int apt, String n, int s, Casilla c, int f, int d, int hm) {
        super(n, s, c, f, d, hm);
        valorArmadura = va;
        arma = a;
        activacionesPorTurno = apt;
    }

    @Override
    public boolean mover(Casilla destino) {
        if(getSalud() > 0 && getCasilla() != null && destino != null && getPosicion().posibleMover(destino.getPosicion()) && destino.libre()){
            getCasilla().setEntidad(null);
            destino.setEntidad(this);
            return true;
        }
        return false;
    }

    @Override
    public Resultado atacar(Entidad e, Arma a) {
        if(getSalud() > 0 && e instanceof Personaje && e.getSalud() > 0 && !a.isRoto() && a.getAlcance().esAlcanzable(this, e)){
            Resultado r = a.calcularResultado(a.numeroDeDados(this));
            int proteccion = 0;
            Armadura armadura = ((Personaje) e).getArmadura();
            if(armadura != null) proteccion = armadura.getPoderProteccion();
            int danno = Math.max(0, r.getNumImpactos() - proteccion);
            e.setSalud(Math.max(0, e.getSalud() - danno));
            a.getAlcance().tratarPifia(a, r);
            return r;
        }
        return null;
    }

    public int getValorArmadura() {
        return valorArmadura;
    }

    public void setValorArmadura(int va) {
        valorArmadura = va;
    }

    public Arma getArma() {
        return arma;
    }

    public void setArma(Arma a) {
        arma = a;
    }

    public int getActivacionesPorTurno() {
        return activacionesPorTurno;
    }

    public void setActivacionesPorTurno(int apt) {
        activacionesPorTurno = apt;
    }
    
    
   /* (Marta) Método auxiliar de activación. Calcula el personaje más cercano */
   private Personaje personajeMasCercano(ArrayList<Personaje> personajes){
       Personaje masCercano = null;
       int menorDistancia = Integer.MAX_VALUE;
       for(Personaje p : personajes){
           if(p.getSalud() > 0){
               int distancia = Math.abs(getPosicion().getFila() - p.getPosicion().getFila()) + 
                           Math.abs(getPosicion().getColumna() - p.getPosicion().getColumna());
               
               if(distancia < menorDistancia){
                   menorDistancia = distancia;
                   masCercano = p;
               }
           }
       }
       return masCercano;
   }
   
   /* (Marta) Método auxiliar de activación. Calcula la casilla más adecuada */
   private Casilla mejorCasilla(Personaje p, Casilla casillas[][]){
       int posiblesCasillas[][] = {{-1,0}, {1,0}, {0,-1}, {0,1}};
       Casilla mejorCasilla = null;
       int menorDistancia = Integer.MAX_VALUE;
       for(int pc[] : posiblesCasillas){
           int fila = getPosicion().getFila() + pc[0];
           int columna = getPosicion().getColumna() + pc[1];
           if(new Posicion(fila, columna).existe() && casillas[fila][columna].libre()){
               int distancia = Math.abs(fila - p.getPosicion().getFila()) +
                               Math.abs(columna - p.getPosicion().getColumna());
               if(distancia < menorDistancia){
                   menorDistancia = distancia;
                   mejorCasilla = casillas[fila][columna];
               }
           }
       }
       return mejorCasilla;
   }
   
   /* (Marta) Método de activación */
   public ArrayList<String> activarEnemigos(ArrayList<Personaje> personajes, Casilla casillas[][]){
       ArrayList<String> registro = new ArrayList<String>();
       for(int i = 0; i < activacionesPorTurno; i++){
           Personaje p = personajeMasCercano(personajes);
           if(p == null) return registro;
           if(arma.getAlcance().esAlcanzable(this, p)){
               Resultado r = atacar(p, arma);
               if(r != null) {
                   registro.add(getNombre() + "ataca a " + p.getNombre() + " --> " + r.getNumImpactos() +
                                " impactos. Salud de " + p.getNombre() + " = " + p.getSalud());
               }
           } else {
               Casilla mc = mejorCasilla(p, casillas);
               if(mc != null && mover(mc)){
                   registro.add(getNombre() + " se mueve a (" + mc.getPosicion().getFila() + "," + 
                                "mc.getPosicion().getColumna()" + ")");
               }
           }
       }
       return registro;
   }
}
