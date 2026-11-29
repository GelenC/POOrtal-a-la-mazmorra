/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import objetos.Arma;

/**
 *
 * @author gelen
 */

//Troll lanza 4 dados de ataque, como su fuerza es 1, el poder del arma debe ser 3

//arma de potencia
//arma alcance cuerpo a cuerpo
public class Trolls extends Enemigo{

    public Trolls(int valorArmadura, Arma arma, int activacionesPorTurno, String nombre, int salud, Casilla casilla, int fuerza, int destreza, int habilidadMagica) {
        super(2, arma, 2, nombre, 4, casilla, 1, 1, 1);
        arma.setValorCritico(4);
        arma.setPoderAtaque(3);
        arma.setValorPifias(1000);
    }
    
   
    
}
