/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package objetos;

import logicaArmas.Resultado;
import enumeinterfaces.EstadoResultado;
import java.util.ArrayList;
import java.util.Random;
import logicaArmas.Alcance;
import logicaArmas.Coste;
import personajes.Entidad;

/**
 *
 * @author gelen
 */

/*
     UML CAMBIADO:
        Se cambia el metodo de calcular resultado a uno en común 
        y se crea uno abstracto para calcular el número de dados a lanzar
*/
public abstract class Arma extends Objeto{
    private int poderAtaque;
    private int valorCritico;
    private int valorPifias;
    private boolean roto;
    private ArrayList<Coste> coste;
    private Alcance alcance;

    public Arma(int poderAtaque, int valorCritico, int valorPifias, boolean roto, ArrayList<Coste> coste, Alcance alcance, String nombre) {
        super(nombre);
        this.poderAtaque = poderAtaque;
        this.valorCritico = valorCritico;
        this.valorPifias = valorPifias;
        this.roto = roto;
        this.coste = coste;
        this.alcance = alcance;
    }

    


    public abstract int numeroDeDados(Entidad personaje);
    
    public Resultado calcularResultado(int numDados){
        Random random = new Random();
        int numImpactos=0;
        int numPifias=0;
        EstadoResultado estadorRes=EstadoResultado.NORMAL;
        
        for(int i=0; i<numDados; i++){
            int dado = random.nextInt(6) + 1;
                switch (dado) {
                    case 1:{
                        numPifias++;
                        break;
                    }
                    case 2: {
                        break;
                    }
                    case 3:{
                        if(i==0)
                            numImpactos++;
                        break;
                    }
                    case 4,5:{
                        numImpactos++;
                        break;
                    }
                    case 6:{
                        if(i==0){
                            estadorRes=EstadoResultado.CRITICO;
                            numImpactos = getValorCritico();
                        }
                        else{
                            numImpactos++;
                        }
                        break;
                    }
                    default:
                        throw new AssertionError();
                }    
        }
        return new Resultado(estadorRes, numImpactos, numPifias);
    }
    
    @Override
    public int getValorEnMonedas(){
        return poderAtaque;
    }
    
    public boolean estaRoto(){
        return roto; //EN ALCANCE/CUERPO A CUERPO/TRATAR PIFIA DESARROLLAMOS EL ROMPER
    }

    public int getPoderAtaque() {
        return poderAtaque;
    }

    public void setPoderAtaque(int poderAtaque) {
        this.poderAtaque = poderAtaque;
    }

    public int getValorCritico() {
        return valorCritico;
    }

    public void setValorCritico(int valorCritico) {
        this.valorCritico = valorCritico;
    }

    public int getValorPifias() {
        return valorPifias;
    }

    public void setValorPifias(int valorPifias) {
        this.valorPifias = valorPifias;
    }

    public boolean isRoto() {
        return roto;
    }

    public void setRoto(boolean roto) {
        this.roto = roto;
    }

    public ArrayList<Coste> getCoste() {
        return coste;
    }

    public void setCoste(ArrayList<Coste> coste) {
        this.coste = coste;
    }

    public Alcance getAlcance() {
        return alcance;
    }

    public void setAlcance(Alcance alcance) {
        this.alcance = alcance;
    }
    
    
    
}
