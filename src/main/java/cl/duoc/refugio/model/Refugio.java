package cl.duoc.refugio.model;

import java.util.ArrayList;
import java.util.List;

public class Refugio {

    private String nombre;
    private List<Mascota> mascotas;

    public Refugio(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre del refugio es obligatorio.");
        }
        this.nombre = nombre.trim();
        this.mascotas = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public List<Mascota> getMascotas() {
        return mascotas;
    }

    public void agregarMascota(Mascota mascota) {
        if (mascota == null) {
            throw new ValidacionException("La mascota no puede ser nula.");
        }
        this.mascotas.add(mascota);
    }

    public Mascota buscarPorCodigo(String codigo) {
        for (Mascota m : mascotas) {
            if (m.getCodigo().equalsIgnoreCase(codigo)) {
                return m;
            }
        }
        return null;
    }

    public boolean eliminarPorCodigo(String codigo) {
        return mascotas.removeIf(m -> m.getCodigo().equalsIgnoreCase(codigo));
    }
}