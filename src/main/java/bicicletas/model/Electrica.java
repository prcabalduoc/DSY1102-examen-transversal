package bicicletas.model;

import java.time.LocalDate;

public class Electrica extends Bicicleta {

    public static final int TARIFA_HORA = 3000;
    private int autonomiaKm;

    public Electrica() {
        super();
    }

    public Electrica(long id, String codigo, String modelo, LocalDate fechaRegistro, int autonomiaKm) {
        super(id, codigo, modelo, fechaRegistro);
        setAutonomiaKm(autonomiaKm);
    }

    public Electrica(String codigo, String modelo, LocalDate fechaRegistro, int autonomiaKm) {
        super(codigo, modelo, fechaRegistro);
        setAutonomiaKm(autonomiaKm);
    }

    public int getAutonomiaKm() {
        return autonomiaKm;
    }

    public void setAutonomiaKm(int autonomiaKm) {
        if (autonomiaKm <= 0) {
            throw new DatoBicicletaInvalidoException("La autonomía en km debe ser mayor que 0.");
        }
        this.autonomiaKm = autonomiaKm;
    }

    @Override
    public String getTipo() {
        return "Electrica";
    }

    @Override
    public int getTarifaHora() {
        return TARIFA_HORA;
    }

    @Override
    public String getResultadoVisible() {
        return "$3.000/h";
    }
}
