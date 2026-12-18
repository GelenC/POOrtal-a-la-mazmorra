/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import Juego.Posicion;
import java.io.Serializable;
import java.util.ArrayList;

/**
 *
 * @author gelen
 */
public class Contenedor implements Serializable {

    private String nombre;
    private Posicion posicion;
    private ArrayList<Objeto> objetos;
    private final boolean temporal;

    public Contenedor(String nombre, Posicion posicion,
            ArrayList<Objeto> objetos) {

        this(nombre, posicion, objetos, false);
    }

    public Contenedor(String nombre, Posicion posicion,
            ArrayList<Objeto> objetos, boolean temporal) {

        this.nombre = nombre;
        this.posicion = posicion;
        this.objetos = objetos;
        this.temporal = temporal;
    }

    public boolean isTemporal() {
        return temporal;
    }

    public boolean contenedorAdyacente(Posicion pos) {
        return posicion.posibleMover(pos);
    }

    public void vaciar() {
        objetos.clear();
    }

    public void anadirObjeto(Objeto objeto) {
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