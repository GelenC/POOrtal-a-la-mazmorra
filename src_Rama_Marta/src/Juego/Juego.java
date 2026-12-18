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
 * @author gelen (y Marta)
 */
public class Juego {
    private Casilla[][] casillas;
    private ArrayList<Personaje> personajes;
    private ArrayList<Enemigo> enemigos;
    private int ronda;
    private Posicion posicionSalida;

    public Juego(Casilla[][] casillas, ArrayList<Personaje> personajes, ArrayList<Enemigo> enemigos, int ronda, Posicion posicionSalida) {
        this.casillas = casillas;
        this.personajes = personajes;
        this.enemigos = enemigos;
        this.ronda = ronda;
        this.posicionSalida = posicionSalida;
    }
    public Juego() {
        this.casillas = new Casilla[8][8];
        this.personajes = new ArrayList<>();
        this.enemigos = new ArrayList<>();
        this.ronda = 1;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                casillas[i][j] = new Casilla(
                        new Posicion(i, j), null, null, false);
            }
        }
    }

    public void gestionarAtaque(Entidad atacante, Entidad objetivo, Arma arma) {
        atacante.atacar(objetivo, arma);
        if (objetivo.getSalud() <= 0) {
            eliminarEntidad(objetivo);
        }
    }
    public void eliminarEntidad(Entidad entidad){
        if (entidad.getCasilla() != null)
            entidad.getCasilla().setEntidad(null);

        if(entidad instanceof Enemigo)
            enemigos.remove(entidad);
        else
            personajes.remove(entidad);
    }
      
    /* (Marta) Método para gestionar las activaciones por turno de los enemigos */
    public void activarEnemigos(){
        for(Enemigo e : enemigos){
            e.activar(personajes, casillas);
        }
        
        for(Personaje p : new ArrayList<Personaje>(personajes)){
            if(p.getSalud() <= 0) eliminarEntidad(p);
        }
    }
    
    public Casilla[][] getCasillas() {
        return casillas;
    }

    public void setCasillas(Casilla[][] casillas) {
        this.casillas = casillas;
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
