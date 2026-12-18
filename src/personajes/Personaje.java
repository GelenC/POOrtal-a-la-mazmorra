/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package personajes;

import Juego.Casilla;
import Juego.Inventario;
import enumeinterfaces.ModificadorAtributos;
import logicaArmas.ADistancia;
import logicaArmas.Coste;
import logicaArmas.CosteEnergia;
import logicaArmas.CosteMana;
import logicaArmas.Resultado;
import objetos.Arma;
import objetos.Armadura;
import objetos.Contenedor;
import objetos.Objeto;

/**
 *
 * @author gelen (y Marta)
 */
public class Personaje extends Entidad {

    public static final int ENERGIA_MAXIMA = 5;
    public static final int MANA_MAXIMO = 5;
    public static final int SALUD_MAXIMA = 5;
    public static final int ACCIONES_POR_TURNO = 2;

    private int mana;
    private int energia;
    private final int energiaMaxima;
    private final int manaMaximo;
    private Inventario inventario;
    private Arma armaDerecha;
    private Arma armaIzquierda;
    private Armadura armadura;
    private int accionesRestantes;
    private int puntos;

    // Constructor original.
    public Personaje(int mana, int energia, Inventario inventario,
            Arma armaDerecha, Arma armaIzquierda, Armadura armadura,
            int accionesRestantes, String nombre, int salud,
            Casilla casilla, int fuerza, int destreza,
            int habilidadMagica) {

        this(mana, energia, inventario, armaDerecha, armaIzquierda,
                armadura, accionesRestantes, nombre,
                Math.max(SALUD_MAXIMA, salud), salud,
                casilla, fuerza, destreza, habilidadMagica);
    }

    // Constructor con salud máxima y salud actual.
    public Personaje(int mana, int energia, Inventario inventario,
            Arma armaDerecha, Arma armaIzquierda, Armadura armadura,
            int accionesRestantes, String nombre,
            int saludMaxima, int salud,
            Casilla casilla, int fuerza, int destreza,
            int habilidadMagica) {

        super(nombre, saludMaxima, salud, casilla,
                fuerza, destreza, habilidadMagica);

        this.energiaMaxima = Math.max(ENERGIA_MAXIMA, energia);
        this.manaMaximo = Math.max(MANA_MAXIMO, mana);
        this.mana = Math.max(0, mana);
        this.energia = Math.max(0, energia);
        this.inventario = inventario;
        this.armaDerecha = armaDerecha;
        this.armaIzquierda = armaIzquierda;
        this.armadura = armadura;
        this.accionesRestantes = accionesRestantes;
    }

    /* (Marta) CAMBIO VOID A BOOLEAN */

    @Override
    public boolean mover(Casilla destino) {

        if (getSalud() > 0 &&
                getCasilla() != null &&
                this.getAccionesRestantes() > 0 &&
                destino != null &&
                getPosicion().posibleMover(destino.getPosicion()) &&
                destino.libre()) {

            getCasilla().setEntidad(null);

            destino.setEntidad(this);

            setAccionesRestantes(accionesRestantes - 1);

            return true;
        }

        return false;
    }

    /* (Marta) CAMBIO VOID A RESULTADO.
       He añadido también return null y return res */

    @Override
    public Resultado atacar(Entidad entidad, Arma arma) {

        // VERIFICAR SI SE PUEDE ATACAR

        if (getSalud() <= 0 ||
                getCasilla() == null ||
                arma == null ||
                arma.getAlcance() == null ||
                arma.getCoste() == null ||
                arma.isRoto() ||
                !(entidad instanceof Enemigo) ||
                entidad.getSalud() <= 0 ||
                entidad.getCasilla() == null ||
                getAccionesRestantes() <= 0 ||
                (arma != armaDerecha && arma != armaIzquierda)) {

            return null;
        }

        int costeEnergia = 0;
        int costeMana = 0;

        for (Coste coste : arma.getCoste()) {

            if (coste instanceof CosteEnergia)
                costeEnergia += coste.getCantidad();

            else if (coste instanceof CosteMana)
                costeMana += coste.getCantidad();
        }

        if (getEnergia() < costeEnergia ||
                getMana() < costeMana ||
                !arma.getAlcance().esAlcanzable(this, entidad))
            return null;

        // Cargar la munición del inventario (corrección 2).

        if (arma.getAlcance() instanceof ADistancia) {

            ADistancia alcance = (ADistancia) arma.getAlcance();

            if (!alcance.cargarMunicion(inventario))
                return null;
        }

        // LOGICA DE ATAQUE A ENEMIGO

        Resultado res = arma.calcularResultado(
                arma.numeroDeDados(this));

        int provSalud = entidad.getSalud();

        int armadura = ((Enemigo) entidad).getValorArmadura();

        int danio = Math.max(0, res.getNumImpactos() - armadura);

        entidad.setSalud(Math.max(0, provSalud - danio));

        // ACTUALIZAR VALORES DEL PERSONAJE

        setAccionesRestantes(accionesRestantes - 1);

        for (Coste coste : arma.getCoste())
            coste.ejecutarCoste(this);

        arma.getAlcance().tratarPifia(arma, res);

        if (arma.isRoto()) {

            if (armaDerecha == arma)
                armaDerecha = null;

            if (armaIzquierda == arma)
                armaIzquierda = null;
        }

        return res;
    }

