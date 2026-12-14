package Juego;

public class FormatoPartidaException extends Exception {

    public FormatoPartidaException(String mensaje) {
        super(mensaje);
    }

    public FormatoPartidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
