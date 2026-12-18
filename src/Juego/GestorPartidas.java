package Juego;

import enumeinterfaces.TipoMunicion;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import logicaArmas.ADistancia;
import logicaArmas.Alcance;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import logicaArmas.CosteMana;
import logicaArmas.CuerpoACuerpo;
import objetos.Arma;
import objetos.Armadura;
import objetos.Contenedor;
import objetos.Objeto;
import objetos.Reliquia;
import personajes.Enemigo;
import personajes.Personaje;

public class GestorPartidas {

    // GUARDAR PARTIDA
    public void guardarPartida(Juego juego, String rutaArchivo)
            throws IOException {

        if (juego == null)
            throw new IllegalArgumentException(
                    "No hay una partida que guardar");

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(rutaArchivo))) {

            out.writeObject(juego);
        }
    }

    // CARGAR PARTIDA GUARDADA
    public Juego cargarPartida(String rutaArchivo)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(rutaArchivo))) {

            Object datos = in.readObject();

            if (!(datos instanceof Juego))
                throw new IOException(
                        "El fichero no contiene una partida válida");

            // No reiniciar rondas ni acciones de una partida guardada.
            return (Juego) datos;
        }
    }

    // IMPORTAR PARTIDA
    public Juego importarPartida(String rutaArchivo)
            throws IOException, FormatoPartidaException {

        return importarPartida(rutaArchivo, false);
    }

    // Permite exigir una reliquia en misiones completas.
    public Juego importarPartida(String rutaArchivo, boolean exigirReliquia)
            throws IOException, FormatoPartidaException {

        Lector lector = new Lector(leerLineas(rutaArchivo));
        Juego juego = new Juego();
        boolean haySalida = false;

        while (lector.hayMas()) {

            String linea = lector.siguiente();

            try {

                String cabecera = linea.strip().split("\\s+")[0];

                switch (cabecera) {

                    case "OBS":
                        leerObstaculos(juego, linea);
                        break;

                    case "EXIT": {

                        String[] c = linea.strip().split("\\s+");

                        comprobarCampos(c, 3);

                        if (haySalida)
                            throw new FormatoPartidaException(
                                    "Hay más de una salida");

                        Posicion salida = posicion(c[1], c[2]);

                        if (salida.getFila() != 0 &&
                                salida.getFila() != 7 &&
                                salida.getColumna() != 0 &&
                                salida.getColumna() != 7)

                            throw new FormatoPartidaException(
                                    "La salida debe estar en el borde");

                        juego.setPosicionSalida(salida);
                        haySalida = true;

                        break;
                    }

                    case "CONT":

                        leerContenedor(juego, campos(linea), lector);
                        break;

                    case "PE":

                        leerPersonaje(juego, campos(linea), lector);
                        break;

                    case "ER":
                    case "EM":
                    case "EH":
                    case "ET":

                        leerEnemigo(juego, linea.strip().split("\\s+"));
                        break;

                    default:

                        throw new FormatoPartidaException(
                                "Tipo de línea desconocido: " + cabecera);
                }

            } catch (FormatoPartidaException e) {

                throw new FormatoPartidaException(
                        "Línea " + lector.numero + ": " + e.getMessage(), e);

            } catch (IllegalArgumentException | IndexOutOfBoundsException e) {

                throw new FormatoPartidaException(
                        "Línea " + lector.numero
                        + ": formato incorrecto: " + e.getMessage(), e);
            }
        }

        if (!haySalida)
            throw new FormatoPartidaException(
                    "El archivo no define la salida (EXIT)");

        validarPartida(juego, exigirReliquia);

        juego.iniciarRonda();

        return juego;
    }

    // VALIDAR PARTIDA IMPORTADA
    private void validarPartida(Juego juego, boolean exigirReliquia)
            throws FormatoPartidaException {

        if (juego.getPersonajes().isEmpty() ||
                juego.getPersonajes().size() > 2)

            throw new FormatoPartidaException(
                    "Una partida tiene 1 o 2 personajes");

        Casilla salida = casilla(juego, juego.getPosicionSalida());

        if (salida.isObstaculo() || salida.getContenedor() != null)

            throw new FormatoPartidaException(
                    "La salida está bloqueada por un elemento fijo");

        int reliquias = 0;

        // Buscar reliquias en los contenedores.
        for (Casilla[] fila : juego.getCasillas()) {

            for (Casilla c : fila) {

                if (c.getContenedor() != null) {

                    for (Objeto o : c.getContenedor().getObjetos()) {

                        if (o instanceof Reliquia)
                            reliquias++;
                    }
                }
            }
        }

        // Buscar reliquias en los inventarios.
        for (Personaje p : juego.getPersonajes()) {

            for (Objeto o : p.getInventario().getInventario()) {

                if (o instanceof Reliquia)
                    reliquias++;
            }
        }

        if (reliquias > 1 || (exigirReliquia && reliquias != 1))

            throw new FormatoPartidaException(
                    "Una misión completa debe tener una única reliquia");
    }

    // LEER OBSTÁCULOS
    private void leerObstaculos(Juego juego, String linea)
            throws FormatoPartidaException {

        String[] c = linea.strip().split("\\s+");

        if ((c.length - 1) % 2 != 0)

            throw new FormatoPartidaException(
                    "Número impar de coordenadas en OBS");

        for (int i = 1; i < c.length; i += 2) {

            Casilla casilla = casilla(juego, posicion(c[i], c[i + 1]));

            if (!FabricaModelo.estaLibre(casilla))

                throw new FormatoPartidaException(
                        "La casilla del obstáculo no está libre");

            FabricaModelo.marcarObstaculo(casilla);
        }
    }

    // LEER CONTENEDORES
    private void leerContenedor(Juego juego, String[] c, Lector lector)
            throws FormatoPartidaException {

        comprobarCampos(c, 5);

        int numObjetos = enteroNoNegativo(c[1], "Número de objetos");

        Casilla casilla = casilla(juego, posicion(c[3], c[4]));

        Contenedor contenedor = FabricaModelo.crearContenedor(
                nombreValido(c[2]), casilla.getPosicion());

        if (!FabricaModelo.estaLibre(casilla))

            throw new FormatoPartidaException(
                    "La casilla del contenedor " + c[2] + " no está libre");

        for (int i = 0; i < numObjetos; i++) {

            FabricaModelo.anadirAContenedor(
                    contenedor, leerObjeto(lector.siguiente()));
        }

        FabricaModelo.colocarContenedor(casilla, contenedor);
    }

    // LEER PERSONAJES
    private void leerPersonaje(Juego juego, String[] c, Lector lector)
            throws FormatoPartidaException {

        comprobarCampos(c, 12);

        if (juego.getPersonajes().size() >= 2)

            throw new FormatoPartidaException(
                    "No puede haber más de dos personajes");

        Casilla casilla = casilla(juego, posicion(c[9], c[10]));

        if (!FabricaModelo.estaLibre(casilla))

            throw new FormatoPartidaException(
                    "La casilla de " + c[1] + " no está libre");

        int saludMaxima = enteroPositivo(c[2], "Salud máxima");
        int salud = enteroPositivo(c[3], "Salud");

        if (salud > saludMaxima)

            throw new FormatoPartidaException(
                    "La salud actual supera la salud máxima");

        int fuerza = enteroNoNegativo(c[4], "Fuerza");
        int destreza = enteroNoNegativo(c[5], "Destreza");
        int habilidad = enteroNoNegativo(c[6], "Habilidad mágica");
        int energia = enteroNoNegativo(c[7], "Energía");
        int mana = enteroNoNegativo(c[8], "Maná");

        Personaje p = FabricaModelo.crearPersonaje(
                nombreValido(c[1]), saludMaxima, salud,
                fuerza, destreza, habilidad,
                energia, mana, casilla);

        int numObjetos = enteroNoNegativo(c[11], "Número de objetos");

        List<Arma> armas = new ArrayList<>();
        Armadura armadura = null;

        for (int i = 0; i < numObjetos; i++) {

            Objeto o = leerObjeto(lector.siguiente());

            FabricaModelo.anadirAInventario(p, o);

            if (o instanceof Arma) {

                armas.add((Arma) o);

            } else if (o instanceof Armadura && armadura == null) {

                armadura = (Armadura) o;
            }
        }

        // Equipar hasta dos armas que no estén rotas.
        int manos = 0;

        for (Arma a : armas) {

            if (manos < 2 &&
                    FabricaModelo.equiparArma(p, a, manos == 0))

                manos++;
        }

        if (armadura != null)
            FabricaModelo.equiparArmadura(p, armadura);

        FabricaModelo.colocar(p, casilla);

        juego.getPersonajes().add(p);
    }

    // LEER ENEMIGOS
    private void leerEnemigo(Juego juego, String[] c)
            throws FormatoPartidaException {

        comprobarCampos(c, 4);

        Casilla casilla = casilla(juego, posicion(c[2], c[3]));

        if (!FabricaModelo.estaLibre(casilla))

            throw new FormatoPartidaException(
                    "La casilla del enemigo " + c[0] + " no está libre");

        String nombre = nombreEnemigo(c[0]) + " "
                + (juego.getEnemigos().size() + 1);

        Enemigo e = FabricaModelo.crearEnemigo(
                c[0], nombre, casilla);

        int salud = enteroPositivo(c[1], "Salud del enemigo");

        if (salud > e.getSaludMaxima())

            throw new FormatoPartidaException(
                    "La salud del enemigo supera su salud máxima");

        e.setSalud(salud);

        FabricaModelo.colocar(e, casilla);

        juego.getEnemigos().add(e);
    }

    private static String nombreEnemigo(String codigo) {

        switch (codigo) {

            case "ER": return "Revenant";
            case "EM": return "Myria";
            case "EH": return "Hellfont";
            default: return "Troll";
        }
    }

    // LEER OBJETOS
    private Objeto leerObjeto(String linea)
            throws FormatoPartidaException {

        String[] c = campos(linea);

        switch (c[0]) {

            case "AP":
            case "AD":
                return leerArma(c, false);

            case "AM":
                return leerArma(c, true);

            case "AR":

                comprobarCampos(c, 3);

                return FabricaModelo.crearArmadura(
                        nombreValido(c[1]),
                        enteroNoNegativo(c[2], "Protección"));

            case "ARM":

                comprobarCampos(c, 6);

                return FabricaModelo.crearArmaduraMagica(
                        nombreValido(c[1]),
                        enteroNoNegativo(c[2], "Protección"),
                        Integer.parseInt(c[3]),
                        Integer.parseInt(c[4]),
                        Integer.parseInt(c[5]));

            case "MU":

                comprobarCampos(c, 4);

                return FabricaModelo.crearMunicion(
                        nombreValido(c[1]),
                        tipoMunicion(c[2]),
                        enteroNoNegativo(c[3], "Munición"));

            case "RE":

                comprobarCampos(c, 2);

                return FabricaModelo.crearReliquia(nombreValido(c[1]));

            default:

                throw new FormatoPartidaException(
                        "Tipo de objeto desconocido: " + c[0]);
        }
    }

    // LEER ARMAS
    private Arma leerArma(String[] c, boolean magica)
            throws FormatoPartidaException {

        int k = 1;

        String nombre = nombreValido(c[k++]);

        int poder = enteroNoNegativo(c[k++], "Poder de ataque");
        int critico = enteroNoNegativo(c[k++], "Valor crítico");
        int pifias = enteroNoNegativo(c[k++], "Valor de pifias");

        boolean rota = esSi(c[k++]);

        int modF = 0;
        int modD = 0;
        int modH = 0;

        if (magica) {

            modF = Integer.parseInt(c[k++]);
            modD = Integer.parseInt(c[k++]);
            modH = Integer.parseInt(c[k++]);
        }

        int numCostes = enteroPositivo(c[k++], "Número de costes");

        if (numCostes > 2)

            throw new FormatoPartidaException(
                    "Un arma debe tener uno o dos costes");

        ArrayList<Coste> costes = new ArrayList<>();

        for (int i = 0; i < numCostes; i++) {

            String tipo = c[k++];

            int valor = enteroNoNegativo(c[k++], "Cantidad del coste");

            if (tipo.equals("E")) {

                costes.add(new CosteEnergia(valor));

            } else if (tipo.equals("M")) {

                costes.add(new CosteMana(valor));

            } else {

                throw new FormatoPartidaException(
                        "Tipo de coste desconocido: " + tipo);
            }
        }

        String tipoAlcance = c[k++];

        int distancia = enteroNoNegativo(c[k++], "Distancia");

        Alcance alcance;

        if (tipoAlcance.equals("C")) {

            alcance = new CuerpoACuerpo();

        } else if (tipoAlcance.equals("D")) {

            if (distancia == 0)

                throw new FormatoPartidaException(
                        "El alcance a distancia debe ser mayor que cero");

            TipoMunicion tm = tipoMunicion(c[k++]);

            alcance = new ADistancia(distancia,
                    FabricaModelo.crearMunicion("Munición", tm, 0));

        } else {

            throw new FormatoPartidaException(
                    "Tipo de alcance desconocido: " + tipoAlcance);
        }

        comprobarCampos(c, k);

        return FabricaModelo.crearArma(
                c[0], nombre, poder, critico, pifias,
                rota, costes, alcance, modF, modD, modH);
    }

    // MÉTODOS AUXILIARES DE VALIDACIÓN

    private static boolean esSi(String valor)
            throws FormatoPartidaException {

        if (valor.equalsIgnoreCase("Sí") ||
                valor.equalsIgnoreCase("Si"))

            return true;

        if (valor.equalsIgnoreCase("No"))
            return false;

        throw new FormatoPartidaException(
                "Valor de arma rota inválido: " + valor);
    }

    private static void comprobarCampos(String[] campos, int esperados)
            throws FormatoPartidaException {

        if (campos.length != esperados)

            throw new FormatoPartidaException(
                    "Se esperaban " + esperados +
                    " campos y se encontraron " + campos.length);
    }

    private static int enteroNoNegativo(String valor, String nombre)
            throws FormatoPartidaException {

        int n = Integer.parseInt(valor);

        if (n < 0)

            throw new FormatoPartidaException(
                    nombre + " no puede ser negativo");

        return n;
    }

    private static int enteroPositivo(String valor, String nombre)
            throws FormatoPartidaException {

        int n = enteroNoNegativo(valor, nombre);

        if (n == 0)

            throw new FormatoPartidaException(
                    nombre + " debe ser mayor que cero");

        return n;
    }

    private static String nombreValido(String nombre)
            throws FormatoPartidaException {

        if (nombre.isBlank())

            throw new FormatoPartidaException(
                    "El nombre no puede estar vacío");

        return nombre;
    }

    private static TipoMunicion tipoMunicion(String codigo)
            throws FormatoPartidaException {

        switch (codigo) {

            case "PE": return TipoMunicion.PERDIGONES;
            case "F": return TipoMunicion.FLECHAS;
            case "PI": return TipoMunicion.PIEDRAS;

            default:

                throw new FormatoPartidaException(
                        "Tipo de munición desconocido: " + codigo);
        }
    }

    private static String[] campos(String linea) {

        String[] c = linea.strip().split("\\t+");

        for (int i = 0; i < c.length; i++) {

            c[i] = c[i].trim();
        }

        return c;
    }

    private static Posicion posicion(String x, String y)
            throws FormatoPartidaException {

        Posicion p = new Posicion(
                Integer.parseInt(x), Integer.parseInt(y));

        if (!p.existe())

            throw new FormatoPartidaException(
                    "Coordenada fuera del tablero (" + x + ", " + y + ")");

        return p;
    }

    private static Casilla casilla(Juego juego, Posicion p) {

        return juego.getCasillas()[p.getFila()][p.getColumna()];
    }

    private static List<String> leerLineas(String ruta)
            throws IOException {

        try {

            return Files.readAllLines(
                    Paths.get(ruta), StandardCharsets.UTF_8);

        } catch (CharacterCodingException e) {

            return Files.readAllLines(
                    Paths.get(ruta), StandardCharsets.ISO_8859_1);
        }
    }

    // CLASE AUXILIAR PARA LEER EL FICHERO
    private static class Lector {

        private final List<String> lineas;
        private int pos = 0;
        int numero = 0;

        Lector(List<String> lineas) {

            this.lineas = new ArrayList<>(lineas);

            if (!this.lineas.isEmpty() &&
                    this.lineas.get(0).startsWith("\uFEFF"))

                this.lineas.set(0, this.lineas.get(0).substring(1));
        }

        boolean hayMas() {

            saltarVacias();

            return pos < lineas.size();
        }

        String siguiente() throws FormatoPartidaException {

            saltarVacias();

            if (pos >= lineas.size())

                throw new FormatoPartidaException(
                        "Fin de archivo inesperado: faltan objetos");

            numero = pos + 1;

            return lineas.get(pos++);
        }

        private void saltarVacias() {

            while (pos < lineas.size() && lineas.get(pos).isBlank())

                pos++;
        }
    }
}