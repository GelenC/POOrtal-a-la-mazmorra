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
import logicaArmas.CosteEnergia;
import logicaArmas.CosteMana;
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
        setCoste(coste);
        this.alcance = alcance;
    }

    private void validarCostes(ArrayList<Coste> coste) {
        if (coste == null || coste.size() < 1 || coste.size() > 2) {
            throw new IllegalArgumentException("Debe haber uno o dos costes");
        }

        int energia = 0;
        int mana = 0;

        for (Coste c : coste) {
            if (c instanceof CosteEnergia)
                energia++;
            else if (c instanceof CosteMana)
                mana++;
            else
                throw new IllegalArgumentException("Coste no válido");
        }   

        if (energia > 1 || mana > 1) {
            throw new IllegalArgumentException("No se pueden repetir tipos de coste");
        }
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
    public int getValorEnMonedas(){ //no especifica cómo redondear 
        if (roto)
            return poderAtaque / 2;
        return poderAtaque;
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
        return new ArrayList<>(coste);
    }

    public void setCoste(ArrayList<Coste> coste) {
        validarCostes(coste);
        this.coste = new ArrayList<>(coste);
    }

    public Alcance getAlcance() {
        return alcance;
    }

    public void setAlcance(Alcance alcance) {
        this.alcance = alcance;
    }
    
    
    
}
