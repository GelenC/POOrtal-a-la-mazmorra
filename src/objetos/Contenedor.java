/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import Juego.Posicion;
import java.util.ArrayList;
import java.util.Objects;

/**
 *
 * @author gelen
 */

/*
    CAMBIOS UML:
        -anadirObjeto
        
*/
public class Contenedor {
    private String nombre;
    private Posicion posicion;
    private ArrayList<Objeto> objetos;

    public Contenedor(String nombre, Posicion posicion, ArrayList<Objeto> objetos) {
        this.nombre = nombre;
        this.posicion = posicion;
        this.objetos = objetos;
    }
    
    public boolean contenedorAdyacente(Posicion pos){
        return posicion.posibleMover(pos);
    }
    

    public void vaciar(){
        objetos.clear();
    }
    public void anadirObjeto(Objeto objeto){
        objetos.add(objeto);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public void setPosicion(Posicion posicion) {
        this.posicion = posicion;
    }

    public ArrayList<Objeto> getObjetos() {
        return objetos;
    }

    public void setObjetos(ArrayList<Objeto> objetos) {
        this.objetos = objetos;
    }
    
    
}
