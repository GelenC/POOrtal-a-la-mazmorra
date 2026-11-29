/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import Juego.Posicion;
import objetos.Arma;

/**
 *
 * @author gelen
 */

 //arma de destreza
 //arma alcance 2 casillas
//municion infinita
public class Hellfonts extends Enemigo{

    public Hellfonts(int valorArmadura, Arma arma, int activacionesPorTurno, String nombre, int salud, Casilla casilla, int fuerza, int destreza, int habilidadMagica) {
        super(1, arma, 1, nombre, 2, casilla, 1, 1, 1);
        arma.setValorCritico(3);
        arma.setPoderAtaque(2);
        arma.setValorPifias(1000); 
    }
    
    
    
}
