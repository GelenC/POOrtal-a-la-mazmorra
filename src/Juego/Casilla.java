/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.io.Serializable;
import objetos.Contenedor;
import personajes.Entidad;

/**
 *
 * @author gelen
 */
public class Casilla implements Serializable{
    private Posicion posicion;
    private Contenedor contenedor;
    private Entidad entidad;
    private boolean obstaculo;

    public Casilla(Posicion posicion, Contenedor contenedor, Entidad entidad, boolean obstaculo) {
        this.posicion = posicion;
        this.contenedor = contenedor;
        this.entidad = entidad;
        this.obstaculo = obstaculo;
    }

    public boolean libre(){
        if(!this.obstaculo && this.entidad==null && this.contenedor==null)
            return true;
        else
            return false;
    }
 
    public Posicion getPosicion() {
        return posicion;
    }

    public void setPosicion(Posicion posicion) {
        this.posicion = posicion;
    }

    public Contenedor getContenedor() {
        return contenedor;
    }

    public void setContenedor(Contenedor contenedor) {
        this.contenedor = contenedor;
    }

    public Entidad getEntidad() {
        return entidad;
    }

    public void setEntidad(Entidad entidad) {
        if (this.entidad != null) {
        this.entidad.setCasilla(null);
        }
        this.entidad = entidad;
        if (entidad != null) {
            entidad.setCasilla(this);
        }
    }

    public boolean isObstaculo() {
        return obstaculo;
    }

    public void setObstaculo(boolean obstaculo) {
        this.obstaculo = obstaculo;
    }
    
    
}
