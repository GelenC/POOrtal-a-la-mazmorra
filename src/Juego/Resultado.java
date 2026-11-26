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
public class Resultado {
    private EstadoResultado estado;
    private int numImpactos;
    private int numPifias;

    public Resultado(EstadoResultado estado, int numImpactos, int numPifias) {
        this.estado = estado;
        this.numImpactos = numImpactos;
        this.numPifias = numPifias;
    }

    public EstadoResultado getEstado() {
        return estado;
    }

    public void setEstado(EstadoResultado estado) {
        this.estado = estado;
    }

    public int getNumImpactos() {
        return numImpactos;
    }

    public void setNumImpactos(int numImpactos) {
        this.numImpactos = numImpactos;
    }

    public int getNumPifias() {
        return numPifias;
    }

    public void setNumPifias(int numPifias) {
        this.numPifias = numPifias;
    }
    
    
}
