/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import enumeinterfaces.ModificadorAtributos;

/**
 *
 * @author gelen
 */
public class ArmaduraMagica extends Armadura implements ModificadorAtributos{
    private int modificadorFuerza;
    private int modificadorDestreza;
    private int modificadorHabilidadMagica;

    public ArmaduraMagica(int modificadorFuerza, int modificadorDestreza, int modificadorHabilidadMagica, int poderProteccion, String nombre) {
        super(poderProteccion, nombre);
        this.modificadorFuerza = modificadorFuerza;
        this.modificadorDestreza = modificadorDestreza;
        this.modificadorHabilidadMagica = modificadorHabilidadMagica;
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
