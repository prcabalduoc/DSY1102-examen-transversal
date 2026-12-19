package bicicletas.model;

import java.time.LocalDate;
import java.util.Objects;

public abstract class Bicicleta implements TarifaArriendo {

    private long id;
    private String codigo;
    private String modelo;
    private LocalDate fechaRegistro;

    protected Bicicleta() {
    }

    protected Bicicleta(long id, String codigo, String modelo, LocalDate fechaRegistro) {
        this.id = id;
        setCodigo(codigo);
        setModelo(modelo);
        setFechaRegistro(fechaRegistro);
    }

    protected Bicicleta(String codigo, String modelo, LocalDate fechaRegistro) {
        this(0L, codigo, modelo, fechaRegistro);
    }

    public abstract String getTipo();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new DatoBicicletaInvalidoException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new DatoBicicletaInvalidoException("El código es obligatorio.");
        }
        this.codigo = codigo.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new DatoBicicletaInvalidoException("El modelo/descripción es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        if (fechaRegistro == null) {
            throw new DatoBicicletaInvalidoException("La fecha de registro es obligatoria.");
        }
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return getTipo() + " [" + codigo + " - " + modelo + "] -> " + getResultadoVisible();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Bicicleta other)) return false;
        return id == other.id && Objects.equals(codigo, other.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, codigo);
    }
}
