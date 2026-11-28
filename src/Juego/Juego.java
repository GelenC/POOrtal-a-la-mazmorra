/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.util.ArrayList;
import objetos.Arma;
import personajes.Enemigo;
import personajes.Entidad;
import personajes.Personaje;

/**
 *
 * @author gelen
 */
public class Juego {
    private Cuadricula cuadricula;
    private ArrayList<Personaje> personajes;
    private ArrayList<Enemigo> enemigos;
    private int ronda;
    private Posicion posicionSalida;

    public Juego(Cuadricula cuadricula, ArrayList<Personaje> personajes, ArrayList<Enemigo> enemigos, int ronda, Posicion posicionSalida) {
        this.cuadricula = cuadricula;
        this.personajes = personajes;
        this.enemigos = enemigos;
        this.ronda = ronda;
        this.posicionSalida = posicionSalida;
    }

    public Juego() {
    }
    

    public void gestionarAtaque(Entidad atacante, Entidad objetivo, Arma arma) {
        atacante.atacar(objetivo, arma);
        if (objetivo.getSalud() <= 0) {
            eliminarEntidad(objetivo);
        }
    }
    public void eliminarEntidad(Entidad entidad){
        int filaE = entidad.getPosicion().getFila();
        int columnaE= entidad.getPosicion().getColumna();
        
        cuadricula.getCasillas()[filaE][columnaE].setEntidad(null);
        
        if(entidad instanceof Enemigo)
            enemigos.remove(entidad);
        else
            personajes.remove(entidad);
        
    }
    
    public Cuadricula getCuadricula() {
        return cuadricula;
    }

    public void setCuadricula(Cuadricula cuadricula) {
        this.cuadricula = cuadricula;
    }

    public ArrayList<Personaje> getPersonajes() {
        return personajes;
    }

    public void setPersonajes(ArrayList<Personaje> personajes) {
        this.personajes = personajes;
    }

    public ArrayList<Enemigo> getEnemigos() {
        return enemigos;
    }

    public void setEnemigos(ArrayList<Enemigo> enemigos) {
        this.enemigos = enemigos;
    }

    public int getRonda() {
        return ronda;
    }

    public void setRonda(int ronda) {
        this.ronda = ronda;
    }

    public Posicion getPosicionSalida() {
        return posicionSalida;
    }

    public void setPosicionSalida(Posicion posicionSalida) {
        this.posicionSalida = posicionSalida;
    }
    
    
}
