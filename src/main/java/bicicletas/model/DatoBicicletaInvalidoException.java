package bicicletas.model;

public class DatoBicicletaInvalidoException extends RuntimeException {

    public DatoBicicletaInvalidoException(String mensaje) {
        super(mensaje);
    }
}
