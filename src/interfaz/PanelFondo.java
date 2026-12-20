/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaz;

import Juego.Casilla;
import java.awt.Graphics;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import objetos.Contenedor;
import personajes.Hellfonts;
import personajes.Myrias;
import personajes.Personaje;
import personajes.Revenants;
import personajes.Trolls;

/**
 *
 * @author gelen
 */
public class PanelFondo extends JPanel{
    private Image imagen;
    private Image imagenPersonaje;
    private Image imagenContenedor;
    private Image imagenObstaculo;
    private Image imagenRevenant;
    private Image imagenTroll;
    private Image imagenHellfont;
    private Image imagenMyrias;
    private Image imagenSalida;
    private Casilla salida;
    private List<Personaje> personajes = new ArrayList<>();
    private List<Contenedor> contenedores = new ArrayList<>();
    private List<Casilla> obstaculos = new ArrayList<>();
    private List<Revenants> revenants = new ArrayList<>();
    private List<Trolls> trolls = new ArrayList<>();
    private List<Hellfonts> hellfont = new ArrayList<>();
    private List<Myrias> myrias = new ArrayList<>();
     
     public PanelFondo(String rutaTablero) {
        imagen = new ImageIcon(getClass().getResource(rutaTablero)).getImage();
        imagenPersonaje = new ImageIcon(getClass().getResource("/imagenes/personaje.png")).getImage();
        imagenContenedor = new ImageIcon(getClass().getResource("/imagenes/contenedor.png")).getImage();
        imagenObstaculo = new ImageIcon(getClass().getResource("/imagenes/obstaculo.png")).getImage();
        imagenRevenant = new ImageIcon(getClass().getResource("/imagenes/revenant.png")).getImage();
        imagenTroll = new ImageIcon(getClass().getResource("/imagenes/troll.png")).getImage();
        imagenHellfont = new ImageIcon(getClass().getResource("/imagenes/hellfont.png")).getImage();
        imagenMyrias = new ImageIcon(getClass().getResource("/imagenes/Myrias.png")).getImage();
        imagenSalida = new ImageIcon(getClass().getResource("/imagenes/salida.png")).getImage();
    }
     
    public void setImagenes(List<Personaje> personajes, List<Contenedor> contenedores, List<Casilla> obstaculos, List<Revenants> revenants, List<Trolls> trolls, List<Hellfonts> hellfont, List<Myrias> myrias, Casilla salida) {
        this.personajes = personajes;
        this.contenedores = contenedores;
        this.obstaculos = obstaculos;
        this.revenants = revenants;
        this.trolls = trolls;
        this.hellfont = hellfont;
        this.myrias = myrias;
        this.salida = salida;
        repaint();
    }

