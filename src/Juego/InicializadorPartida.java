package Juego;

import enumeinterfaces.TipoMunicion;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import logicaArmas.ADistancia;
import logicaArmas.Alcance;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import logicaArmas.CosteMana;
import logicaArmas.CuerpoACuerpo;
import objetos.Arma;
import objetos.Contenedor;
import objetos.Objeto;
import personajes.Enemigo;
import personajes.Personaje;

public class InicializadorPartida {

    private static final int TAM = 8;
    private static final int NUM_OBSTACULOS = 8;
    private static final int NUM_CONTENEDORES = 4;
    private static final int MAX_INTENTOS = 100;

    private static final int[][] DIRECCIONES = {
        {1, 0}, {-1, 0}, {0, 1}, {0, -1}
    };

    private static final String[] NOMBRES_CONTENEDOR = {
        "Cofre Antiguo", "Tumba Sellada", "Barril", "Altar Arcano"
    };

    private static final String[] NOMBRES_ARMA = {
        "Espada", "Hacha", "Daga", "Arco", "Báculo", "Maza", "Lanza"
    };

    private final Random random;

    public InicializadorPartida() {
        this(new Random());
    }

    public InicializadorPartida(Random random) {
        this.random = random;
    }

    // GENERACION DE UNA NUEVA PARTIDA

    public Juego nuevaPartida(List<String> nombresJugadores) {

        if (nombresJugadores == null ||
                nombresJugadores.isEmpty() ||
                nombresJugadores.size() > 2) {

            throw new IllegalArgumentException(
                    "Una partida tiene 1 o 2 jugadores");
        }

        // Se descartan los tableros que no permitan recorrer
        // la mazmorra y acceder a todos los contenedores.

        for (int intento = 0; intento < MAX_INTENTOS; intento++) {

            Juego juego = intentarNuevaPartida(nombresJugadores);

            if (juego != null)
                return juego;
        }

        throw new IllegalStateException(
                "No se pudo generar un tablero accesible");
    }

    private Juego intentarNuevaPartida(List<String> nombresJugadores) {

        Juego juego = new Juego();
        Casilla[][] t = juego.getCasillas();

        // GENERAR PORTAL DE ENTRADA Y SALIDA

        List<int[]> borde = coordenadasBorde();

        int[] salida = borde.get(random.nextInt(borde.size()));

        juego.setPosicionSalida(new Posicion(salida[0], salida[1]));

        // CREAR PRIMER PERSONAJE

        Personaje p1 = crearPersonajeInicial(
                nombresJugadores.get(0), t[salida[0]][salida[1]]);

        FabricaModelo.colocar(p1, t[salida[0]][salida[1]]);

        juego.getPersonajes().add(p1);

        // CREAR SEGUNDO PERSONAJE SI EXISTE

        if (nombresJugadores.size() == 2) {

            int[] vecino = vecinoLibre(t, salida);

            Personaje p2 = crearPersonajeInicial(
                    nombresJugadores.get(1),
                    t[vecino[0]][vecino[1]]);

            FabricaModelo.colocar(p2, t[vecino[0]][vecino[1]]);

            juego.getPersonajes().add(p2);
        }

        // GENERAR LOS OCHO OBSTACULOS

        List<int[]> disponibles = casillasDisponibles(t, salida, true);

        for (int i = 0; i < NUM_OBSTACULOS; i++) {

            int[] pos = disponibles.remove(
                    random.nextInt(disponibles.size()));

            FabricaModelo.marcarObstaculo(t[pos[0]][pos[1]]);
        }

        // GENERAR LOS CUATRO CONTENEDORES

        List<Contenedor> contenedores = new ArrayList<>();

        disponibles = casillasDisponibles(t, salida, false);

        for (int i = 0; i < NUM_CONTENEDORES; i++) {

            int[] pos = disponibles.remove(
                    random.nextInt(disponibles.size()));

            int f = pos[0];
            int c = pos[1];

            Contenedor k = FabricaModelo.crearContenedor(
                    NOMBRES_CONTENEDOR[i], new Posicion(f, c));

            int numObjetos = 2 + random.nextInt(4);

            for (int j = 0; j < numObjetos; j++) {

                FabricaModelo.anadirAContenedor(
                        k, objetoAleatorio());
            }

            FabricaModelo.colocarContenedor(t[f][c], k);

            contenedores.add(k);
        }

        // COMPROBAR ACCESIBILIDAD DEL TABLERO
        // Si hay zonas o contenedores inaccesibles,
        // descartamos el tablero generado.

        if (!tableroAccesible(t, salida))
            return null;

        // COLOCAR LA RELIQUIA

        FabricaModelo.anadirAContenedor(
                contenedores.get(random.nextInt(contenedores.size())),
                FabricaModelo.crearReliquia("Reliquia Ancestral"));

        // GENERAR ENEMIGOS INICIALES

        for (int i = 0; i < nombresJugadores.size(); i++) {

            generarEnemigoAleatorio(juego);
        }

        juego.iniciarRonda();

        return juego;
    }

