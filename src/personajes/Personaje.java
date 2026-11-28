/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import Juego.Inventario;
import Juego.Posicion;
import Juego.Cuadricula;
import enumeinterfaces.ModificadorAtributos;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import logicaArmas.CosteMana;
import logicaArmas.Resultado;
import objetos.Arma;
import objetos.ArmaMagica;
import objetos.Armadura;
import objetos.ArmaduraMagica;
import objetos.Contenedor;
import objetos.Objeto;

/**
 *
 * @author gelen
 */

/*
FALTA:
    -¿Cuáles son los valores iniciales del personaje al comenzar la partida en: energía-maná-vida-acciones?
    -¿Se especifica que los valores posteriores no pueden superar a los maximos originales? Salud <= SALUD_MAXIMA / NO ESPECIFICO TOPE DE ACCIONES

*/
public class Personaje extends Entidad{
    public static final int ENERGIA_MAXIMA = 5;
    public static final int MANA_MAXIMO = 5;
    public static final int SALUD_MAXIMA = 5;
    
    private int mana;
    private int energia;
    private Inventario inventario;
    private Arma armaDerecha;
    private Arma armaIzquierda;
    private Armadura armadura;
    private int accionesRestantes;

    public Personaje(int mana, int energia, Inventario inventario, Arma armaDerecha, Arma armaIzquierda, Armadura armadura, int accionesRestantes, String nombre, int salud, Posicion posicion, int fuerza, int destreza, int habilidadMagica) {
        super(nombre, salud, posicion, fuerza, destreza, habilidadMagica);
        this.mana = mana;
        this.energia = energia;
        this.inventario = inventario;
        this.armaDerecha = armaDerecha;
        this.armaIzquierda = armaIzquierda;
        this.armadura = armadura;
        this.accionesRestantes = accionesRestantes;
    }

    
    @Override
    public void mover(Posicion newPos, Cuadricula cuadricula) {
        if(this.getAccionesRestantes()>0 &&
                newPos.existe() &&
                getPosicion().posibleMover(newPos) &&
                cuadricula.getCasillas()[newPos.getFila()][newPos.getColumna()].libre()){
            
            cuadricula.getCasillas()[getPosicion().getFila()][getPosicion().getColumna()].setEntidad(null);
            this.setPosicion(newPos);
            cuadricula.getCasillas()[newPos.getFila()][newPos.getColumna()].setEntidad(this);
            setAccionesRestantes(accionesRestantes-1);         
        }
    }

    @Override
    public void atacar(Entidad entidad, Arma arma) {
   
    //VERIFICAR SI SE PUEDE ATACAR 
    if (arma == null ||
        !(entidad instanceof Enemigo) ||
        entidad.getSalud() <= 0 ||
        getAccionesRestantes() <= 0) {
            return;
}
    
    int costeEnergia = 0;
    int costeMana = 0;
    for (Coste coste : arma.getCoste()) {
        if (coste instanceof CosteEnergia) {
            costeEnergia += coste.getCantidad();
        }  
        else if (coste instanceof CosteMana) {
            costeMana += coste.getCantidad();
        }
    }
    //CONDICIONES
       if(arma.isRoto() ||
            getEnergia() < costeEnergia || 
            getMana() < costeMana ||
            (arma != armaDerecha && arma != armaIzquierda) ||
            !arma.getAlcance().esAlcanzable(this, entidad)){
                return;
       }
       
       
   //LOGICA DE ATAQUE A ENEMIGO 
        Resultado res = arma.calcularResultado(arma.numeroDeDados(this));
        int provSalud=entidad.getSalud();
        int armadura = ((Enemigo) entidad).getValorArmadura();
        
        int danio = Math.max(0, res.getNumImpactos() - armadura);
        entidad.setSalud(Math.max(0, provSalud - danio));

            
     //ACTUALIZAR VALORES DEL PERSONAJE  
            setAccionesRestantes(accionesRestantes-1);
            for(Coste coste: arma.getCoste()){
                coste.ejecutarCoste(this);
            }
            arma.getAlcance().tratarPifia(arma, res);
            if (arma.isRoto()) {
                if (armaDerecha == arma)
                    armaDerecha = null;
                if (armaIzquierda == arma)
                    armaIzquierda = null;
            }
    }

