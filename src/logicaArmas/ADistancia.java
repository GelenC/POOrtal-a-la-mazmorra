/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logicaArmas;

import Juego.Inventario;
import Juego.Posicion;
import objetos.Arma;
import objetos.Municion;
import personajes.Entidad;
import personajes.Personaje;

/**
 *
 * @author gelen
 */
public class ADistancia extends Alcance {

    private int distanciaMaxima;
    private Municion municion;

    public ADistancia(int distanciaMaxima, Municion municion) {

        if (distanciaMaxima <= 1)

            throw new IllegalArgumentException(
                    "El alcance a distancia debe ser mayor que uno");

        if (municion == null)

            throw new IllegalArgumentException(
                    "El arma a distancia necesita un tipo de munición");

        this.distanciaMaxima = distanciaMaxima;
        this.municion = municion;
    }

    // CARGAR MUNICIÓN AUTOMÁTICAMENTE

    public boolean cargarMunicion(Inventario inventario) {

        if (municion == null || inventario == null)
            return false;

        // Si el arma todavía tiene munición,
        // seguimos utilizando la misma instancia.

        if (municion.getCantidad() > 0)
            return true;

        // Si la munición se ha agotado,
        // buscamos otra del mismo tipo en el inventario.

        Municion disponible = inventario.buscarMunicion(
                municion.getTipo());

        if (disponible == null)
            return false;

        this.municion = disponible;

        return true;
    }

    // TRATAR PIFIAS

    @Override
    public void tratarPifia(Arma arma, Resultado res) {

        if (res.getNumPifias() > arma.getValorPifias()) {

            municion.setCantidad(municion.getCantidad() - 1);
        }
    }

    // COMPROBAR SI EL OBJETIVO ES ALCANZABLE

    @Override
    public boolean esAlcanzable(Entidad atacante, Entidad objetivo) {

        if (atacante == null ||
                objetivo == null ||
                atacante.getCasilla() == null ||
                objetivo.getCasilla() == null ||
                municion == null)

            return false;

        return esAlcanzableDesde(
                atacante.getPosicion(), atacante, objetivo);
    }

    // Comprueba si se puede atacar desde una posición determinada.
    // Permite calcular rutas sin mover realmente a la entidad.

    public boolean esAlcanzableDesde(
            Posicion origen, Entidad atacante, Entidad objetivo) {

        if (origen == null ||
                atacante == null ||
                objetivo == null ||
                objetivo.getCasilla() == null ||
                municion == null)

            return false;

        int filas = Math.abs(objetivo.getPosicion().getFila()
                - origen.getFila());

        int columnas = Math.abs(objetivo.getPosicion().getColumna()
                - origen.getColumna());

        // DISTANCIA MANHATTAN

        int distancia = filas + columnas;

        // Comprobar si el objetivo está dentro del alcance.

        if (distancia <= 0 || distancia > distanciaMaxima)
            return false;

        // El arma todavía dispone de munición.

        if (municion.getCantidad() > 0)
            return true;

        // Si no tiene munición, comprobar si el personaje
        // dispone de otra instancia compatible en su inventario.

        if (atacante instanceof Personaje) {

            Personaje personaje = (Personaje) atacante;

            return personaje.getInventario() != null &&
                    personaje.getInventario()
                            .buscarMunicion(municion.getTipo()) != null;
        }

        return false;
    }
}