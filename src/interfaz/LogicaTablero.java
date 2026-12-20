/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaz;

import Juego.Casilla;
import Juego.InicializadorPartida;
import Juego.Juego;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import objetos.Contenedor;
import personajes.Enemigo;
import personajes.Hellfonts;
import personajes.Myrias;
import personajes.Personaje;
import personajes.Revenants;
import personajes.Trolls;

/**
 *
 * @author gelen
 */
public class LogicaTablero {
     private ArrayList<JButton> botones;
     private Personaje[] personajes = new Personaje[2];
     private ArrayList<Contenedor> contenedores = new ArrayList<>();
     private InicializadorPartida inicializador = new InicializadorPartida();
     private ArrayList<Casilla> obstaculos = new ArrayList<>();
     private ArrayList<Revenants> revenants = new ArrayList<>();
     private ArrayList<Trolls> trolls = new ArrayList<>();
     private ArrayList<Hellfonts> hellfont = new ArrayList<>();
     private ArrayList<Myrias> myrias = new ArrayList<>();
 
     private Juego juego;
     
    /*
      private ImageIcon iconoPersonaje = new ImageIcon(getClass().getResource("/imagenes/personaje.png"));
     private ImageIcon iconoContenedor = new ImageIcon(getClass().getResource("/imagenes/contenedor.png"));
     */

    
    public LogicaTablero(JPanel tablero, int numJugadores) {
        this.botones = new ArrayList<>();
        
        for (Component componente : tablero.getComponents()) {
            if (componente instanceof JButton) {
                botones.add((JButton) componente);
            }
        }
        ocultarBotones();
        crearPartida(numJugadores);
        PanelFondo panel = (PanelFondo) tablero;
        
        for(int i=0; i<8; i++){
            for(int a=0; a<8; a++){
                Contenedor cnt = juego.getCasillas()[i][a].getContenedor();
                if(cnt!=null )
                    contenedores.add(cnt);  
            }
        }
        
        for(int i=0; i<8; i++){
            for(int a=0; a<8; a++){
                Casilla cas=juego.getCasillas()[i][a];
                if(cas.isObstaculo())
                    obstaculos.add(cas);
            }
        }
        
        for(int i=0; i<juego.getEnemigos().size(); i++){
            Enemigo enemigo =juego.getEnemigos().get(i);
            if(enemigo instanceof Revenants){
                revenants.add((Revenants)enemigo);
            }
            else if(enemigo instanceof Trolls){
                trolls.add((Trolls)enemigo);
            }
            else if(enemigo instanceof Hellfonts){
                hellfont.add((Hellfonts)enemigo);
            }
            else if(enemigo instanceof Myrias){
                myrias.add((Myrias)enemigo);
            }
            
        }
        
        
        panel.setImagenes(juego.getPersonajes(), contenedores, obstaculos, revenants, trolls, hellfont, myrias,juego.getCasillas()[juego.getPosicionSalida().getFila()][juego.getPosicionSalida().getColumna()]);
        configurarMovimiento(tablero);
        
        
    }
    
    public void ocultarBotones(){
        for(int i=0; i<botones.size(); i++){
            botones.get(i).setOpaque(false);
            botones.get(i).setContentAreaFilled(false);
            botones.get(i).setBorderPainted(false);
            botones.get(i).setFocusPainted(false);   
        }
    }
    
    public void crearPartida(int numJugadores) {
        if (numJugadores == 1) {
            juego = inicializador.nuevaPartida(
                    List.of("Jugador 1"));
        } else if (numJugadores == 2) {
            juego = inicializador.nuevaPartida(
                    List.of("Jugador 1", "Jugador 2"));
        }
    }
    
    public void moverPersonaje(int fila, int columna, JPanel tablero) {
        Personaje personaje = juego.getPersonaje();
        if (personaje == null)
            return;

        Casilla destino = juego.getCasillas()[fila][columna];
        if (personaje.mover(destino)) {
            gestionarFinAccion(tablero);
        }
    }
    
    public void gestionarFinAccion(JPanel tablero) {
        juego.comprobarEstadoPartida();

        Personaje personaje = juego.getPersonaje();
        if (personaje != null &&
                personaje.getAccionesRestantes() == 0) {

            juego.siguienteTurno();
        }
        tablero.repaint();
    }
        
    public void configurarMovimiento(JPanel tablero) {

        for (int i = 0; i < botones.size(); i++) {
            int fila = i / 8;
            int columna = i % 8;

            botones.get(i).addActionListener(e -> {
            moverPersonaje(fila, columna, tablero);
            });
        }
    }

       
}

