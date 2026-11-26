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
        int filaObjetivo= objetivo.getPosicion().getFila();
        int filaAtacante=atacante.getPosicion().getFila();
        
        int ColumnaObjetivo= objetivo.getPosicion().getColumna();
        int ColumnaAtacante=atacante.getPosicion().getColumna();
        
        if(filaObjetivo == filaAtacante){
            if(ColumnaObjetivo== ColumnaAtacante-1 ||
                ColumnaObjetivo== ColumnaAtacante+1 )
                return true;
        }
        else{
            if(ColumnaObjetivo == ColumnaAtacante){
                if(filaObjetivo== filaAtacante-1 ||
                filaObjetivo== filaAtacante+1)
                    return true;
            }    
        }

        return false;
    }
    
}
