/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package logicaArmas;

import objetos.Arma;
import personajes.Entidad;


/**
 *
 * @author gelen
 */
public class CuerpoACuerpo extends Alcance{

    @Override
    public void tratarPifia(Arma arma, Resultado res) {
        if (res.getNumPifias() > arma.getValorPifias()) {
            arma.setRoto(true);
    }
    }

    @Override
    public boolean esAlcanzable(Entidad atacante, Entidad objetivo) {
        return atacante.getPosicion().posibleMover(objetivo.getPosicion());
    }
}
