/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logicaArmas;

import java.io.Serializable;
import objetos.Arma;
import personajes.Entidad;


/**
 *
 * @author gelen
 */
public abstract class Alcance implements Serializable{
    public abstract void tratarPifia(Arma arma, Resultado res);
    public abstract boolean esAlcanzable(Entidad atacante, Entidad objetivo);
    
    
}
