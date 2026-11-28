/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

/**
 *
 * @author gelen
 */
public class Reliquia extends Objeto{
    
    public Reliquia(String nombre) {
        super(nombre);
    }

    @Override
    public int getValorEnMonedas() {
        return 100;
    }
    
}
