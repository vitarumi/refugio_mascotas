package cl.duoc.refugio.model;

public class ValidacionException extends IllegalArgumentException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}