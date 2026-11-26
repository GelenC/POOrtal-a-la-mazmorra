/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

import java.util.ArrayList;
import objetos.Contenedor;
import objetos.Objeto;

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

    public Objeto buscar(int pos) {
        return inventario.get(pos);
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
