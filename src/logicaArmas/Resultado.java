/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logicaArmas;

import enumeinterfaces.EstadoResultado;

/**
 *
 * @author gelen
 */
public record Resultado(
        EstadoResultado estado,
        int numImpactos,
        int numPifias) {

    public Resultado(EstadoResultado estado, int numImpactos, int numPifias) {
        this.estado = estado;
        this.numImpactos = numImpactos;
        this.numPifias = numPifias;
    }

    public EstadoResultado getEstado() {
        return estado;
    }

    public int getNumImpactos() {
        return numImpactos;
    }

    public int getNumPifias() {
        return numPifias;
    }
 
}