    // OBTENER CASILLAS DISPONIBLES

    private List<int[]> casillasDisponibles(
            Casilla[][] t, int[] salida, boolean paraObstaculo) {

        List<int[]> disponibles = new ArrayList<>();

        for (int f = 0; f < TAM; f++) {

            for (int c = 0; c < TAM; c++) {

                if (FabricaModelo.estaLibre(t[f][c]) &&
                        (!paraObstaculo ||
                        !cercaDeSalida(f, c, salida))) {

                    disponibles.add(new int[]{f, c});
                }
            }
        }

        return disponibles;
    }

    // COMPROBACION DE ACCESIBILIDAD DEL TABLERO

    // Recorrido en anchura (BFS) desde la casilla de entrada y salida.
    // Las entidades son móviles, por lo que solamente se consideran
    // bloqueos permanentes los obstáculos y los contenedores.

    private boolean[][] calcularCasillasAccesibles(
            Casilla[][] t, int[] salida) {

        boolean[][] visitadas = new boolean[TAM][TAM];

        ArrayDeque<int[]> pendientes = new ArrayDeque<>();

        pendientes.addLast(salida);

        visitadas[salida[0]][salida[1]] = true;

        while (!pendientes.isEmpty()) {

            int[] actual = pendientes.removeFirst();

            for (int[] direccion : DIRECCIONES) {

                int f = actual[0] + direccion[0];
                int c = actual[1] + direccion[1];

                if (dentroDelTablero(f, c) &&
                        !visitadas[f][c] &&
                        !t[f][c].isObstaculo() &&
                        t[f][c].getContenedor() == null) {

                    visitadas[f][c] = true;

                    pendientes.addLast(new int[]{f, c});
                }
            }
        }

        return visitadas;
    }

    // Comprueba si existe una casilla accesible
    // adyacente a un contenedor.

    private boolean tieneAcceso(
            int f, int c, boolean[][] visitadas) {

        for (int[] direccion : DIRECCIONES) {

            int vecinoF = f + direccion[0];
            int vecinoC = c + direccion[1];

            if (dentroDelTablero(vecinoF, vecinoC) &&
                    visitadas[vecinoF][vecinoC]) {

                return true;
            }
        }

        return false;
    }

    // Comprueba que todas las casillas transitables
    // y todos los contenedores sean accesibles.

    private boolean tableroAccesible(Casilla[][] t, int[] salida) {

        boolean[][] visitadas =
                calcularCasillasAccesibles(t, salida);

        for (int f = 0; f < TAM; f++) {

            for (int c = 0; c < TAM; c++) {

                if (t[f][c].isObstaculo())
                    continue;

                if (t[f][c].getContenedor() != null) {

                    if (!tieneAcceso(f, c, visitadas))
                        return false;

                } else if (!visitadas[f][c]) {

                    return false;
                }
            }
        }

        return true;
    }

    private boolean dentroDelTablero(int f, int c) {

        return f >= 0 && f < TAM &&
                c >= 0 && c < TAM;
    }

    // GENERACION DE ENEMIGOS

    public Enemigo generarEnemigoAleatorio(Juego juego) {

        Casilla[][] t = juego.getCasillas();

        Posicion salida = juego.getPosicionSalida();

        List<int[]> libres = new ArrayList<>();

        for (int[] b : coordenadasBorde()) {

            boolean esSalida =
                    salida != null &&
                    b[0] == salida.getFila() &&
                    b[1] == salida.getColumna();

            if (!esSalida &&
                    FabricaModelo.estaLibre(t[b[0]][b[1]])) {

                libres.add(b);
            }
        }

        if (libres.isEmpty()) {
            return null;
        }

        int[] pos = libres.get(random.nextInt(libres.size()));

        String[] tipo = tipoEnemigoAleatorio();

        String nombre =
                tipo[1] + " " + (juego.getEnemigos().size() + 1);

        Enemigo e = FabricaModelo.crearEnemigo(
                tipo[0], nombre, t[pos[0]][pos[1]]);

        FabricaModelo.colocar(e, t[pos[0]][pos[1]]);

        juego.getEnemigos().add(e);

        return e;
    }

    private String[] tipoEnemigoAleatorio() {

        int tirada = random.nextInt(100);

        if (tirada < 40)
            return new String[]{"ER", "Revenant"};

        if (tirada < 65)
            return new String[]{"EM", "Myria"};

        if (tirada < 90)
            return new String[]{"EH", "Hellfont"};

        return new String[]{"ET", "Troll"};
    }

    // CREACION DE PERSONAJE INICIAL