     @Override
    protected void paintComponent(Graphics g) {
    //DIBUJAR FONDO    
        super.paintComponent(g);
        g.drawImage(imagen, 0, 0,getWidth(), getHeight(), this);
     
    int anchoCasilla = getWidth() / 8;
    int altoCasilla = getHeight() / 8;  
    
    // DIBUJAR PORTAL DE SALIDA

    if (salida != null) {

    int fila = salida.getPosicion().getFila();
    int columna = salida.getPosicion().getColumna();

    int x = columna * anchoCasilla;
    int y = fila * altoCasilla;

    // Proporciones de la imagen
    double escala = Math.min(
            (double) anchoCasilla / imagenSalida.getWidth(this),
            (double) altoCasilla / imagenSalida.getHeight(this));

    int ancho = (int) (imagenSalida.getWidth(this) * escala);
    int alto = (int) (imagenSalida.getHeight(this) * escala);

    // Centrar en la casilla
    x += (anchoCasilla - ancho) / 2;
    y += (altoCasilla - alto) / 2;

    g.drawImage(imagenSalida, x, y, ancho, alto, this);
}
        
    // DIBUJAR PERSONAJES
        
        for (Personaje p : personajes) {

            if (p.getCasilla() == null)
                continue;

            int fila = p.getPosicion().getFila();
            int columna = p.getPosicion().getColumna();

            int x = columna * anchoCasilla;
            int y = fila * altoCasilla;

            // proporciones de la imagen
            double escala = Math.min(
                    (double) anchoCasilla / imagenPersonaje.getWidth(this),
                    (double) altoCasilla / imagenPersonaje.getHeight(this));

            int ancho = (int) (imagenPersonaje.getWidth(this) * escala);
            int alto = (int) (imagenPersonaje.getHeight(this) * escala);

            // Centrar en la casilla
            x += (anchoCasilla - ancho) / 2;
            y += (altoCasilla - alto) / 2;

            g.drawImage(imagenPersonaje, x, y, ancho, alto, this);
        }
        
   // DIBUJAR CONTENEDORES
        for (Contenedor c : contenedores) {
            int fila = c.getPosicion().getFila();
            int columna = c.getPosicion().getColumna();

            int x = columna * anchoCasilla;
            int y = fila * altoCasilla;

            // proporciones de la imagen
            double escala = Math.min(
                    (double) anchoCasilla / imagenContenedor.getWidth(this),
                    (double) altoCasilla / imagenContenedor.getHeight(this));

            int ancho = (int) (imagenContenedor.getWidth(this) * escala);
            int alto = (int) (imagenContenedor.getHeight(this) * escala);

            // Centrar en la casilla
            x += (anchoCasilla - ancho) / 2;
            y += (altoCasilla - alto) / 2;

            g.drawImage(imagenContenedor,x, y, ancho, alto, this);
        }
        
        // DIBUJAR OBSTACULOS
        for (Casilla b : obstaculos) {
            int fila = b.getPosicion().getFila();
            int columna = b.getPosicion().getColumna();

            int x = columna * anchoCasilla;
            int y = fila * altoCasilla;

            // proporciones de la imagen
            double escala = Math.min(
                    (double) anchoCasilla / imagenObstaculo.getWidth(this),
                    (double) altoCasilla / imagenObstaculo.getHeight(this));

            int ancho = (int) (imagenObstaculo.getWidth(this) * escala);
            int alto = (int) (imagenObstaculo.getHeight(this) * escala);

            // Centrar en la casilla
            x += (anchoCasilla - ancho) / 2;
            y += (altoCasilla - alto) / 2;

            g.drawImage(imagenObstaculo,x, y, ancho, alto, this);
        }
        
        // DIBUJAR Revenants
        for (Revenants r : revenants) {
            if (r.getCasilla() == null)
                continue;

            int fila = r.getPosicion().getFila();
            int columna = r.getPosicion().getColumna();
            int x = columna * anchoCasilla;
            int y = fila * altoCasilla;

            // proporciones de la imagen
            double escala = Math.min(
                    (double) anchoCasilla / imagenRevenant.getWidth(this),
                    (double) altoCasilla / imagenRevenant.getHeight(this));

            int ancho = (int) (imagenRevenant.getWidth(this) * escala);
            int alto = (int) (imagenRevenant.getHeight(this) * escala);

            // Centrar en la casilla
            x += (anchoCasilla - ancho) / 2;
            y += (altoCasilla - alto) / 2;

            g.drawImage(imagenRevenant, x, y, ancho, alto, this);
        }
        
        // DIBUJAR Trolls
        for (Trolls t : trolls) {
            if (t.getCasilla() == null)
                continue;

            int fila = t.getPosicion().getFila();
            int columna = t.getPosicion().getColumna();
            int x = columna * anchoCasilla;
            int y = fila * altoCasilla;

            // proporciones de la imagen
            double escala = Math.min(
                    (double) anchoCasilla / imagenTroll.getWidth(this),
                    (double) altoCasilla / imagenTroll.getHeight(this));

            int ancho = (int) (imagenTroll.getWidth(this) * escala);
            int alto = (int) (imagenTroll.getHeight(this) * escala);

            // Centrar en la casilla
            x += (anchoCasilla - ancho) / 2;
            y += (altoCasilla - alto) / 2;

            g.drawImage(imagenTroll, x, y, ancho, alto, this);
        }
     // DIBUJAR Hellfonts
        for (Hellfonts h : hellfont) {
            if (h.getCasilla() == null)
                continue;

            int fila = h.getPosicion().getFila();
            int columna = h.getPosicion().getColumna();
            int x = columna * anchoCasilla;
            int y = fila * altoCasilla;

            // proporciones de la imagen
            double escala = Math.min(
                    (double) anchoCasilla / imagenHellfont.getWidth(this),
                    (double) altoCasilla / imagenHellfont.getHeight(this));

            int ancho = (int) (imagenHellfont.getWidth(this) * escala);
            int alto = (int) (imagenHellfont.getHeight(this) * escala);

            // Centrar en la casilla
            x += (anchoCasilla - ancho) / 2;
            y += (altoCasilla - alto) / 2;

            g.drawImage(imagenHellfont, x, y, ancho, alto, this);
        }
        
    // DIBUJAR Myrias
        for (Myrias m : myrias) {
            if (m.getCasilla() == null)
                continue;

            int fila = m.getPosicion().getFila();
            int columna = m.getPosicion().getColumna();
            int x = columna * anchoCasilla;
            int y = fila * altoCasilla;

            // proporciones de la imagen
            double escala = Math.min(
                    (double) anchoCasilla / imagenMyrias.getWidth(this),
                    (double) altoCasilla / imagenMyrias.getHeight(this));

            int ancho = (int) (imagenMyrias.getWidth(this) * escala);
            int alto = (int) (imagenMyrias.getHeight(this) * escala);

            // Centrar en la casilla
            x += (anchoCasilla - ancho) / 2;
            y += (altoCasilla - alto) / 2;

            g.drawImage(imagenMyrias, x, y, ancho, alto, this);
        }
    }
}
