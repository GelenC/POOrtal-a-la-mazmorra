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

//arma de potencia
//arma alcance cuerpo a cuerpo
public class Myrias extends Enemigo{

    /* (Marta) He modificado el constructor:
    * Cambio Arma por ArmaPotencia para que no se puedan crear Myrias con ningún otro tipo de arma 
    * Quito los argumentos predeterminados, ya que de nada sirve meterlos si super ya les da un valor determinado
    * Añado el alcance cuerpo a cuerpo
    */
    public Myrias(ArmaPotencia arma, String nombre, Casilla casilla) {
        super(1, arma, 1, nombre, 2, casilla, 1, 1, 1);
        arma.setValorCritico(2);
        arma.setPoderAtaque(1);
        arma.setValorPifias(1000);
        arma.setAlcance(new CuerpoACuerpo());
    }   
}
