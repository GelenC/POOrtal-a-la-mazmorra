package Juego;

import java.util.ArrayList;
import logicaArmas.Alcance;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import logicaArmas.CuerpoACuerpo;
import objetos.Arma;
import objetos.ArmaDestreza;
import objetos.ArmaMagica;
import objetos.ArmaPotencia;
import objetos.Armadura;
import objetos.ArmaduraMagica;
import objetos.Contenedor;
import objetos.Municion;
import objetos.Objeto;
import objetos.Reliquia;
import enumeinterfaces.TipoMunicion;
import personajes.Enemigo;
import personajes.Entidad;
import personajes.Hellfonts;
import personajes.Myrias;
import personajes.Personaje;
import personajes.Revenants;
import personajes.Trolls;

public final class FabricaModelo {

    public static final int ACCIONES_POR_TURNO = 2;

    private FabricaModelo() { }

    public static Arma crearArma(String codigo, String nombre,
            int poder, int critico, int pifias, boolean rota,
            ArrayList<Coste> costes, Alcance alcance,
            int modF, int modD, int modH) {

        switch (codigo) {

            case "AP":
                return new ArmaPotencia(poder, critico, pifias,
                        rota, costes, alcance, nombre);

            case "AD":
                return new ArmaDestreza(poder, critico, pifias,
                        rota, costes, alcance, nombre);

            case "AM":
                return new ArmaMagica(modF, modD, modH,
                        poder, critico, pifias, rota,
                        costes, alcance, nombre);

            default:
                throw new IllegalArgumentException(
                        "Tipo de arma desconocido: " + codigo);
        }
    }

    public static Armadura crearArmadura(String nombre,
            int proteccion) {

        return new Armadura(proteccion, nombre);
    }

    public static Armadura crearArmaduraMagica(String nombre,
            int proteccion, int modF, int modD, int modH) {

        return new ArmaduraMagica(
                modF, modD, modH, proteccion, nombre);
    }

    public static Municion crearMunicion(String nombre,
            TipoMunicion tipo, int cantidad) {

        return new Municion(cantidad, tipo, nombre);
    }

    public static Reliquia crearReliquia(String nombre) {

        return new Reliquia(nombre);
    }

    public static Contenedor crearContenedor(String nombre,
            Posicion posicion) {

        return new Contenedor(
                nombre, posicion, new ArrayList<Objeto>());
    }

    public static void anadirAContenedor(Contenedor contenedor,
            Objeto objeto) {

        contenedor.anadirObjeto(objeto);
    }

    // Método original.
    public static Personaje crearPersonaje(String nombre,
            int salud, int fuerza, int destreza,
            int habilidadMagica, int energia, int mana,
            Casilla casilla) {

        return crearPersonaje(nombre,
                Math.max(Personaje.SALUD_MAXIMA, salud),
                salud, fuerza, destreza, habilidadMagica,
                energia, mana, casilla);
    }

    // Método con salud máxima y salud actual.
    public static Personaje crearPersonaje(String nombre,
            int saludMaxima, int salud,
            int fuerza, int destreza, int habilidadMagica,
            int energia, int mana, Casilla casilla) {

        return new Personaje(
                mana, energia, new Inventario(),
                null, null, null,
                ACCIONES_POR_TURNO,
                nombre, saludMaxima, salud, casilla,
                fuerza, destreza, habilidadMagica);
    }

    public static Enemigo crearEnemigo(String codigo,
            String nombre, Casilla casilla) {

        switch (codigo) {

            case "ER":
                return new Revenants(
                        armaPotenciaBase(), nombre, casilla);

            case "EM":
                return new Myrias(
                        armaPotenciaBase(), nombre, casilla);

            case "EH":
                return new Hellfonts(
                        new ArmaDestreza(
                                1, 1, 1000, false,
                                costeFicticio(),
                                new CuerpoACuerpo(),
                                "Arco infernal"),
                        nombre, casilla);

            case "ET":
                return new Trolls(
                        armaPotenciaBase(), nombre, casilla);

            default:
                throw new IllegalArgumentException(
                        "Tipo de enemigo desconocido: " + codigo);
        }
    }

    private static ArmaPotencia armaPotenciaBase() {

        return new ArmaPotencia(
                1, 1, 1000, false,
                costeFicticio(),
                new CuerpoACuerpo(), "Garras");
    }

    private static ArrayList<Coste> costeFicticio() {

        ArrayList<Coste> costes = new ArrayList<>();

        costes.add(new CosteEnergia(1));

        return costes;
    }

    public static void anadirAInventario(Personaje p, Objeto o) {

        p.getInventario().anadir(o);
    }

    public static boolean equiparArma(Personaje p, Arma arma,
            boolean manoDerecha) {

        if (arma.isRoto()) {
            return false;
        }

        if (manoDerecha) {
            p.setArmaDerecha(arma);
        } else {
            p.setArmaIzquierda(arma);
        }

        return true;
    }

    public static void equiparArmadura(Personaje p,
            Armadura armadura) {

        p.setArmadura(armadura);
    }

    public static void colocar(Entidad e, Casilla c) {

        c.setEntidad(e);
    }

    public static void colocarContenedor(Casilla c, Contenedor k) {

        c.setContenedor(k);
    }

    public static void marcarObstaculo(Casilla c) {

        c.setObstaculo(true);
    }

    public static boolean estaLibre(Casilla c) {

        return c.libre();
    }
}