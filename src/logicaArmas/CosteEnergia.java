/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logicaArmas;

import personajes.Personaje;

/**
 *
 * @author gelen
 */
public class CosteEnergia extends Coste{

    public CosteEnergia(int cantidad) {
        super(cantidad);
    }

    @Override
    public void ejecutarCoste(Personaje personaje) {
        personaje.setEnergia(Math.max(0, personaje.getEnergia() - getCantidad()));
    }
    
}
