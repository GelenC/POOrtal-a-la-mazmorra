/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import Juego.Posicion;
import logicaArmas.Resultado;
import objetos.Arma;

/**
 *
 * @author gelen
 */
public abstract class Entidad {
    private String nombre;
    private int salud;
    private Casilla casilla;
    private int fuerza;
    private int destreza;
    private int habilidadMagica;

    public Entidad(String nombre, int salud, Casilla casilla, int fuerza, int destreza, int habilidadMagica) {
        this.nombre = nombre;
        this.salud = salud;
        this.casilla = casilla;
        this.fuerza = fuerza;
        this.destreza = destreza;
        this.habilidadMagica = habilidadMagica;
    }
    
    /* (Marta) CAMBIO VOID A BOOLEAN */
    public abstract boolean mover(Casilla destino);
    /* (Marta) CAMBIO VOID A RESULTADO */
    public abstract Resultado atacar(Entidad entidad, Arma arma);
    
    public Posicion getPosicion() {
        return casilla.getPosicion();
    }
    //GETTERS Y SETTERS
    public String getNombre(){
        return nombre;
    }
    public int getSalud(){
        return salud;
    }

    public Casilla getCasilla() {
        return casilla;
    }
   
    public int getFuerza(){
        return fuerza;
    }
    public int getDestreza(){
        return destreza;
    }
    public int getHabilidadMagica(){
        return habilidadMagica;
    }
    public void setNombre(String nombre){
        this.nombre=nombre;
    }
    public void setSalud(int salud){
        this.salud=salud;
    }

    public void setCasilla(Casilla casilla) {
        this.casilla = casilla;
    }
    
    public void setFuerza(int fuerza){
        this.fuerza=fuerza;
    }
    public void setDestreza(int destreza){
        this.destreza=destreza;
    }
    public void setHabilidadMagica(int habilidadMagica){
        this.habilidadMagica=habilidadMagica;
    }
}
