/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import logicaArmas.CuerpoACuerpo;
import objetos.ArmaPotencia;

/**
 *
 * @author gelen (y Marta)
 */

//Troll lanza 4 dados de ataque, como su fuerza es 1, el poder del arma debe ser 3

//arma de potencia
//arma alcance cuerpo a cuerpo
public class Trolls extends Enemigo{

    /* (Marta) He modificado el constructor:
    * Cambio Arma por ArmaPotencia para que no se puedan crear Trolls con ningún otro tipo de arma 
    * Quito los argumentos predeterminados, ya que de nada sirve meterlos si super ya les da un valor determinado
    * Añado el alcance cuerpo a cuerpo
    */
    public Trolls(ArmaPotencia arma, String nombre, Casilla casilla) {
        super(2, arma, 2, nombre, 4, casilla, 1, 1, 1);
        arma.setValorCritico(4);
        arma.setPoderAtaque(3);
        arma.setValorPifias(1000);
        arma.setAlcance(new CuerpoACuerpo());
    }
    
    
}
