/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import Juego.Inventario;
import enumeinterfaces.ModificadorAtributos;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import logicaArmas.CosteMana;
import logicaArmas.Resultado;
import objetos.Arma;
import objetos.Armadura;
import objetos.Contenedor;
import objetos.Objeto;

/**
 *
 * @author gelen (y Marta)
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
    public static final int ACCIONES_POR_TURNO = 2;
    
    private int mana;
    private int energia;
    private Inventario inventario;
    private Arma armaDerecha;
    private Arma armaIzquierda;
    private Armadura armadura;
    private int accionesRestantes;
    private int puntos;

    public Personaje(int mana, int energia, Inventario inventario, Arma armaDerecha, Arma armaIzquierda, Armadura armadura, int accionesRestantes, String nombre, int salud, Casilla casilla, int fuerza, int destreza, int habilidadMagica) {
        super(nombre, salud, casilla, fuerza, destreza, habilidadMagica);
        this.mana = mana;
        this.energia = energia;
        this.inventario = inventario;
        this.armaDerecha = armaDerecha;
        this.armaIzquierda = armaIzquierda;
        this.armadura = armadura;
        this.accionesRestantes = accionesRestantes;
    }

    /* (Marta) CAMBIO VOID A BOOLEAN */
    @Override
    public boolean mover(Casilla destino) {
        
        if(this.getAccionesRestantes()>0 &&
                destino !=null &&
                getPosicion().posibleMover(destino.getPosicion()) &&
                destino.libre()){
            
            getCasilla().setEntidad(null);
            destino.setEntidad(this);
            setAccionesRestantes(accionesRestantes-1);   
            return true;
        }
        return false;
    }

    /* (Marta) CAMBIO VOID A RESULTADO. He añadido también return null y return res */
    @Override
    public Resultado atacar(Entidad entidad, Arma arma) {
   
    //VERIFICAR SI SE PUEDE ATACAR 
    if (arma == null ||
        !(entidad instanceof Enemigo) ||
        entidad.getSalud() <= 0 ||
        getAccionesRestantes() <= 0) {
            return null;
}
    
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
       if(arma.isRoto() ||
            getEnergia() < costeEnergia || 
            getMana() < costeMana ||
            (arma != armaDerecha && arma != armaIzquierda) ||
            !arma.getAlcance().esAlcanzable(this, entidad)){
                return null;
       }
       
       
   //LOGICA DE ATAQUE A ENEMIGO 
        Resultado res = arma.calcularResultado(arma.numeroDeDados(this));
        int provSalud=entidad.getSalud();
        int armadura = ((Enemigo) entidad).getValorArmadura();
        
        int danio = Math.max(0, res.getNumImpactos() - armadura);
        entidad.setSalud(Math.max(0, provSalud - danio));

            
     //ACTUALIZAR VALORES DEL PERSONAJE  
            setAccionesRestantes(accionesRestantes-1);
            for(Coste coste: arma.getCoste()){
                coste.ejecutarCoste(this);
            }
            arma.getAlcance().tratarPifia(arma, res);
            if (arma.isRoto()) {
                if (armaDerecha == arma)
                    armaDerecha = null;
                if (armaIzquierda == arma)
                    armaIzquierda = null;
            }
        return res;
    }

    public void descansar(){
        if(accionesRestantes>=1){
            this.energia = ENERGIA_MAXIMA;
            this.mana = MANA_MAXIMO;
            if(this.getSalud()<SALUD_MAXIMA)
                this.setSalud(this.getSalud()+1);
            this.accionesRestantes=this.accionesRestantes-1;
        }
    }
    public void equipar(Objeto objeto, boolean manoDerecha){
        if(getAccionesRestantes()<=0 ||
            !inventario.buscar(objeto))
                return;
        
        if(objeto instanceof Arma){
            if(((Arma) objeto).isRoto())
                return;
            if (objeto == armaDerecha || objeto == armaIzquierda)
                return;
            if(manoDerecha)
                armaDerecha = (Arma)objeto;
            else
                armaIzquierda = (Arma)objeto;
        }
        else if(objeto instanceof Armadura){
            armadura = (Armadura) objeto;
        }
        else
            return;
        setAccionesRestantes(accionesRestantes - 1);
    }
    
    public void buscar(Contenedor contenedor){
        if(contenedor == null ||
           contenedor.getObjetos().isEmpty() ||
           getAccionesRestantes()<=0 ||
           !contenedor.contenedorAdyacente(getPosicion()))
                return;
        
        for(Objeto c: contenedor.getObjetos()){
            inventario.anadir(c);
        }
        contenedor.vaciar();
        accionesRestantes--;
        
    }
    
    // (Marta) Método para reestablecer las acciones de los personajes
    public void reestablecerAcciones(){
        accionesRestantes = ACCIONES_POR_TURNO;
    }

   //GETTERS SOBREESCRITOS

    @Override
    public int getHabilidadMagica() {
       int habMagica = super.getHabilidadMagica();
       if (armadura instanceof ModificadorAtributos)
            habMagica += ((ModificadorAtributos) armadura).getModificadorHabilidadMagica();

        if (armaDerecha instanceof ModificadorAtributos)
            habMagica += ((ModificadorAtributos) armaDerecha).getModificadorHabilidadMagica();
        if (armaIzquierda instanceof ModificadorAtributos)
            habMagica += ((ModificadorAtributos) armaIzquierda).getModificadorHabilidadMagica();

        return habMagica;
    }

    @Override
    public int getDestreza() {
        int destreza = super.getDestreza();
        if (armadura instanceof ModificadorAtributos)
            destreza += ((ModificadorAtributos) armadura).getModificadorDestreza();
        if (armaDerecha instanceof ModificadorAtributos)
            destreza += ((ModificadorAtributos) armaDerecha).getModificadorDestreza();
        if (armaIzquierda instanceof ModificadorAtributos)
            
            destreza += ((ModificadorAtributos) armaIzquierda).getModificadorDestreza();
        return destreza;
    }

    @Override
    public int getFuerza() {
       int fuerza = super.getFuerza();
        if (armadura instanceof ModificadorAtributos)
            fuerza += ((ModificadorAtributos) armadura).getModificadorFuerza();
        if (armaDerecha instanceof ModificadorAtributos)
            fuerza += ((ModificadorAtributos) armaDerecha).getModificadorFuerza();
        if (armaIzquierda instanceof ModificadorAtributos)
            fuerza += ((ModificadorAtributos) armaIzquierda).getModificadorFuerza();
        return fuerza;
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
    
    // (Marta) Para guardar la puntuación de cada personaje
    public int getPuntos(){
        return puntos;
    }
    
    // (Olaya) PUNTUACION
    public int calcularPuntuacion() {
        this.puntos = inventario.ValorTotal();
        return puntos;
    }

   
    
    
}
