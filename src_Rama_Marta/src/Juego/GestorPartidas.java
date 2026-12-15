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
import personajes.Enemigo;
import personajes.Personaje;

public class GestorPartidas {
    public void guardarPartida(Juego juego, String rutaArchivo) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            out.writeObject(juego);
        }
    }
    public Juego cargarPartida(String rutaArchivo) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(rutaArchivo))) {
            return (Juego) in.readObject();
        }
    }
    public Juego importarPartida(String rutaArchivo) throws IOException, FormatoPartidaException {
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
                        juego.setPosicionSalida(posicion(c[1], c[2]));
                        haySalida = true;
                        break;
                    }
                    case "CONT":
                        leerContenedor(juego, campos(linea), lector);
                        break;
                    case "PE":
                        leerPersonaje(juego, campos(linea), lector);
                        break;
                    case "ER": case "EM": case "EH": case "ET":
                        leerEnemigo(juego, linea.strip().split("\\s+"));
                        break;
                    default:
                        throw new FormatoPartidaException("tipo de línea desconocido: " + cabecera);
                }
            } catch (FormatoPartidaException e) {
                throw new FormatoPartidaException("Línea " + lector.numero + ": " + e.getMessage(), e);
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                throw new FormatoPartidaException("Línea " + lector.numero
                        + ": formato incorrecto (" + linea.strip() + ")", e);
            }
        }
        if (!haySalida) {
            throw new FormatoPartidaException("El archivo no define la salida (EXIT)");
        }
        return juego;
    }
    private void leerObstaculos(Juego juego, String linea) throws FormatoPartidaException {
        String[] c = linea.strip().split("\\s+");
        if ((c.length - 1) % 2 != 0) {
            throw new FormatoPartidaException("número impar de coordenadas en OBS");
        }
        for (int i = 1; i < c.length; i += 2) {
            Casilla casilla = casilla(juego, posicion(c[i], c[i + 1]));
            FabricaModelo.marcarObstaculo(casilla);
        }
    }

    private void leerContenedor(Juego juego, String[] c, Lector lector) throws FormatoPartidaException {
        int numObjetos = Integer.parseInt(c[1]);
        Casilla casilla = casilla(juego, posicion(c[3], c[4]));
        Contenedor contenedor = FabricaModelo.crearContenedor(c[2], casilla.getPosicion());
        if (!FabricaModelo.estaLibre(casilla)) {
            throw new FormatoPartidaException("la casilla del contenedor '" + c[2] + "' no está libre");
        }
        for (int i = 0; i < numObjetos; i++) {
            FabricaModelo.anadirAContenedor(contenedor, leerObjeto(lector.siguiente()));
        }
        FabricaModelo.colocarContenedor(casilla, contenedor);
    }

    private void leerPersonaje(Juego juego, String[] c, Lector lector) throws FormatoPartidaException {
        Casilla casilla = casilla(juego, posicion(c[9], c[10]));
        if (!FabricaModelo.estaLibre(casilla)) {
            throw new FormatoPartidaException("la casilla de '" + c[1] + "' no está libre");
        }

        Personaje p = FabricaModelo.crearPersonaje(c[1], Integer.parseInt(c[3]),
                Integer.parseInt(c[4]), Integer.parseInt(c[5]), Integer.parseInt(c[6]),
                Integer.parseInt(c[7]), Integer.parseInt(c[8]), casilla);
        int numObjetos = Integer.parseInt(c[11]);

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

        int manos = 0;
        for (Arma a : armas) {
            if (manos < 2 && FabricaModelo.equiparArma(p, a, manos == 0)) {
                manos++;
            }
        }
        if (armadura != null) {
            FabricaModelo.equiparArmadura(p, armadura);
        }
        FabricaModelo.colocar(p, casilla);
        juego.getPersonajes().add(p);
    }

    private void leerEnemigo(Juego juego, String[] c) throws FormatoPartidaException {
        Casilla casilla = casilla(juego, posicion(c[2], c[3]));
        if (!FabricaModelo.estaLibre(casilla)) {
            throw new FormatoPartidaException("la casilla del enemigo " + c[0] + " no está libre");
        }
        String nombre = nombreEnemigo(c[0]) + " " + (juego.getEnemigos().size() + 1);
        Enemigo e = FabricaModelo.crearEnemigo(c[0], nombre, casilla);
        e.setSalud(Integer.parseInt(c[1]));
        FabricaModelo.colocar(e, casilla);
        juego.getEnemigos().add(e);
    }

    private static String nombreEnemigo(String codigo) {
        switch (codigo) {
            case "ER": return "Revenant";
            case "EM": return "Myria";
            case "EH": return "Hellfont";
            default:   return "Troll";
        }
    }

    private Objeto leerObjeto(String linea) throws FormatoPartidaException {
        String[] c = campos(linea);
        switch (c[0]) {
            case "AP": case "AD": return leerArma(c, false);
            case "AM":            return leerArma(c, true);
            case "AR":  return FabricaModelo.crearArmadura(c[1], Integer.parseInt(c[2]));
            case "ARM": return FabricaModelo.crearArmaduraMagica(c[1], Integer.parseInt(c[2]),
                            Integer.parseInt(c[3]), Integer.parseInt(c[4]), Integer.parseInt(c[5]));
            case "MU":  return FabricaModelo.crearMunicion(c[1], tipoMunicion(c[2]), Integer.parseInt(c[3]));
            case "RE":  return FabricaModelo.crearReliquia(c[1]);
            default:
                throw new FormatoPartidaException("tipo de objeto desconocido: " + c[0]);
        }
    }

    private Arma leerArma(String[] c, boolean magica) throws FormatoPartidaException {
        int k = 1;
        String nombre = c[k++];
        int poder = Integer.parseInt(c[k++]);
        int critico = Integer.parseInt(c[k++]);
        int pifias = Integer.parseInt(c[k++]);
        boolean rota = esSi(c[k++]);
        int modF = 0, modD = 0, modH = 0;
        if (magica) {
            modF = Integer.parseInt(c[k++]);
            modD = Integer.parseInt(c[k++]);
            modH = Integer.parseInt(c[k++]);
        }
        int numCostes = Integer.parseInt(c[k++]);
        ArrayList<Coste> costes = new ArrayList<>();
        for (int i = 0; i < numCostes; i++) {
            String tipo = c[k++];
            int valor = Integer.parseInt(c[k++]);
            if (tipo.equals("E")) {
                costes.add(new CosteEnergia(valor));
            } else if (tipo.equals("M")) {
                costes.add(new CosteMana(valor));
            } else {
                throw new FormatoPartidaException("tipo de coste desconocido: " + tipo);
            }
        }
        String tipoAlcance = c[k++];
        int distancia = Integer.parseInt(c[k++]);
        Alcance alcance;
        if (tipoAlcance.equals("C")) {
            alcance = new CuerpoACuerpo(distancia);
        } else if (tipoAlcance.equals("D")) {
            TipoMunicion tm = tipoMunicion(c[k++]);

            alcance = new ADistancia(distancia, FabricaModelo.crearMunicion("Munición", tm, 0));
        } else {
            throw new FormatoPartidaException("tipo de alcance desconocido: " + tipoAlcance);
        }
        return FabricaModelo.crearArma(c[0], nombre, poder, critico, pifias, rota, costes, alcance, modF, modD, modH);
    }
    private static boolean esSi(String valor) {
        return valor.equalsIgnoreCase("Sí") || valor.equalsIgnoreCase("Si");
    }
    private static TipoMunicion tipoMunicion(String codigo) throws FormatoPartidaException {
        switch (codigo) {
            case "PE": return TipoMunicion.PERDIGONES;
            case "F":  return TipoMunicion.FLECHAS;
            case "PI": return TipoMunicion.PIEDRAS;
            default: throw new FormatoPartidaException("tipo de munición desconocido: " + codigo);
        }
    }
    private static String[] campos(String linea) {
        String[] c = linea.strip().split("\\t+");
        for (int i = 0; i < c.length; i++) {
            c[i] = c[i].trim();
        }
        return c;
    }
    private static Posicion posicion(String x, String y) throws FormatoPartidaException {
        Posicion p = new Posicion(Integer.parseInt(x), Integer.parseInt(y));
        if (!p.existe()) {
            throw new FormatoPartidaException("coordenada fuera del tablero (" + x + ", " + y + ")");
        }
        return p;
    }
    private static Casilla casilla(Juego juego, Posicion p) {
        return juego.getCasillas()[p.getFila()][p.getColumna()];
    }

    private static List<String> leerLineas(String ruta) throws IOException {
        try {
            return Files.readAllLines(Paths.get(ruta), StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            return Files.readAllLines(Paths.get(ruta), StandardCharsets.ISO_8859_1);
        }
    }
    private static class Lector {
        private final List<String> lineas;
        private int pos = 0;
        int numero = 0;

        Lector(List<String> lineas) {
            this.lineas = lineas;
        }

        boolean hayMas() {
            saltarVacias();
            return pos < lineas.size();
        }
        
        String siguiente() throws FormatoPartidaException {
            saltarVacias();
            if (pos >= lineas.size()) {
                throw new FormatoPartidaException("fin de archivo inesperado: faltan objetos");
            }
            numero = pos + 1;
            return lineas.get(pos++);
        }
        private void saltarVacias() {
            while (pos < lineas.size() && lineas.get(pos).isBlank()) {
                pos++;
            }
        }
    }
}
