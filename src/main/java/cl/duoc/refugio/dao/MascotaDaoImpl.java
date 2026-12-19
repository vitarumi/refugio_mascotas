package cl.duoc.refugio.dao;

import cl.duoc.refugio.model.Gato;
import cl.duoc.refugio.model.Mascota;
import cl.duoc.refugio.model.Perro;
import cl.duoc.refugio.util.ConexionBD;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Clase encargada de ejecutar las consultas SQL en la base de datos Oracle
public class MascotaDaoImpl implements MascotaDao {

    // Trae todas las mascotas de la tabla y las convierte en objetos Perro o Gato
    @Override
    public List<Mascota> listarTodas() throws SQLException {
        List<Mascota> lista = new ArrayList<>();
        String sql = "SELECT id_mascota, codigo, nombre, tipo, peso_kl FROM mascota ORDER BY id_mascota";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long id = rs.getLong("id_mascota");
                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre");
                String tipo = rs.getString("tipo");
                BigDecimal peso = rs.getBigDecimal("peso_kl");

                if ("PERRO".equalsIgnoreCase(tipo)) {
                    lista.add(new Perro(id, codigo, nombre, peso));
                } else if ("GATO".equalsIgnoreCase(tipo)) {
                    lista.add(new Gato(id, codigo, nombre, peso));
                }
            }
        }
        return lista;
    }

    // Inserta una mascota nueva en la base de datos
    @Override
    public boolean insertar(Mascota mascota) throws SQLException {
        String sql = "INSERT INTO mascota (codigo, nombre, tipo, peso_kl) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mascota.getCodigo());
            ps.setString(2, mascota.getNombre());
            ps.setString(3, mascota.getTipo_Mascota().toUpperCase());

            if (mascota instanceof Perro perro) {
                ps.setBigDecimal(4, perro.getPesoKg());
            } else if (mascota instanceof Gato gato) {
                ps.setBigDecimal(4, gato.getPesoKg());
            }

            return ps.executeUpdate() > 0;
        }
    }

    // Modifica los datos de una mascota existente buscando por su ID
    @Override
    public boolean actualizar(Mascota mascota) throws SQLException {
        String sql = "UPDATE mascota SET codigo = ?, nombre = ?, tipo = ?, peso_kl = ? WHERE id_mascota = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mascota.getCodigo());
            ps.setString(2, mascota.getNombre());
            ps.setString(3, mascota.getTipo_Mascota().toUpperCase());

            if (mascota instanceof Perro perro) {
                ps.setBigDecimal(4, perro.getPesoKg());
            } else if (mascota instanceof Gato gato) {
                ps.setBigDecimal(4, gato.getPesoKg());
            }

            ps.setLong(5, mascota.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // Elimina una mascota de la base de datos usando su ID
    @Override
    public boolean eliminar(long id) throws SQLException {
        String sql = "DELETE FROM mascota WHERE id_mascota = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Busca una sola mascota por su código (sin importar mayúsculas o minúsculas)
    @Override
    public Mascota buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id_mascota, codigo, nombre, tipo, peso_kl FROM mascota WHERE UPPER(codigo) = UPPER(?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long id = rs.getLong("id_mascota");
                    String cod = rs.getString("codigo");
                    String nombre = rs.getString("nombre");
                    String tipo = rs.getString("tipo");
                    BigDecimal peso = rs.getBigDecimal("peso_kl");

                    if ("PERRO".equalsIgnoreCase(tipo)) {
                        return new Perro(id, cod, nombre, peso);
                    } else if ("GATO".equalsIgnoreCase(tipo)) {
                        return new Gato(id, cod, nombre, peso);
                    }
                }
            }
        }
        return null;
    }
}
