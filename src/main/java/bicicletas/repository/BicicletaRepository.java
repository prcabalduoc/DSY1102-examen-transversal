package bicicletas.repository;

import bicicletas.dao.BicicletaDAO;
import bicicletas.model.Bicicleta;
import bicicletas.model.DatoBicicletaInvalidoException;
import java.util.ArrayList;
import java.util.List;

public class BicicletaRepository {

    private final BicicletaDAO dao;

    public BicicletaRepository(BicicletaDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo.");
        }
        this.dao = dao;
    }

    public long guardar(Bicicleta bicicleta) {
        if (bicicleta == null) {
            throw new DatoBicicletaInvalidoException("Debe ingresar una bicicleta válida.");
        }
        return dao.insertar(bicicleta);
    }

    public List<Bicicleta> listar() {
        return dao.listarTodas();
    }

    public boolean actualizar(Bicicleta bicicleta) {
        if (bicicleta == null || bicicleta.getId() <= 0) {
            throw new DatoBicicletaInvalidoException("Seleccione una bicicleta válida para editar.");
        }
        return dao.actualizar(bicicleta);
    }

    public boolean eliminar(long id) {
        if (id <= 0) {
            throw new DatoBicicletaInvalidoException("Seleccione un registro válido para eliminar.");
        }
        return dao.eliminar(id);
    }

    // Sobrecarga 1: busca por código o modelo recorriendo polimórficamente
    public List<Bicicleta> buscar(String texto) {
        List<Bicicleta> todas = dao.listarTodas();
        String filtro = texto == null ? "" : texto.trim().toLowerCase();

        if (filtro.isEmpty()) {
            return todas;
        }

        List<Bicicleta> resultado = new ArrayList<>();
        for (Bicicleta b : todas) {
            boolean coincideCodigo = b.getCodigo().toLowerCase().contains(filtro);
            boolean coincideModelo = b.getModelo().toLowerCase().contains(filtro);
            if (coincideCodigo || coincideModelo) {
                resultado.add(b);
            }
        }
        return resultado;
    }

    // Sobrecarga 2: incorpora el filtro por tipo ("Todos", "Convencional", "Electrica")
    public List<Bicicleta> buscar(String texto, String tipo) {
        List<Bicicleta> base = buscar(texto);
        if (tipo == null || tipo.isBlank() || "Todos".equalsIgnoreCase(tipo)) {
            return base;
        }

        List<Bicicleta> filtradas = new ArrayList<>();
        for (Bicicleta b : base) {
            if (b.getTipo().equalsIgnoreCase(tipo.trim())) {
                filtradas.add(b);
            }
        }
        return filtradas;
    }
}
