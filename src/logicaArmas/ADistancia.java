/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logicaArmas;

import objetos.Arma;
import objetos.Municion;
import personajes.Entidad;

/**
 *
 * @author gelen
 */
public class ADistancia extends Alcance{
    private int distanciaMaxima; 
    private Municion municion;

    public ADistancia(int distanciaMaxima, Municion municion) {
        this.distanciaMaxima = distanciaMaxima;
        this.municion = municion;
    }
    
    
    @Override
    public void tratarPifia(Arma arma, Resultado res) {
        if (res.getNumPifias() > arma.getValorPifias()) {
            municion.setCantidad(municion.getCantidad() - 1);
    }
    }

    @Override
    public boolean esAlcanzable(Entidad atacante, Entidad objetivo) {
        int filas = Math.abs(objetivo.getPosicion().getFila() - atacante.getPosicion().getFila());
        int columnas = Math.abs(objetivo.getPosicion().getColumna() - atacante.getPosicion().getColumna());
        int distancia = filas + columnas;

        return municion.getCantidad() > 0
            && (filas == 0 || columnas == 0)
            && distancia > 0
            && distancia <= distanciaMaxima;
    }
    
}
