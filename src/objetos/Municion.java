/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import enumeinterfaces.TipoMunicion;

/**
 *
 * @author gelen
 */
public class Municion extends Objeto{
    private int cantidad;
    private TipoMunicion tipo;

    public Municion(int cantidad, TipoMunicion tipo, String nombre) {
        super(nombre);
        this.cantidad = Math.max(0, cantidad);
        this.tipo = tipo;
}

   
    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = Math.max(0, cantidad);
    }

    public TipoMunicion getTipo() {
        return tipo;
    }

    public void setTipo(TipoMunicion tipo) {
        this.tipo = tipo;
    }

    @Override
    public int getValorEnMonedas() {
        return cantidad;
    }
    
    
}
