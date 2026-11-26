/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Posicion;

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
    //private Inventario inventario;
    //private Arma armaDerecha;
    //private Arma armaIzquierda;
    //private Armadura armadura;
    private int accionesRestantes;

    public Personaje(int mana, int energia, int accionesRestantes, String nombre, int salud, Posicion posicion, int fuerza, int destreza, int habilidadMagica) {
        super(nombre, salud, posicion, fuerza, destreza, habilidadMagica);
        this.mana = mana;
        this.energia = energia;
        this.accionesRestantes = accionesRestantes;
    }

    
    @Override
    public void mover(Posicion newPos) {
        /*
        if(cuadricula.casillas[posicion.fila][posicion.columna].libre()){
            this.posicion = newPos;
        }
        */
    }

    @Override
    public void atacar(Entidad entidad) {
        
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

    public int getAccionesRestantes() {
        return accionesRestantes;
    }

    public void setAccionesRestantes(int accionesRestantes) {
        this.accionesRestantes = accionesRestantes;
    }
    
    
    
}
