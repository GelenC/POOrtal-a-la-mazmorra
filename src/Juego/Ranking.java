/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

/**
 *
 * @author olaya
 */
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class Ranking {
    private ArrayList<RegistroRanking> registros;

    public Ranking() {
        this.registros = new ArrayList<>();
    }

    public void registrarPartida(String nombre, int puntos) {
        registros.add(new RegistroRanking(nombre, puntos));
        ordenar();
    }

    private void ordenar() {
        registros.sort(Comparator.comparingInt(RegistroRanking::puntos).reversed());
    }

    public List<RegistroRanking> obtenerRanking() {
        return new ArrayList<>(registros);
    }
    
    public void guardarRanking(String rutaArchivo) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(rutaArchivo))) {
            salida.writeObject(registros);
        }
    }

    @SuppressWarnings("unchecked")
    public void cargarRanking(String rutaArchivo) throws IOException {
        File fichero = new File(rutaArchivo);
        if (!fichero.exists()) {
            registros = new ArrayList<>();
            return;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(fichero))) {
            registros = (ArrayList<RegistroRanking>) entrada.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("El fichero de ranking no tiene un formato valido", e);
        }
    }
}