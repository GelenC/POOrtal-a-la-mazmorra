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
public class CosteMana extends Coste{

    public CosteMana(int cantidad) {
        super(cantidad);
    }

    @Override
    public void ejecutarCoste(Personaje personaje) {
       personaje.setMana(Math.max(0, personaje.getMana() - getCantidad()));
    }
    
}
