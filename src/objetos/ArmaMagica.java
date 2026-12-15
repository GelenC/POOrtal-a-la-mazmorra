/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import enumeinterfaces.ModificadorAtributos;
import java.util.ArrayList;
import logicaArmas.Alcance;
import logicaArmas.Coste;
import logicaArmas.Resultado;
import personajes.Entidad;

/**
 *
 * @author gelen
 */
public class ArmaMagica extends Arma implements ModificadorAtributos{
    private int modificadorFuerza;
    private int modificadorDestreza;
    private int modificadorHabilidadMagica;

    public ArmaMagica(int modificadorFuerza, int modificadorDestreza, int modificadorHabilidadMagica, int poderAtaque, int valorCritico, int valorPifias, boolean roto, ArrayList<Coste> coste, Alcance alcance, String nombre) {
        super(poderAtaque, valorCritico, valorPifias, roto, coste, alcance, nombre);
        this.modificadorFuerza = modificadorFuerza;
        this.modificadorDestreza = modificadorDestreza;
        this.modificadorHabilidadMagica = modificadorHabilidadMagica;
    }
    

    @Override
    public int numeroDeDados(Entidad personaje) {
       return getPoderAtaque() + personaje.getHabilidadMagica();
    }
    @Override
    public int getModificadorFuerza() {
        return modificadorFuerza;
    }

    public void setModificadorFuerza(int modificadorFuerza) {
        this.modificadorFuerza = modificadorFuerza;
    }
    @Override
    public int getModificadorDestreza() {
        return modificadorDestreza;
    }

    public void setModificadorDestreza(int modificadorDestreza) {
        this.modificadorDestreza = modificadorDestreza;
    }
    @Override
    public int getModificadorHabilidadMagica() {
        return modificadorHabilidadMagica;
    }

    public void setModificadorHabilidadMagica(int modificadorHabilidadMagica) {
        this.modificadorHabilidadMagica = modificadorHabilidadMagica;
    }
    
}
