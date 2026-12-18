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
import java.util.Random;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import objetos.ArmaDestreza;
import objetos.ArmaPotencia;
import personajes.Hellfonts;
import personajes.Myrias;
import personajes.Revenants;
import personajes.Trolls;


/**
 *
 * @author gelen
 */
public class Juego {
    private Casilla[][] casillas;
    private ArrayList<Personaje> personajes;
    private ArrayList<Enemigo> enemigos;
    private int ronda;
    private Posicion posicionSalida;
    private final Random random = new Random();
    private static final int UMBRAL_REFUERZOS = 50;
   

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
    
    public int calcularPuntuacionTotal() {
        int total = 0;
        for (Personaje p : personajes)
            total += p.calcularPuntuacion();
        return total;
    }
    
    // Nombre del equipo para el ranking: "Nombre1 & Nombre2" (o solo el nombre si juega uno)
    public String getNombreEquipo(){
        String nombre = "";
        for(Personaje p : personajes){
            if(!nombre.isEmpty()) nombre += " & ";
            nombre += p.getNombre();
        }
        return nombre;
    }
   
    public ArrayList<Enemigo> generarEnemigos() {
        ArrayList<Enemigo> nuevos = new ArrayList<>();      
        // tirada (1-100) + ronda*2: si no supera 50, no aparece nadie
        if (tirarDados() + ronda * 2 <= UMBRAL_REFUERZOS)
            return nuevos;

        // un enemigo por cada jugador que siga en la partida
        int cuantos = personajes.size();
        for (int i = 0; i < cuantos; i++) {
            Casilla casilla = buscarCasillaBordeLibre();
            if (casilla == null)
                break;                          // el borde esta lleno
            Enemigo enemigo = elegirEnemigoAleatorio();
            casilla.setEntidad(enemigo);
            enemigos.add(enemigo);
            nuevos.add(enemigo);                // se devuelven para que la interfaz los muestre
        }
        return nuevos;
    }

    private int tirarDados() {     // valor entre 1 y 100
        return random.nextInt(100) + 1;
    }
    
    private Casilla buscarCasillaBordeLibre() {
        ArrayList<Casilla> candidatas = new ArrayList<>();
        int ultima = casillas.length - 1;
        for (int f = 0; f <= ultima; f++) {
            for (int c = 0; c < casillas[f].length; c++) {
                // borde = primera/última fila o primera/última columna
                boolean esBorde = f == 0 || f == ultima || c == 0 || c == casillas[f].length - 1;
                if (esBorde && casillas[f][c].libre() && !esSalida(casillas[f][c]))  //!esSalida(casillas[f][c] para que no aparezcan enemigos en la casilla de salida
                    candidatas.add(casillas[f][c]);
            }
        }
        if (candidatas.isEmpty())
            return null;
        return candidatas.get(random.nextInt(candidatas.size()));
    }

    private boolean esSalida(Casilla casilla) {
        return posicionSalida != null
            && casilla.getPosicion().getFila() == posicionSalida.getFila()
            && casilla.getPosicion().getColumna() == posicionSalida.getColumna();
    }
    
    private Enemigo elegirEnemigoAleatorio() {
        int tirada = tirarDados();
        if (tirada <= 40)                       // 1-40: 40%
            return new Revenants(crearArmaCuerpoACuerpo(), "Revenant", null);
        if (tirada <= 65)                       // 41-65: 25%
            return new Myrias(crearArmaCuerpoACuerpo(), "Myria", null);
        if (tirada <= 90)                       // 66-90: 25%
            return new Hellfonts(crearArmaADistancia(), "Hellfont", null);
        return new Trolls(crearArmaCuerpoACuerpo(), "Troll", null);   // 91-100: 10%
    }

    // El constructor de cada enemigo fija el poder, el critico, las pifias y el alcance del arma
    private ArmaPotencia crearArmaCuerpoACuerpo() {
        ArrayList<Coste> costes = new ArrayList<>();
        costes.add(new CosteEnergia(0));        // el arma exige algun coste pero los enemigos no gastan nada asique 0
        return new ArmaPotencia(1, 2, 1000, false, costes, null, "Arma de enemigo");
    }

    // El constructor de Hellfonts fija el poder, el critico, las pifias, el alcance y la municion
    private ArmaDestreza crearArmaADistancia() {
        ArrayList<Coste> costes = new ArrayList<>();
        costes.add(new CosteEnergia(0));
        return new ArmaDestreza(1, 2, 1000, false, costes, null, "Arma de enemigo");
    }
    
    // Victoria: un personaje lleva la reliquia y esta en la casilla de salida
    public boolean esVictoria() {
        if (posicionSalida == null)
            return false;
        for (Personaje p : personajes) {
            Casilla casilla = p.getCasilla();
            if (casilla != null && p.getInventario().tieneReliquia() && esSalida(casilla))
                return true;
        }
        return false;
    }

    // Derrota: no queda ningun personaje (los muertos se quitan de la lista)
    public boolean esDerrota() {
        return personajes.isEmpty();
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
