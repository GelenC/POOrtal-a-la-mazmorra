/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import Juego.Posicion;
import objetos.Arma;
import objetos.Armadura;

/**
 *
 * @author gelen
 */

//arma de potencia
//arma alcance cuerpo a cuerpo
public class Revenants extends Enemigo{

    public Revenants(int valorArmadura, Arma arma, int activacionesPorTurno, String nombre, int salud, Casilla casilla, int fuerza, int destreza, int habilidadMagica) {
        super(0, arma, 1, nombre, 2, casilla, 1, 1, 1);
        arma.setValorCritico(2);
        arma.setPoderAtaque(1);
        arma.setValorPifias(1000);
    }
    
    
    
}
