/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import Juego.Posicion;
import java.io.Serializable;
import logicaArmas.Resultado;
import objetos.Arma;

/**
 *
 * @author gelen
 */
public abstract class Entidad implements Serializable {

    private String nombre;
    private int salud;
    private final int saludMaxima;
    private Casilla casilla;
    private int fuerza;
    private int destreza;
    private int habilidadMagica;

    // Constructor original.
    public Entidad(String nombre, int salud, Casilla casilla,
            int fuerza, int destreza, int habilidadMagica) {

        this(nombre, salud, salud, casilla,
                fuerza, destreza, habilidadMagica);
    }

    // Constructor con salud máxima y salud actual.
    public Entidad(String nombre, int saludMaxima, int salud,
            Casilla casilla, int fuerza, int destreza,
            int habilidadMagica) {

        if (saludMaxima <= 0 || salud < 0 || salud > saludMaxima)
            throw new IllegalArgumentException("Salud no válida");

        this.nombre = nombre;
        this.saludMaxima = saludMaxima;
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

    // GETTERS Y SETTERS

    public String getNombre() {
        return nombre;
    }

    public int getSalud() {
        return salud;
    }

    public int getSaludMaxima() {
        return saludMaxima;
    }

    public Casilla getCasilla() {
        return casilla;
    }

    public int getFuerza() {
        return fuerza;
    }

    public int getDestreza() {
        return destreza;
    }

    public int getHabilidadMagica() {
        return habilidadMagica;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setSalud(int salud) {
        this.salud = Math.max(0, Math.min(salud, saludMaxima));
    }

    public void setCasilla(Casilla casilla) {
        this.casilla = casilla;
    }

    public void setFuerza(int fuerza) {
        this.fuerza = fuerza;
    }

    public void setDestreza(int destreza) {
        this.destreza = destreza;
    }

    public void setHabilidadMagica(int habilidadMagica) {
        this.habilidadMagica = habilidadMagica;
    }
}