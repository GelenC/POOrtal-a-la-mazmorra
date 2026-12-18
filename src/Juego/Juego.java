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
import java.io.Serializable;
import java.io.IOException;
import logicaArmas.*;
import objetos.*;

/**
 *
 * @author gelen y Marta
 */
public class Juego implements Serializable {

    private Casilla[][] casillas;
    private ArrayList<Personaje> personajes;
    private ArrayList<Enemigo> enemigos;
    private int ronda;
    private Posicion posicionSalida;
    private int turno; // jugador 1 = 0 ; jugador 2 = 1

    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private final Random random = new Random();
    private static final int UMBRAL_REFUERZOS = 50;
    private ArrayList<String> registro = new ArrayList<>();

    // DATOS DE LA PARTIDA PARA EL RANKING
    private final UUID idPartida = UUID.randomUUID();
    private final ArrayList<Personaje> participantes = new ArrayList<>();
    private int puntuacionFinal;
    private String nombreEquipoFinal;

    public Juego(Casilla[][] casillas,
            ArrayList<Personaje> personajes,
            ArrayList<Enemigo> enemigos,
            int ronda, Posicion posicionSalida) {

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

    // GESTION DE ATAQUES

    public Resultado gestionarAtaque(
            Entidad atacante, Entidad objetivo, Arma arma) {

        if (!(atacante instanceof Personaje) ||
                !puedeActuar((Personaje) atacante) ||
                objetivo == null ||
                arma == null ||
                atacante == objetivo ||
                atacante.getSalud() <= 0 ||
                objetivo.getSalud() <= 0 ||
                atacante.getCasilla() == null ||
                objetivo.getCasilla() == null ||
                !(objetivo instanceof Enemigo) ||
                !enemigos.contains(objetivo) ||
                !casillaDelTablero(objetivo.getCasilla())) {

            return null;
        }

        // Ejecutar el ataque y recoger el resultado
        Resultado res = atacante.atacar(objetivo, arma);

        // El ataque no se ha podido realizar
        if (res == null) {
            return null;
        }

        // Eliminar al objetivo si ha muerto
        if (objetivo.getSalud() <= 0) {
            eliminarEntidad(objetivo);
        }

        comprobarEstadoPartida();

        return res;
    }

    // GESTION DE ACCIONES DEL PERSONAJE ACTUAL

    private boolean casillaDelTablero(Casilla casilla) {

        if (casilla == null || casilla.getPosicion() == null)
            return false;

        Posicion pos = casilla.getPosicion();

        return pos.existe()
                && casillas[pos.getFila()][pos.getColumna()] == casilla;
    }

    private boolean puedeActuar(Personaje personaje) {

        return personaje != null
                && personaje == getPersonaje()
                && personaje.getSalud() > 0
                && personaje.getAccionesRestantes() > 0
                && casillaDelTablero(personaje.getCasilla());
    }

    public boolean gestionarMovimiento(
            Personaje personaje, Casilla destino) {

        if (!puedeActuar(personaje) || !casillaDelTablero(destino))
            return false;

        boolean realizado = personaje.mover(destino);

        if (realizado)
            comprobarEstadoPartida();

        return realizado;
    }

    public boolean gestionarDescanso(Personaje personaje) {

        if (!puedeActuar(personaje))
            return false;

        boolean realizado = personaje.descansar();

        if (realizado)
            comprobarEstadoPartida();

        return realizado;
    }

    public boolean gestionarEquipamiento(
            Personaje personaje, Objeto objeto, boolean manoDerecha) {

        if (!puedeActuar(personaje))
            return false;

        boolean realizado = personaje.equipar(objeto, manoDerecha);

        if (realizado)
            comprobarEstadoPartida();

        return realizado;
    }

    public boolean gestionarBusqueda(
            Personaje personaje, Contenedor contenedor) {

        if (!puedeActuar(personaje) ||
                contenedor == null ||
                contenedor.getPosicion() == null ||
                !contenedor.getPosicion().existe())
            return false;

        Posicion pos = contenedor.getPosicion();

        if (casillas[pos.getFila()][pos.getColumna()]
                .getContenedor() != contenedor)
            return false;

        boolean realizado = personaje.buscar(contenedor);

        if (realizado) {

            // Eliminar los contenedores temporales al vaciarlos.
            if (contenedor.isTemporal() &&
                    contenedor.getObjetos().isEmpty()) {

                casillas[pos.getFila()][pos.getColumna()]
                        .setContenedor(null);
            }

            comprobarEstadoPartida();
        }

        return realizado;
    }

    public void eliminarEntidad(Entidad entidad) {

        if (entidad == null)
            return;

        // Conservar los participantes antes de retirar
        // a un personaje derrotado.
        actualizarParticipantes();

        // Guardamos la casilla antes de eliminar la entidad.
        Casilla casilla = entidad.getCasilla();

        if (casilla != null && casilla.getEntidad() == entidad)
            casilla.setEntidad(null);

        if (entidad instanceof Enemigo) {

            enemigos.remove(entidad);

        } else if (personajes.remove(entidad) &&
                entidad.getSalud() <= 0) {

            recuperarReliquia((Personaje) entidad, casilla);
        }
    }

    // RECUPERACION DE LA RELIQUIA

    // Evita que la reliquia desaparezca al morir su portador.
    private void recuperarReliquia(
            Personaje derrotado, Casilla casilla) {

        Personaje superviviente = null;

        for (Personaje p : personajes) {

            if (p.getSalud() > 0) {
                superviviente = p;
                break;
            }
        }

        // Si no quedan supervivientes, la partida termina.
        if (superviviente == null)
            return;

        Inventario inventario = derrotado.getInventario();

        ArrayList<Objeto> reliquias = new ArrayList<>();

        // Retirar la reliquia del inventario del derrotado
        // para evitar duplicar su puntuación.

        for (Objeto objeto :
                new ArrayList<>(inventario.getInventario())) {

            if (objeto instanceof Reliquia) {

                inventario.eliminar(objeto);
                reliquias.add(objeto);
            }
        }

        if (reliquias.isEmpty())
            return;

        // Colocar la reliquia en un contenedor temporal.

        if (casillaDelTablero(casilla) &&
                casilla.libre() &&
                !esSalida(casilla)) {

            Contenedor contenedor = new Contenedor(
                    "Reliquia recuperable",
                    casilla.getPosicion(),
                    reliquias,
                    true);

            casilla.setContenedor(contenedor);

        } else {

            // No bloquear el portal ni perder la reliquia
            // si no existe una casilla disponible.

            for (Objeto objeto : reliquias)
                superviviente.getInventario().anadir(objeto);
        }
    }

    // GETTERS Y SETTERS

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

    /* (Marta) Método para gestionar las activaciones por turno
       de los enemigos */

    public void activarEnemigos() {

        if (estado != EstadoPartida.EN_CURSO ||
                turno < personajes.size())
            return;

        for (Enemigo e : enemigos) {

            // Juego procesa inmediatamente las derrotas.
            registro.addAll(e.activarEnemigos(
                    personajes, casillas, this::eliminarEntidad));

            // Comprobación adicional de personajes derrotados.

            for (Personaje p : new ArrayList<Personaje>(personajes)) {

                if (p.getSalud() <= 0) {

                    registro.add(p.getNombre() + " derrotado");
                    eliminarEntidad(p);
                }
            }

            comprobarEstadoPartida();

            if (estado != EstadoPartida.EN_CURSO)
                return;
        }
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    // (Marta) Método para finalizar la partida
    // Se añade el cálculo de la puntuación y el ranking.

    public void finalizarPartida(EstadoPartida ep) {

        if (estado != EstadoPartida.EN_CURSO ||
                ep == null ||
                ep == EstadoPartida.EN_CURSO)
            return;

        actualizarParticipantes();

        nombreEquipoFinal = getNombreEquipo();

        if (ep == EstadoPartida.VICTORIA)
            puntuacionFinal = calcularPuntuacionTotal();
        else
            puntuacionFinal = 0;

        estado = ep;

        // Solo una misión completada con éxito entra en el ranking.
        if (estado == EstadoPartida.VICTORIA)
            guardarResultadoRanking();
    }

    public void comprobarEstadoPartida() {

        if (estado != EstadoPartida.EN_CURSO)
            return;

        if (esVictoria())
            finalizarPartida(EstadoPartida.VICTORIA);

        else if (esDerrota())
            finalizarPartida(EstadoPartida.DERROTA);
    }

    // (Marta) Métodos para gestionar rondas y turnos

    public void iniciarRonda() {

        if (estado != EstadoPartida.EN_CURSO)
            return;

        actualizarParticipantes();

        turno = 0;

        for (Personaje p : personajes) {
            p.reestablecerAcciones();
        }
    }

    private void finalizarRonda() {

        activarEnemigos();
        comprobarEstadoPartida();

        if (estado != EstadoPartida.EN_CURSO)
            return;

        for (Enemigo nuevoE : generarEnemigos()) {

            registro.add("Aparece " + nuevoE.getNombre() + " en ("
                    + nuevoE.getPosicion().getFila() + ","
                    + nuevoE.getPosicion().getColumna() + ")");
        }

        ronda++;

        iniciarRonda();
    }

    public Personaje getPersonaje() {

        if (estado != EstadoPartida.EN_CURSO ||
                turno < 0 ||
                turno >= personajes.size())
            return null;

        return personajes.get(turno);
    }

    // Finalizar el turno solo cuando se hayan gastado sus dos acciones.

    public boolean siguienteTurno() {

        comprobarEstadoPartida();

        Personaje actual = getPersonaje();

        if (actual == null || actual.getAccionesRestantes() > 0)
            return false;

        turno++;

        if (turno >= personajes.size()) {
            finalizarRonda();
        }

        return true;
    }

    public ArrayList<String> recogerRegistro() {

        ArrayList<String> copia = new ArrayList<String>(registro);

        registro.clear(); // Vacío original para que no salga dos veces

        return copia;
    }

    // OLAYA - PUNTUACION Y RANKING

    // Conserva una lista de todos los participantes,
    // incluso si posteriormente son derrotados.

    private void actualizarParticipantes() {

        for (Personaje p : personajes) {

            if (!participantes.contains(p))
                participantes.add(p);
        }
    }

    public ArrayList<Personaje> getParticipantes() {

        actualizarParticipantes();

        return new ArrayList<>(participantes);
    }

    public int calcularPuntuacionTotal() {

        if (estado != EstadoPartida.EN_CURSO)
            return puntuacionFinal;

        actualizarParticipantes();

        int total = 0;

        for (Personaje p : participantes)
            total += p.calcularPuntuacion();

        return total;
    }

    public int getPuntuacionFinal() {
        return puntuacionFinal;
    }

    public UUID getIdPartida() {
        return idPartida;
    }

    // Guardar automáticamente el resultado de una victoria.
    // Se puede volver a llamar si falla el almacenamiento.

    public boolean guardarResultadoRanking() {

        if (estado != EstadoPartida.VICTORIA)
            return false;

        Ranking ranking = new Ranking();

        try {

            ranking.cargarRanking(Ranking.RUTA_ARCHIVO);

            if (ranking.registrarPartida(
                    idPartida, nombreEquipoFinal, puntuacionFinal)) {

                ranking.guardarRanking(Ranking.RUTA_ARCHIVO);
            }

            return true;

        } catch (IOException e) {

            registro.add(
                    "No se pudo guardar el ranking: " + e.getMessage());

            return false;
        }
    }

    // GENERACION DE ENEMIGOS

    public ArrayList<Enemigo> generarEnemigos() {

        ArrayList<Enemigo> nuevos = new ArrayList<>();

        // Tirada (1-100) + ronda*2:
        // si no supera 50, no aparece nadie.
        if (tirarDados() + ronda * 2 <= UMBRAL_REFUERZOS)
            return nuevos;

        // Un enemigo por cada jugador que siga en la partida.
        int cuantos = personajes.size();

        for (int i = 0; i < cuantos; i++) {

            Casilla casilla = buscarCasillaBordeLibre();

            if (casilla == null)
                break; // El borde está lleno.

            Enemigo enemigo = elegirEnemigoAleatorio();

            casilla.setEntidad(enemigo);

            enemigos.add(enemigo);

            nuevos.add(enemigo); // Para que la interfaz los muestre.
        }

        return nuevos;
    }

    private int tirarDados() {
        return random.nextInt(100) + 1;
    }

    private Casilla buscarCasillaBordeLibre() {

        ArrayList<Casilla> candidatas = new ArrayList<>();

        int ultima = casillas.length - 1;

        for (int f = 0; f <= ultima; f++) {
            for (int c = 0; c < casillas[f].length; c++) {

                // Borde = primera/última fila o columna.
                boolean esBorde = f == 0 || f == ultima ||
                        c == 0 || c == casillas[f].length - 1;

                if (esBorde &&
                        casillas[f][c].libre() &&
                        !esSalida(casillas[f][c])) {

                    candidatas.add(casillas[f][c]);
                }
            }
        }

        if (candidatas.isEmpty())
            return null;

        return candidatas.get(random.nextInt(candidatas.size()));
    }

    private boolean esSalida(Casilla casilla) {

        return posicionSalida != null
                && casilla.getPosicion().getFila()
                == posicionSalida.getFila()
                && casilla.getPosicion().getColumna()
                == posicionSalida.getColumna();
    }

    private Enemigo elegirEnemigoAleatorio() {

        int tirada = tirarDados();

        if (tirada <= 40) // 40%
            return new Revenants(
                    crearArmaCuerpoACuerpo(1, 2), "Revenant", null);

        if (tirada <= 65) // 25%
            return new Myrias(
                    crearArmaCuerpoACuerpo(1, 2), "Myria", null);

        if (tirada <= 90) // 25%
            return new Hellfonts(
                    crearArmaADistancia(), "Hellfont", null);

        return new Trolls(
                crearArmaCuerpoACuerpo(3, 4), "Troll", null); // 10%
    }

    private ArmaPotencia crearArmaCuerpoACuerpo(
            int poder, int critico) {

        ArrayList<Coste> costes = new ArrayList<>();

        // Los enemigos no gastan energía.
        costes.add(new CosteEnergia(0));

        return new ArmaPotencia(
                poder, critico, 1000, false, costes,
                new CuerpoACuerpo(), "Arma de enemigo");
    }

    private ArmaDestreza crearArmaADistancia() {

        ArrayList<Coste> costes = new ArrayList<>();

        costes.add(new CosteEnergia(0));

        Municion infinita = new Municion(
                Integer.MAX_VALUE,
                TipoMunicion.PIEDRAS,
                "Municion infinita");

        return new ArmaDestreza(
                2, 3, 1000, false, costes,
                new ADistancia(2, infinita), "Arma de Hellfont");
    }

    // Victoria: un personaje lleva la reliquia y está en la salida.

    public boolean esVictoria() {

        if (posicionSalida == null)
            return false;

        for (Personaje p : personajes) {

            Casilla casilla = p.getCasilla();

            if (casilla != null &&
                    p.getInventario().tieneReliquia() &&
                    esSalida(casilla))
                return true;
        }

        return false;
    }

    // Derrota: no queda ningún personaje.

    public boolean esDerrota() {
        return personajes.isEmpty();
    }

    public String getNombreEquipo() {

        if (nombreEquipoFinal != null)
            return nombreEquipoFinal;

        actualizarParticipantes();

        String nombre = "";

        for (Personaje p : participantes) {

            if (!nombre.isEmpty())
                nombre += " & ";

            nombre += p.getNombre();
        }

        return nombre;
    }
}