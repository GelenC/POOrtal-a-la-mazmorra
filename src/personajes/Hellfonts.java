/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import enumeinterfaces.TipoMunicion;
import logicaArmas.ADistancia;
import objetos.ArmaDestreza;
import objetos.Municion;

/**
 *
 * @author gelen (y Marta)
 */

 //arma de destreza
 //arma alcance 2 casillas
//municion infinita
public class Hellfonts extends Enemigo{

    /* (Marta) He modificado el constructor:
    * Cambio Arma por ArmaDestreza para que no se puedan crear Hellfonts con ningún otro tipo de arma 
    * Quito los argumentos predeterminados, ya que de nada sirve meterlos si super ya les da un valor determinado
    * Añado la munición infinita y el alcance a distancia de 2 casillas
    */
    public Hellfonts(ArmaDestreza arma, String nombre, Casilla casilla) {
        super(1, arma, 1, nombre, 2, casilla, 1, 1, 1);
        arma.setValorCritico(3);
        arma.setPoderAtaque(2);
        arma.setValorPifias(1000); 
        Municion municion = new Municion(100000, TipoMunicion.FLECHAS, "Flechas");
        arma.setAlcance(new ADistancia(2, municion));
    }
}