    // Descansar consume una acción.
    public boolean descansar() {

        if (getSalud() <= 0 || accionesRestantes < 1)
            return false;

        energia = energiaMaxima;
        mana = manaMaximo;

        if (getSalud() < getSaludMaxima())
            setSalud(getSalud() + 1);

        accionesRestantes--;

        return true;
    }

    public boolean equipar(Objeto objeto, boolean manoDerecha) {

        if (getSalud() <= 0 ||
                accionesRestantes <= 0 ||
                objeto == null ||
                !inventario.buscar(objeto))
            return false;

        if (objeto instanceof Arma) {

            Arma nueva = (Arma) objeto;

            if (nueva.isRoto() ||
                    nueva == armaDerecha ||
                    nueva == armaIzquierda)
                return false;

            if (manoDerecha)
                armaDerecha = nueva;

            else
                armaIzquierda = nueva;

        } else if (objeto instanceof Armadura) {

            if (objeto == armadura)
                return false;

            armadura = (Armadura) objeto;

        } else {

            return false;
        }

        accionesRestantes--;

        return true;
    }

    public boolean buscar(Contenedor contenedor) {

        if (getSalud() <= 0 ||
                getCasilla() == null ||
                contenedor == null ||
                contenedor.getObjetos().isEmpty() ||
                accionesRestantes <= 0 ||
                !contenedor.contenedorAdyacente(getPosicion()))
            return false;

        for (Objeto c : contenedor.getObjetos())
            inventario.anadir(c);

        contenedor.vaciar();

        accionesRestantes--;

        return true;
    }

    // (Marta) Método para reestablecer las acciones de los personajes.

    public void reestablecerAcciones() {

        accionesRestantes = ACCIONES_POR_TURNO;
    }

    // GETTERS SOBREESCRITOS

    @Override
    public int getHabilidadMagica() {

        int habMagica = super.getHabilidadMagica();

        if (armadura instanceof ModificadorAtributos)

            habMagica += ((ModificadorAtributos) armadura)
                    .getModificadorHabilidadMagica();

        if (armaDerecha instanceof ModificadorAtributos)

            habMagica += ((ModificadorAtributos) armaDerecha)
                    .getModificadorHabilidadMagica();

        if (armaIzquierda instanceof ModificadorAtributos)

            habMagica += ((ModificadorAtributos) armaIzquierda)
                    .getModificadorHabilidadMagica();

        return habMagica;
    }

    @Override
    public int getDestreza() {

        int destreza = super.getDestreza();

        if (armadura instanceof ModificadorAtributos)

            destreza += ((ModificadorAtributos) armadura)
                    .getModificadorDestreza();

        if (armaDerecha instanceof ModificadorAtributos)

            destreza += ((ModificadorAtributos) armaDerecha)
                    .getModificadorDestreza();

        if (armaIzquierda instanceof ModificadorAtributos)

            destreza += ((ModificadorAtributos) armaIzquierda)
                    .getModificadorDestreza();

        return destreza;
    }

    @Override
    public int getFuerza() {

        int fuerza = super.getFuerza();

        if (armadura instanceof ModificadorAtributos)

            fuerza += ((ModificadorAtributos) armadura)
                    .getModificadorFuerza();

        if (armaDerecha instanceof ModificadorAtributos)

            fuerza += ((ModificadorAtributos) armaDerecha)
                    .getModificadorFuerza();

        if (armaIzquierda instanceof ModificadorAtributos)

            fuerza += ((ModificadorAtributos) armaIzquierda)
                    .getModificadorFuerza();

        return fuerza;
    }

    // GETTERS Y SETTERS

    public int getEnergiaMaxima() {
        return energiaMaxima;
    }

    public int getManaMaximo() {
        return manaMaximo;
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(mana, manaMaximo));
    }

    public int getEnergia() {
        return energia;
    }

    public void setEnergia(int energia) {
        this.energia = Math.max(0, Math.min(energia, energiaMaxima));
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

    // (Marta) Para guardar la puntuación de cada personaje.

    public int getPuntos() {
        return puntos;
    }

    // (Olaya) PUNTUACION

    public int calcularPuntuacion() {

        puntos = inventario.ValorTotal();

        // Los objetos equipados suelen estar también
        // en el inventario.
        // Solo sumamos los que no estén ya contabilizados.

        if (armaDerecha != null &&
                !inventario.buscar(armaDerecha))

            puntos += armaDerecha.getValorEnMonedas();

        if (armaIzquierda != null &&
                armaIzquierda != armaDerecha &&
                !inventario.buscar(armaIzquierda))

            puntos += armaIzquierda.getValorEnMonedas();

        if (armadura != null &&
                !inventario.buscar(armadura))

            puntos += armadura.getValorEnMonedas();

        return puntos;
    }
}