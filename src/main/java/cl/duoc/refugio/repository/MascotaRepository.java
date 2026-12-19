package cl.duoc.refugio.dao;

import cl.duoc.refugio.model.Mascota;

import java.sql.SQLException;
import java.util.List;

// Clase puente entre la interfaz gráfica (MascotaController) y la base de datos (DAO)
public class MascotaRepository {

    // Referencia al DAO que sabe cómo hablar con la base de datos
    private final MascotaDao mascotaDAO;

    // Constructor: conecta el repositorio con la implementación real en Oracle
    public MascotaRepository(MascotaDao mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    // Guarda una mascota nueva en la base de datos
    public boolean guardar(Mascota mascota) throws SQLException {
        return mascotaDAO.insertar(mascota);
    }

    // Trae la lista completa de mascotas guardadas en la base de datos
    public List<Mascota> obtenerTodas() throws SQLException {
        return mascotaDAO.listarTodas();
    }

    // Busca una mascota específica usando su código
    public Mascota buscarPorCodigo(String codigo) throws SQLException {
        return mascotaDAO.buscarPorCodigo(codigo);
    }

    // Actualiza los datos de una mascota que ya existe
    public boolean modificar(Mascota mascota) throws SQLException {
        return mascotaDAO.actualizar(mascota);
    }

    // Elimina una mascota de la base de datos usando su ID
    public boolean borrar(long id) throws SQLException {
        return mascotaDAO.eliminar(id);
    }
}