    public void descansar(){
        if(accionesRestantes>=2){
            this.energia = ENERGIA_MAXIMA;
            this.mana = MANA_MAXIMO;
            if(this.getSalud()<SALUD_MAXIMA)
                this.setSalud(this.getSalud()+1);
            this.accionesRestantes=this.accionesRestantes-2;
        }
    }
    public void equipar(Objeto objeto, boolean manoDerecha){
        if(getAccionesRestantes()<=0 ||
            !inventario.buscar(objeto))
                return;
        
        if(objeto instanceof Arma){
            if(((Arma) objeto).isRoto())
                return;
            if (objeto == armaDerecha || objeto == armaIzquierda)
                return;
            if(manoDerecha)
                armaDerecha = (Arma)objeto;
            else
                armaIzquierda = (Arma)objeto;
        }
        else if(objeto instanceof Armadura){
            armadura = (Armadura) objeto;
        }
        else
            return;
        setAccionesRestantes(accionesRestantes - 1);
    }
    
    public void buscar(Contenedor contenedor){
        if(contenedor == null ||
           contenedor.getObjetos().isEmpty() ||
           getAccionesRestantes()<=0 ||
           !contenedor.contenedorAdyacente(getPosicion()))
                return;
        
        for(Objeto c: contenedor.getObjetos()){
            inventario.anadir(c);
        }
        contenedor.vaciar();
        accionesRestantes--;
        
    }
    
   //GETTERS SOBREESCRITOS

    @Override
    public int getHabilidadMagica() {
       int habMagica = super.getHabilidadMagica();
       if (armadura instanceof ModificadorAtributos)
            habMagica += ((ModificadorAtributos) armadura).getModificadorHabilidadMagica();

        if (armaDerecha instanceof ModificadorAtributos)
            habMagica += ((ModificadorAtributos) armaDerecha).getModificadorHabilidadMagica();
        if (armaIzquierda instanceof ModificadorAtributos)
            habMagica += ((ModificadorAtributos) armaIzquierda).getModificadorHabilidadMagica();

        return habMagica;
    }

    @Override
    public int getDestreza() {
        int destreza = super.getDestreza();
        if (armadura instanceof ModificadorAtributos)
            destreza += ((ModificadorAtributos) armadura).getModificadorDestreza();
        if (armaDerecha instanceof ModificadorAtributos)
            destreza += ((ModificadorAtributos) armaDerecha).getModificadorDestreza();
        if (armaIzquierda instanceof ModificadorAtributos)
            
            destreza += ((ModificadorAtributos) armaIzquierda).getModificadorDestreza();
        return destreza;
    }

    @Override
    public int getFuerza() {
       int fuerza = super.getFuerza();
        if (armadura instanceof ModificadorAtributos)
            fuerza += ((ModificadorAtributos) armadura).getModificadorFuerza();
        if (armaDerecha instanceof ModificadorAtributos)
            fuerza += ((ModificadorAtributos) armaDerecha).getModificadorFuerza();
        if (armaIzquierda instanceof ModificadorAtributos)
            fuerza += ((ModificadorAtributos) armaIzquierda).getModificadorFuerza();
        return fuerza;
    }
    
    
  //GETTERS Y SETTERS  

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = mana;
    }

    public int getEnergia() {
        return energia;
    }

    public void setEnergia(int energia) {
        this.energia = energia;
    }

    public Inventario getInventario() {
        return inventario;
    }

    public void setInventario(Inventario inventario) {
        this.inventario = inventario;
    }

    public Arma getArmaDerecha() {
        return armaDerecha;
    }

    public void setArmaDerecha(Arma armaDerecha) {
        this.armaDerecha = armaDerecha;
    }

    public Arma getArmaIzquierda() {
        return armaIzquierda;
    }

    public void setArmaIzquierda(Arma armaIzquierda) {
        this.armaIzquierda = armaIzquierda;
    }

    public Armadura getArmadura() {
        return armadura;
    }

    public void setArmadura(Armadura armadura) {
        this.armadura = armadura;
    }

    public int getAccionesRestantes() {
        return accionesRestantes;
    }

    public void setAccionesRestantes(int accionesRestantes) {
        this.accionesRestantes = accionesRestantes;
    }
   
    
    
}
