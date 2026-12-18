/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.io.Serializable;
import java.util.UUID;

/**
 *
 * @author olaya
 */
public record RegistroRanking(
        String nombre,
        int puntos,
        UUID idPartida) implements Serializable {

    // Mantiene la compatibilidad con el constructor anterior.
    public RegistroRanking(String nombre, int puntos) {

        this(nombre, puntos, UUID.randomUUID());
    }
}