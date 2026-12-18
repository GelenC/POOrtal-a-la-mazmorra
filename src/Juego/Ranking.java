/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;

/**
 *
 * @author olaya
 */
public class Ranking {

    public static final String RUTA_ARCHIVO = "ranking.dat";

    private ArrayList<RegistroRanking> registros;

    public Ranking() {
        registros = new ArrayList<>();
    }

    // Método original de Olaya.
    public void registrarPartida(String nombre, int puntos) {

        registrarPartida(UUID.randomUUID(), nombre, puntos);
    }

    // Devuelve false si esta partida ya está registrada.
    public boolean registrarPartida(
            UUID idPartida, String nombre, int puntos) {

        if (idPartida == null)
            throw new IllegalArgumentException(
                    "La partida necesita un identificador");

        for (RegistroRanking r : registros) {

            if (idPartida.equals(r.idPartida()))
                return false;
        }

        registros.add(new RegistroRanking(nombre, puntos, idPartida));

        ordenar();

        return true;
    }

    private void ordenar() {

        registros.sort(
                Comparator.comparingInt(RegistroRanking::puntos)
                        .reversed());
    }

    public List<RegistroRanking> obtenerRanking() {

        return new ArrayList<>(registros);
    }

    public void guardarRanking(String rutaArchivo) throws IOException {

        // Escribir primero en un fichero temporal evita perder
        // el ranking anterior si el guardado falla antes de completarse.

        Path destino = Path.of(rutaArchivo).toAbsolutePath();

        Path temporal = Files.createTempFile(
                destino.getParent(), "ranking-", ".tmp");

        try {

            try (ObjectOutputStream salida = new ObjectOutputStream(
                    new FileOutputStream(temporal.toFile()))) {

                salida.writeObject(registros);
            }

            try {

                Files.move(
                        temporal,
                        destino,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporal,
                        destino,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } finally {

            Files.deleteIfExists(temporal);
        }
    }

    public void cargarRanking(String rutaArchivo) throws IOException {

        File fichero = new File(rutaArchivo);

        if (!fichero.exists()) {

            registros = new ArrayList<>();

            return;
        }

        ArrayList<RegistroRanking> cargados = new ArrayList<>();

        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(fichero))) {

            Object datos = entrada.readObject();

            if (!(datos instanceof ArrayList<?>))

                throw new IOException(
                        "El fichero de ranking no tiene un formato valido");

            for (Object dato : (ArrayList<?>) datos) {

                if (!(dato instanceof RegistroRanking))

                    throw new IOException(
                            "El fichero de ranking contiene un registro no valido");

                cargados.add((RegistroRanking) dato);
            }

        } catch (ClassNotFoundException e) {

            throw new IOException(
                    "El fichero de ranking no tiene un formato valido", e);
        }

        registros = cargados;

        ordenar();
    }
}