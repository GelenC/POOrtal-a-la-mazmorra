/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

/**
 *
 * @author gelen
 */

//FALTA ARMADURA MAGICA AUN
public class Armadura extends Objeto {
    private int poderProteccion;

    public Armadura(int poderProteccion, String nombre) {
        super(nombre);
        this.poderProteccion = poderProteccion;
    }
    

    @Override
    public int getValorEnMonedas() {
       return poderProteccion;
    }

    public int getPoderProteccion() {
        return poderProteccion;
    }

    public void setPoderProteccion(int poderProteccion) {
        this.poderProteccion = poderProteccion;
    }
    
    
    
}
