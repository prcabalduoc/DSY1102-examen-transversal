package bicicletas.model;

import java.time.LocalDate;

public class Convencional extends Bicicleta {

    public static final int TARIFA_HORA = 2000;
    private int marchas;

    public Convencional() {
        super();
    }

    public Convencional(long id, String codigo, String modelo, LocalDate fechaRegistro, int marchas) {
        super(id, codigo, modelo, fechaRegistro);
        setMarchas(marchas);
    }

    public Convencional(String codigo, String modelo, LocalDate fechaRegistro, int marchas) {
        super(codigo, modelo, fechaRegistro);
        setMarchas(marchas);
    }

    public int getMarchas() {
        return marchas;
    }

    public void setMarchas(int marchas) {
        if (marchas <= 0) {
            throw new DatoBicicletaInvalidoException("La cantidad de marchas debe ser mayor que 0.");
        }
        this.marchas = marchas;
    }

    @Override
    public String getTipo() {
        return "Convencional";
    }

    @Override
    public int getTarifaHora() {
        return TARIFA_HORA;
    }

    @Override
    public String getResultadoVisible() {
        return "$2.000/h";
    }
}
