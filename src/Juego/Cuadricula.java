/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Juego;

/**
 *
 * @author gelen
 */
public class Cuadricula {
    private Casilla[][] casillas;
    private static int fila=8;
    private static int columna=8;

    public Cuadricula() {
        this.casillas = new Casilla[fila][columna];
    }

    
    
    
    public Casilla[][] getCasillas() {
        return casillas;
    }

    public void setCasillas(Casilla[][] casillas) {
        this.casillas = casillas;
    }
     
     
}
