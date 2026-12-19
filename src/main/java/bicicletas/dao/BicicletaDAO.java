package bicicletas.dao;

import bicicletas.model.Bicicleta;
import java.util.List;
import java.util.Optional;

public interface BicicletaDAO {

    long insertar(Bicicleta bicicleta);

    List<Bicicleta> listarTodas();

    Optional<Bicicleta> buscarPorId(long id);

    boolean actualizar(Bicicleta bicicleta);

    boolean eliminar(long id);
}
