package cl.duoc.refugio.dao;

import cl.duoc.refugio.model.Mascota;

import java.sql.SQLException;
import java.util.List;

public class MascotaRepository {

    private final MascotaDao mascotaDAO;

    public MascotaRepository() {
        this.mascotaDAO = new MascotaDaoImpl();
    }

    public boolean guardar(Mascota mascota) throws SQLException {
        return mascotaDAO.insertar(mascota);
    }

    public List<Mascota> obtenerTodas() throws SQLException {
        return mascotaDAO.listarTodas();
    }

    public Mascota buscarPorCodigo(String codigo) throws SQLException {
        return mascotaDAO.buscarPorCodigo(codigo);
    }

    public boolean modificar(Mascota mascota) throws SQLException {
        return mascotaDAO.actualizar(mascota);
    }

    public boolean borrar(long id) throws SQLException {
        return mascotaDAO.eliminar(id);
    }
}
