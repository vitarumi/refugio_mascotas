package cl.duoc.refugio.dao;

import cl.duoc.refugio.model.Mascota;
import java.sql.SQLException;
import java.util.List;

public interface MascotaDao {
    List<Mascota> listarTodas() throws SQLException;
    boolean insertar(Mascota mascota) throws SQLException;
    boolean actualizar(Mascota mascota) throws SQLException;
    boolean eliminar(long id) throws SQLException;

    Mascota buscarPorCodigo(String codigo) throws SQLException;
}