    private Personaje crearPersonajeInicial(
            String nombre, Casilla casilla) {

        Personaje p = FabricaModelo.crearPersonaje(
                nombre,
                Personaje.SALUD_MAXIMA, // Salud máxima
                Personaje.SALUD_MAXIMA, // Salud actual
                2, 1, 1,
                Personaje.ENERGIA_MAXIMA,
                Personaje.MANA_MAXIMO,
                casilla);

        Arma inicial = armaInicial();

        FabricaModelo.anadirAInventario(p, inicial);

        FabricaModelo.equiparArma(p, inicial, true);

        return p;
    }

    private Arma armaInicial() {

        ArrayList<Coste> costes = new ArrayList<>();

        switch (random.nextInt(3)) {

            case 0:

                costes.add(new CosteEnergia(1));

                return FabricaModelo.crearArma(
                        "AP", "Espada corta", 1, 2, 2, false,
                        costes, new CuerpoACuerpo(), 0, 0, 0);

            case 1:

                costes.add(new CosteEnergia(1));

                return FabricaModelo.crearArma(
                        "AD", "Daga", 1, 2, 2, false,
                        costes, new CuerpoACuerpo(), 0, 0, 0);

            default:

                costes.add(new CosteMana(1));

                return FabricaModelo.crearArma(
                        "AM", "Bastón de aprendiz", 1, 2, 2, false,
                        costes, new CuerpoACuerpo(), 0, 0, 1);
        }
    }

    // GENERACION ALEATORIA DE OBJETOS

    private Objeto objetoAleatorio() {

        switch (random.nextInt(3)) {

            case 0:
                return armaAleatoria();

            case 1:
                return armaduraAleatoria();

            default:
                return municionAleatoria();
        }
    }

    private Arma armaAleatoria() {

        String[] codigos = {"AP", "AD", "AM"};

        String codigo = codigos[random.nextInt(3)];

        String nombre =
                NOMBRES_ARMA[random.nextInt(NOMBRES_ARMA.length)]
                + " " + (1 + random.nextInt(99));

        ArrayList<Coste> costes = new ArrayList<>();

        int cantidad = 1 + random.nextInt(2);

        costes.add(random.nextBoolean()
                ? new CosteEnergia(cantidad)
                : new CosteMana(cantidad));

        Alcance alcance;

        if (random.nextBoolean()) {

            alcance = new CuerpoACuerpo();

        } else {

            TipoMunicion tm = TipoMunicion.values()[
                    random.nextInt(TipoMunicion.values().length)];

            alcance = new ADistancia(
                    2 + random.nextInt(2),
                    FabricaModelo.crearMunicion("Munición", tm, 0));
        }

        int modF = 0;
        int modD = 0;
        int modH = 0;

        if (codigo.equals("AM")) {

            modH = random.nextInt(2);
            modF = random.nextInt(2);
        }

        return FabricaModelo.crearArma(
                codigo, nombre,
                1 + random.nextInt(3),
                2 + random.nextInt(3),
                2 + random.nextInt(2),
                false, costes, alcance,
                modF, modD, modH);
    }

    private Objeto armaduraAleatoria() {

        int proteccion = 1 + random.nextInt(2);

        if (random.nextInt(4) == 0) {

            return FabricaModelo.crearArmaduraMagica(
                    "Armadura rúnica",
                    proteccion,
                    random.nextInt(2),
                    random.nextInt(2),
                    random.nextInt(2));
        }

        return FabricaModelo.crearArmadura(
                "Armadura " + (1 + random.nextInt(99)),
                proteccion);
    }

    private Objeto municionAleatoria() {

        TipoMunicion tm = TipoMunicion.values()[
                random.nextInt(TipoMunicion.values().length)];

        return FabricaModelo.crearMunicion(
                tm.name().substring(0, 1)
                + tm.name().substring(1).toLowerCase(),
                tm,
                3 + random.nextInt(4));
    }

    // METODOS AUXILIARES DE POSICIONAMIENTO

    private List<int[]> coordenadasBorde() {

        List<int[]> borde = new ArrayList<>();

        for (int f = 0; f < TAM; f++) {

            for (int c = 0; c < TAM; c++) {

                if (f == 0 || f == TAM - 1 ||
                        c == 0 || c == TAM - 1) {

                    borde.add(new int[]{f, c});
                }
            }
        }

        return borde;
    }

    private int[] vecinoLibre(Casilla[][] t, int[] origen) {

        int[][] dirs = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        List<int[]> posibles = new ArrayList<>();

        for (int[] d : dirs) {

            int f = origen[0] + d[0];
            int c = origen[1] + d[1];

            if (f >= 0 && f < TAM &&
                    c >= 0 && c < TAM &&
                    FabricaModelo.estaLibre(t[f][c])) {

                posibles.add(new int[]{f, c});
            }
        }

        return posibles.get(random.nextInt(posibles.size()));
    }

    private boolean cercaDeSalida(int f, int c, int[] salida) {

        return Math.abs(f - salida[0]) +
                Math.abs(c - salida[1]) <= 1;
    }
}