/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.util.ArrayList;
import objetos.Contenedor;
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
public class Inventario {
    private ArrayList<Objeto> inventario;

    public Inventario() {
        this.inventario = new ArrayList<Objeto>();
    }
    
    public Inventario(ArrayList<Objeto> inventario) {
        this.inventario = inventario;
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
