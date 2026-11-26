/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import logicaArmas.Resultado;
import enumeinterfaces.EstadoResultado;
import java.util.ArrayList;
import java.util.Random;
import logicaArmas.Alcance;
import logicaArmas.Coste;
import personajes.Entidad;

/**
 *
 * @author gelen
 */

/*
    CAMBIOS UML:
        -Resultado --> Entidad

*/
public class ArmaDestreza extends Arma{

    public ArmaDestreza(int poderAtaque, int valorCritico, int valorPifias, boolean roto, ArrayList<Coste> coste, Alcance alcance, String nombre) {
        super(poderAtaque, valorCritico, valorPifias, roto, coste, alcance, nombre);
    }

    @Override
    public int numeroDeDados(Entidad personaje) {
       return getPoderAtaque() + personaje.getDestreza();
    }
    
}
