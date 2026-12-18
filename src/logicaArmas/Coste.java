/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logicaArmas;

import java.io.Serializable;
import personajes.Personaje;

/**
 *
 * @author gelen
 */
public abstract class Coste implements Serializable{
    private int cantidad;

    public Coste(int cantidad) {
        this.cantidad = cantidad;
    }

    public abstract void ejecutarCoste(Personaje personaje);
    
    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
    
    
}
