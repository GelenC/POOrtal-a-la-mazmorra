/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import enumeinterfaces.TipoMunicion;
import java.io.Serializable;
import java.util.ArrayList;
import objetos.Contenedor;
import objetos.Municion;
import objetos.Objeto;
import objetos.Reliquia;

/**
 *
 * @author gelen
 */
/*
    CAMBIOS UML:
        -buscar
        
        añadidos
            -anadir
            -eliminar
            -limpiar
*/
public class Inventario implements Serializable{
    private ArrayList<Objeto> inventario;

    public Inventario() {
        this.inventario = new ArrayList<Objeto>();
    }
    
    public Inventario(ArrayList<Objeto> inventario) {
        this.inventario = inventario;
    }
    
    public Municion buscarMunicion(TipoMunicion tipo) {
    for (Objeto objeto : inventario) {
        if (objeto instanceof Municion) {
            Municion municion = (Municion) objeto;

            if (municion.getTipo() == tipo &&
                municion.getCantidad() > 0) {
                return municion;
            }
        }
    }
    return null;
}
    
    public boolean tieneReliquia() {
        for (Objeto objeto : inventario) {
            if (objeto instanceof Reliquia)
                return true;
        }
        return false;
    }
    
    public int ValorTotal() {
        int total = 0;
        for (Objeto objeto : inventario) {
            total += objeto.getValorEnMonedas();
        }
        return total;
    }
    
    public boolean buscar(Objeto objeto) {
        return inventario.contains(objeto);  
    }
    
    public void anadir(Objeto objeto) {
        inventario.add(objeto);
    }

    public void eliminar(Objeto objeto) {
        inventario.remove(objeto);
    }

    public void limpiar() {
        inventario.clear();
    }
   
    public ArrayList<Objeto> getInventario() {
        return inventario;
    }

    public void setInventario(ArrayList<Objeto> inventario) {
        this.inventario = inventario;
    }
    
    
}
