/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Cuadricula;
import Juego.Posicion;
import objetos.Arma;

/**
 *
 * @author gelen
 */
public abstract class Enemigo extends Entidad{
    private int valorArmadura;
    private Arma arma;
    private int activacionesPorTurno;

    public Enemigo(int valorArmadura, Arma arma, int activacionesPorTurno, String nombre, int salud, Posicion posicion, int fuerza, int destreza, int habilidadMagica) {
        super(nombre, salud, posicion, fuerza, destreza, habilidadMagica);
        this.valorArmadura = valorArmadura;
        this.arma = arma;
        this.activacionesPorTurno = activacionesPorTurno;
    }
    

    @Override
    public void mover(Posicion newPos, Cuadricula cuadricula) {
        
    }

    @Override
    public void atacar(Entidad entidad, Arma arma) {
        
    }

    public int getValorArmadura() {
        return valorArmadura;
    }

    public void setValorArmadura(int valorArmadura) {
        this.valorArmadura = valorArmadura;
    }

    public Arma getArma() {
        return arma;
    }

    public void setArma(Arma arma) {
        this.arma = arma;
    }

    public int getActivacionesPorTurno() {
        return activacionesPorTurno;
    }

    public void setActivacionesPorTurno(int activacionesPorTurno) {
        this.activacionesPorTurno = activacionesPorTurno;
    }
    
    
    
}
