/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Cuadricula;
import Juego.Posicion;
import objetos.Arma;

/**
 *
 * @author gelen
 */
public abstract class Entidad {
    private String nombre;
    private int salud;
    private Posicion posicion;
    private int fuerza;
    private int destreza;
    private int habilidadMagica;
    
    public Entidad(String nombre, int salud,Posicion posicion, int fuerza, int destreza, int habilidadMagica) {
        this.nombre = nombre;
        this.salud = salud;
        this.posicion = posicion;
        this.fuerza = fuerza;
        this.destreza = destreza;
        this.habilidadMagica = habilidadMagica;
    }

    public abstract void mover(Posicion newPos, Cuadricula cuadricula);
    public abstract void atacar(Entidad entidad, Arma arma);
 
    //GETTERS Y SETTERS
    public String getNombre(){
        return nombre;
    }
    public int getSalud(){
        return salud;
    }
    public Posicion getPosicion(){
    return posicion;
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
    public void setPosicion(Posicion posicion){
        this.posicion = posicion;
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
