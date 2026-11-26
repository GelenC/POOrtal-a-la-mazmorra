/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import java.util.ArrayList;
import logicaArmas.Alcance;
import logicaArmas.Coste;
import logicaArmas.Resultado;
import personajes.Entidad;

/**
 *
 * @author gelen
 */
public class ArmaMagica extends Arma{

    public ArmaMagica(int poderAtaque, int valorCritico, int valorPifias, boolean roto, ArrayList<Coste> coste, Alcance alcance, String nombre) {
        super(poderAtaque, valorCritico, valorPifias, roto, coste, alcance, nombre);
    }

    @Override
    public int numeroDeDados(Entidad personaje) {
       return getPoderAtaque() + personaje.getHabilidadMagica();
    }
    
}
