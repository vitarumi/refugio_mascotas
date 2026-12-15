package cl.duoc.refugio.repository;

import cl.duoc.refugio.dao.MascotaDao;
import cl.duoc.refugio.dao.MascotaDaoImpl;
import cl.duoc.refugio.model.Mascota;

import java.sql.SQLException;
import java.util.List;

public class MascotaRepository {

    private final MascotaDao mascotaDAO;

    public MascotaRepository() {
        this.mascotaDAO = new MascotaDaoImpl();
    }

    public MascotaRepository(MascotaDao mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    public boolean guardar(Mascota mascota) throws SQLException {
        if (mascota.getId() == 0) {
            return mascotaDAO.insertar(mascota);
        } else {
            return mascotaDAO.actualizar(mascota);
        }
    }

    public List<Mascota> obtenerTodas() throws SQLException {
        return mascotaDAO.listarTodas();
    }

    public Mascota buscarPorCodigo(String codigo) throws SQLException {
        return mascotaDAO.buscarPorCodigo(codigo);
    }

    public boolean eliminar(long id) throws SQLException {
        return mascotaDAO.eliminar(id);
    }
}