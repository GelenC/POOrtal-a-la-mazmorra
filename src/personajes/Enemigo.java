package personajes;

import Juego.Casilla;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.function.Consumer;
import logicaArmas.ADistancia;
import logicaArmas.Resultado;
import objetos.Arma;
import objetos.Armadura;

/**
 *
 * @author gelen y Marta
 */
public abstract class Enemigo extends Entidad {

    private int valorArmadura;
    private Arma arma;
    private int activacionesPorTurno;

    /* va = valorArmadura; a = arma; apt = activacionesPorTurno;
       n = nombre; s = salud; c = casilla;
       f = fuerza; d = destreza; hm = habilidadMagica */

    public Enemigo(int va, Arma a, int apt, String n,
            int s, Casilla c, int f, int d, int hm) {

        super(n, s, c, f, d, hm);

        valorArmadura = va;
        arma = a;
        activacionesPorTurno = apt;
    }

    @Override
    public boolean mover(Casilla destino) {

        if (getSalud() > 0 &&
                getCasilla() != null &&
                destino != null &&
                getPosicion().posibleMover(destino.getPosicion()) &&
                destino.libre()) {

            getCasilla().setEntidad(null);
            destino.setEntidad(this);

            return true;
        }

        return false;
    }

    @Override
    public Resultado atacar(Entidad e, Arma a) {

        if (getSalud() > 0 &&
                getCasilla() != null &&
                e instanceof Personaje &&
                e.getSalud() > 0 &&
                e.getCasilla() != null &&
                a != null &&
                a == arma &&
                !a.isRoto() &&
                a.getAlcance() != null &&
                a.getAlcance().esAlcanzable(this, e)) {

            Resultado r = a.calcularResultado(a.numeroDeDados(this));

            int proteccion = 0;

            Armadura armadura = ((Personaje) e).getArmadura();

            if (armadura != null)
                proteccion = armadura.getPoderProteccion();

            int danno = Math.max(0, r.getNumImpactos() - proteccion);

            e.setSalud(Math.max(0, e.getSalud() - danno));

            a.getAlcance().tratarPifia(a, r);

            return r;
        }

        return null;
    }

    // GETTERS Y SETTERS

    public int getValorArmadura() {
        return valorArmadura;
    }

    public void setValorArmadura(int va) {
        valorArmadura = va;
    }

    public Arma getArma() {
        return arma;
    }

    public void setArma(Arma a) {
        arma = a;
    }

    public int getActivacionesPorTurno() {
        return activacionesPorTurno;
    }

    public void setActivacionesPorTurno(int apt) {
        activacionesPorTurno = apt;
    }

    // BUSCAR PERSONAJES QUE ESTÉN DENTRO DEL ALCANCE

    private Personaje personajeAlcanzableDesde(
            Casilla origen, ArrayList<Personaje> personajes) {

        Personaje objetivo = null;

        int menorDistancia = Integer.MAX_VALUE;

        for (Personaje p : personajes) {

            if (p.getSalud() <= 0 || p.getCasilla() == null)
                continue;

            boolean alcanzable;

            if (arma.getAlcance() instanceof ADistancia) {

                ADistancia alcance = (ADistancia) arma.getAlcance();

                alcanzable = alcance.esAlcanzableDesde(
                        origen.getPosicion(), this, p);

            } else {

                alcanzable = origen.getPosicion()
                        .posibleMover(p.getPosicion());
            }

            if (alcanzable) {

                int distancia =
                        Math.abs(origen.getPosicion().getFila()
                                - p.getPosicion().getFila()) +
                        Math.abs(origen.getPosicion().getColumna()
                                - p.getPosicion().getColumna());

                if (distancia < menorDistancia) {

                    menorDistancia = distancia;
                    objetivo = p;
                }
            }
        }

        return objetivo;
    }

    // BFS: BUSCAR LA CASILLA DE ATAQUE ACCESIBLE MÁS CERCANA

