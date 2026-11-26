/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Inventario;
import Juego.Posicion;
import Juego.Cuadricula;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import logicaArmas.CosteMana;
import logicaArmas.Resultado;
import objetos.Arma;
import objetos.Armadura;

/**
 *
 * @author gelen
 */

/*
FALTA:
    -¿Cuáles son los valores iniciales del personaje al comenzar la partida en: energía-maná-vida-acciones?
    -¿Se especifica que los valores posteriores no pueden superar a los maximos originales? Salud <= SALUD_MAXIMA / NO ESPECIFICO TOPE DE ACCIONES

*/
public class Personaje extends Entidad{
    public static final int ENERGIA_MAXIMA = 5;
    public static final int MANA_MAXIMO = 5;
    public static final int SALUD_MAXIMA = 5;
    
    private int mana;
    private int energia;
    private Inventario inventario;
    private Arma armaDerecha;
    private Arma armaIzquierda;
    private Armadura armadura;
    private int accionesRestantes;

    public Personaje(int mana, int energia, Inventario inventario, Arma armaDerecha, Arma armaIzquierda, Armadura armadura, int accionesRestantes, String nombre, int salud, Posicion posicion, int fuerza, int destreza, int habilidadMagica) {
        super(nombre, salud, posicion, fuerza, destreza, habilidadMagica);
        this.mana = mana;
        this.energia = energia;
        this.inventario = inventario;
        this.armaDerecha = armaDerecha;
        this.armaIzquierda = armaIzquierda;
        this.armadura = armadura;
        this.accionesRestantes = accionesRestantes;
    }

    
    

    
    @Override
    public void mover(Posicion newPos, Cuadricula cuadricula) {
        if(this.getAccionesRestantes()>0 &&
                newPos.existe() &&
                getPosicion().posibleMover(newPos) &&
                cuadricula.getCasillas()[newPos.getFila()][newPos.getColumna()].libre()){
            
            cuadricula.getCasillas()[getPosicion().getFila()][getPosicion().getColumna()].setEntidad(null);
            this.setPosicion(newPos);
            cuadricula.getCasillas()[newPos.getFila()][newPos.getColumna()].setEntidad(this);
            setAccionesRestantes(accionesRestantes-1);
            
        }

    }

    @Override
    public void atacar(Entidad entidad, Arma arma) {
   
    //VERIFICAR SI SE PUEDE ATACAR 
    int costeEnergia = 0;
    int costeMana = 0;
    for (Coste coste : arma.getCoste()) {
        if (coste instanceof CosteEnergia) {
            costeEnergia += coste.getCantidad();
        }  
        else if (coste instanceof CosteMana) {
            costeMana += coste.getCantidad();
        }
    }
    //CONDICIONES
       if(getAccionesRestantes()<=0 || 
               arma.estaRoto() ||
               getEnergia() < costeEnergia || 
               getMana() < costeMana ||
               (arma != armaDerecha && arma != armaIzquierda) ||
               !arma.getAlcance().esAlcanzable(this, entidad) ||
               !(entidad instanceof Enemigo) ){
           return;
       }
       
       
   //LOGICA DE ATAQUE A ENEMIGO 
        Resultado res = arma.calcularResultado(arma.numeroDeDados(this));
        int provSalud=entidad.getSalud();
        int armadura = ((Enemigo) entidad).getValorArmadura();
        
        int danio = Math.max(0, res.getNumImpactos() - armadura);
        entidad.setSalud(Math.max(0, provSalud - danio));
        
        if(entidad.getSalud()==0)
            provSalud=provSalud; //LINEA SOLO PARA NO TENER ERROR
            //INSERTAR METODO EN JUEGO PARA ELIMINAR 
            
     //ACTUALIZAR VALORES DEL PERSONAJE  
            setAccionesRestantes(accionesRestantes-1);
            for(Coste coste: arma.getCoste()){
                coste.ejecutarCoste(this);
            }
            arma.getAlcance().tratarPifia(arma, res);
            if (arma.estaRoto()) {
                if (armaDerecha == arma)
                    armaDerecha = null;
                if (armaIzquierda == arma)
                    armaIzquierda = null;
            }
    }

    public void descansar(){
        if(accionesRestantes>=2){
            this.energia = ENERGIA_MAXIMA;
            this.mana = MANA_MAXIMO;
            if(this.getSalud()<SALUD_MAXIMA)
                this.setSalud(this.getSalud()+1);
            this.accionesRestantes=this.accionesRestantes-2;
        }
        //NO HAY ACCIONES SUFICIENTES
    }
    public void equipar(){
    }
    public void buscar(){
    }
    
  //GETTERS Y SETTERS  

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = mana;
    }

    public int getEnergia() {
        return energia;
    }

    public void setEnergia(int energia) {
        this.energia = energia;
    }

    public Inventario getInventario() {
        return inventario;
    }

    public void setInventario(Inventario inventario) {
        this.inventario = inventario;
    }

    public Arma getArmaDerecha() {
        return armaDerecha;
    }

    public void setArmaDerecha(Arma armaDerecha) {
        this.armaDerecha = armaDerecha;
    }

    public Arma getArmaIzquierda() {
        return armaIzquierda;
    }

    public void setArmaIzquierda(Arma armaIzquierda) {
        this.armaIzquierda = armaIzquierda;
    }

    public Armadura getArmadura() {
        return armadura;
    }

    public void setArmadura(Armadura armadura) {
        this.armadura = armadura;
    }

    public int getAccionesRestantes() {
        return accionesRestantes;
    }

    public void setAccionesRestantes(int accionesRestantes) {
        this.accionesRestantes = accionesRestantes;
    }
   
    
    
}
