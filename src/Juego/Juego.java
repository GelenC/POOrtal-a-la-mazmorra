/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.util.*;
import objetos.Arma;
import personajes.*;
import enumeinterfaces.EstadoPartida;
import enumeinterfaces.TipoMunicion;
import logicaArmas.*;
import objetos.*;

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
    private int turno;                  // jugador 1 = 0 ; jugador 2 = 1
    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private final Random random = new Random();
    private static final int UMBRAL_REFUERZOS = 50;
    private ArrayList<String> registro = new ArrayList<>();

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
    
    /* (Marta) Método para gestionar las activaciones por turno de los enemigos */
    public void activarEnemigos(){
        for(Enemigo e : enemigos){
            registro.addAll(e.activarEnemigos(personajes, casillas));
        }
        
        for(Personaje p : new ArrayList<Personaje>(personajes)){    //Creo copia para que no salte excepción
            if(p.getSalud() <= 0) {
                registro.add(p.getNombre() + " derrotado");
                eliminarEntidad(p);
            }
        }
    }
    
    public EstadoPartida getEstado(){
        return estado;
    }

    // (Marta) Método para finalizar la partida
    public void finalizarPartida(EstadoPartida ep){
        if(ep == EstadoPartida.EN_CURSO) return;
        estado = ep;
        if(ep == EstadoPartida.VICTORIA) calcularPuntuacionTotal();
    }
    
    public void comprobarEstadoPartida(){
        if(estado != EstadoPartida.EN_CURSO) return;
        if(esVictoria()) finalizarPartida(EstadoPartida.VICTORIA);
        else if(esDerrota()) finalizarPartida(EstadoPartida.DERROTA);
    }
    
    // (Marta) Métodos para gestionar rondas y turnos
    public void iniciarRonda() {
        turno = 0;
        for (Personaje p : personajes) {
            p.reestablecerAcciones();
        }
    }
    
    private void finalizarRonda(){
        activarEnemigos();
        comprobarEstadoPartida();
        if(estado != EstadoPartida.EN_CURSO) return;
        for(Enemigo nuevoE : generarEnemigos()){
            registro.add("Aparece " + nuevoE.getNombre() + " en (" + nuevoE.getPosicion().getFila() + 
                         "," + nuevoE.getPosicion().getColumna()+ ")");
        }
        ronda++;
        iniciarRonda();
    }

    public Personaje getPersonaje() {
        if (estado != EstadoPartida.EN_CURSO || turno >= personajes.size()) return null;
        return personajes.get(turno);
    }

    public void siguienteTurno() {
        comprobarEstadoPartida();
        if(estado != EstadoPartida.EN_CURSO) return;
        turno++;
        if (turno >= personajes.size()) {
            finalizarRonda();
        }
    }
    
    public ArrayList<String> recogerRegistro(){
        ArrayList<String> copia = new ArrayList<String>(registro);
        registro.clear();   //Vacío original para que no salga dos veces
        return copia;
    }
    
    // OLAYA
    public int calcularPuntuacionTotal() {
        int total = 0;
        for (Personaje p : personajes)
            total += p.calcularPuntuacion();
        return total;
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
            return new Revenants(crearArmaCuerpoACuerpo(1, 2), "Revenant", null);
        if (tirada <= 65)                       // 41-65: 25%
            return new Myrias(crearArmaCuerpoACuerpo(1, 2), "Myria", null);
        if (tirada <= 90)                       // 66-90: 25%
            return new Hellfonts(crearArmaADistancia(), "Hellfont", null);
        return new Trolls(crearArmaCuerpoACuerpo(3, 4), "Troll", null);   // 91-100: 10%
    }

    private ArmaPotencia crearArmaCuerpoACuerpo(int poder, int critico) {
        ArrayList<Coste> costes = new ArrayList<>();
        costes.add(new CosteEnergia(0));        // el arma exige algun coste pero los enemigos no gastan nada asique 0
        return new ArmaPotencia(poder, critico, 1000, false, costes, new CuerpoACuerpo(), "Arma de enemigo");
    }

    private ArmaDestreza crearArmaADistancia() {
        ArrayList<Coste> costes = new ArrayList<>();
        costes.add(new CosteEnergia(0));
        Municion infinita = new Municion(Integer.MAX_VALUE, TipoMunicion.PIEDRAS, "Municion infinita");
        return new ArmaDestreza(2, 3, 1000, false, costes, new ADistancia(2, infinita), "Arma de Hellfont");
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
    
    public String getNombreEquipo(){
        String nombre = "";
        for(Personaje p : personajes){
            if(!nombre.isEmpty()) nombre += " & ";
            nombre += p.getNombre();
        }
    return nombre;
    }
}