    private Casilla mejorCasilla(
            ArrayList<Personaje> personajes, Casilla[][] casillas) {

        int[][] direcciones = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
        };

        boolean[][] visitadas =
                new boolean[casillas.length][casillas[0].length];

        Casilla[][] primerPaso =
                new Casilla[casillas.length][casillas[0].length];

        ArrayDeque<Casilla> pendientes = new ArrayDeque<>();

        Casilla origen = getCasilla();

        int filaOrigen = origen.getPosicion().getFila();
        int columnaOrigen = origen.getPosicion().getColumna();

        visitadas[filaOrigen][columnaOrigen] = true;

        pendientes.addLast(origen);

        while (!pendientes.isEmpty()) {

            Casilla actual = pendientes.removeFirst();

            int f = actual.getPosicion().getFila();
            int c = actual.getPosicion().getColumna();

            // Comprobar si desde esta casilla podemos atacar
            // a algún personaje.

            if (actual != origen &&
                    personajeAlcanzableDesde(actual, personajes) != null)

                return primerPaso[f][c];

            // Explorar las casillas adyacentes.

            for (int[] direccion : direcciones) {

                int nf = f + direccion[0];
                int nc = c + direccion[1];

                if (nf >= 0 &&
                        nf < casillas.length &&
                        nc >= 0 &&
                        nc < casillas[nf].length &&
                        !visitadas[nf][nc] &&
                        casillas[nf][nc].libre()) {

                    Casilla vecina = casillas[nf][nc];

                    visitadas[nf][nc] = true;

                    primerPaso[nf][nc] = actual == origen
                            ? vecina : primerPaso[f][c];

                    pendientes.addLast(vecina);
                }
            }
        }

        // No existe una ruta hacia una casilla de ataque.
        return null;
    }

    /* (Marta) Método de activación */

    // Conservamos el método original por compatibilidad.
    public ArrayList<String> activarEnemigos(
            ArrayList<Personaje> personajes, Casilla[][] casillas) {

        return activarEnemigos(personajes, casillas, p -> {

            if (p.getCasilla() != null)
                p.getCasilla().setEntidad(null);
        });
    }

    // Permite que Juego gestione la derrota del personaje.
    public ArrayList<String> activarEnemigos(
            ArrayList<Personaje> personajes,
            Casilla[][] casillas,
            Consumer<Personaje> alDerrotar) {

        ArrayList<String> registro = new ArrayList<>();

        if (getSalud() <= 0 ||
                getCasilla() == null ||
                arma == null ||
                arma.isRoto() ||
                arma.getAlcance() == null)

            return registro;

        for (int i = 0; i < activacionesPorTurno; i++) {

            // PRIORIDAD 1: ATACAR A UN PERSONAJE ALCANZABLE

            Personaje p = personajeAlcanzableDesde(
                    getCasilla(), personajes);

            if (p != null) {

                Resultado r = atacar(p, arma);

                if (r != null) {

                    registro.add(getNombre() + " ataca a "
                            + p.getNombre() + " --> "
                            + r.getNumImpactos()
                            + " impactos. Salud de "
                            + p.getNombre() + " = " + p.getSalud());

                    // Juego gestiona la eliminación del personaje,
                    // incluyendo la recuperación de la reliquia.

                    if (p.getSalud() <= 0) {

                        registro.add(p.getNombre() + " derrotado");

                        alDerrotar.accept(p);
                    }
                }

            } else {

                // PRIORIDAD 2: ACERCARSE A UN PERSONAJE

                Casilla mc = mejorCasilla(personajes, casillas);

                if (mc == null)
                    break;

                if (mover(mc)) {

                    registro.add(getNombre() + " se mueve a ("
                            + mc.getPosicion().getFila() + ","
                            + mc.getPosicion().getColumna() + ")");
                }
            }
        }

        return registro;
    }
}