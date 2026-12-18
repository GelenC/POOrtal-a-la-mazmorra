/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.io.Serializable;

/**
 *
 * @author gelen
 */
public class Posicion implements Serializable{
    private int fila;
    private int columna;

    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public boolean existe(){
        if((getFila()>=0 && getFila()<8) &&
                getColumna()>=0 && getColumna()<8)
            return true;
        return false;
    }
    
    public boolean posibleMover(Posicion posicion){
         return Math.abs(posicion.getFila() - fila) + Math.abs(posicion.getColumna() - columna) == 1;

    }
    
    public int getFila() {
        return fila;
    }

    public void setFila(int fila) {
        this.fila = fila;
    }

    public int getColumna() {
        return columna;
    }

    public void setColumna(int columna) {
        this.columna = columna;
    }
    
    
}
