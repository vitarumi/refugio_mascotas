package cl.duoc.refugio.app;

import cl.duoc.refugio.model.Gato;
import cl.duoc.refugio.model.Mascota;
import cl.duoc.refugio.model.Perro;
import cl.duoc.refugio.model.Refugio;
import cl.duoc.refugio.model.ValidacionException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Lista de prueba para guardar mascotas al inicio
        List<Mascota> mascotas = new ArrayList<>();

        // Agrego un perro y un gato a la lista
        mascotas.add(new Perro(1L, "A-01", "Firulais", new BigDecimal("12.5")));
        mascotas.add(new Gato(2L, "B-02", "Mimi", new BigDecimal("4.2")));

        // Recorro la lista para mostrar los datos de cada mascota en consola
        for (Mascota m : mascotas) {
            System.out.println(
                    m.getCodigo() + " | " +
                            m.getNombre() + " | " +
                            m.getTipo_Mascota() + " | " +
                            m.obtenerPlazoSeguimiento()
            );
        }

        // Intento crear un perro con peso negativo para probar que el programa atrapa el error
        try {
            Perro perroInvalido = new Perro(3L, "C-03", "Rex", new BigDecimal("-5"));
            mascotas.add(perroInvalido);
        } catch (ValidacionException e) {
            // Si el dato es inválido, muestro el mensaje de error sin que el programa se caiga
            System.out.println("Error capturado: " + e.getMessage());
        }

        // Pruebo los dos métodos de búsqueda (uno solo por código y otro por código y tipo)
        Mascota encontrada1 = buscar(mascotas, "A-01");
        Mascota encontrada2 = buscar(mascotas, "B-02", "Gato");

        // Muestro el nombre si la encontró, o "No encontrada" si no existe
        System.out.println("Búsqueda 1: " + (encontrada1 != null ? encontrada1.getNombre() : "No encontrada"));
        System.out.println("Búsqueda 2: " + (encontrada2 != null ? encontrada2.getNombre() : "No encontrada"));

        // Creo un refugio y paso las mascotas de prueba adentro
        Refugio refugio = new Refugio("Refugio Patitas");
        for (Mascota m : mascotas) {
            refugio.agregarMascota(m);
        }

        // Pruebo eliminar una mascota del refugio por su código y muestro cuántas quedan
        boolean eliminada = refugio.eliminarPorCodigo("A-01");
        System.out.println("¿Se eliminó A-01 del refugio?: " + eliminada);
        System.out.println("Mascotas restantes en " + refugio.getNombre() + ": " + refugio.getMascotas().size());
    }

    // Busca una mascota recorriendo la lista solo por su código
    public static Mascota buscar(List<Mascota> mascotas, String codigo) {
        for (Mascota m : mascotas) {
            if (m.getCodigo().equalsIgnoreCase(codigo)) {
                return m;
            }
        }
        return null;
    }

    // Busca una mascota por código y también revisa que coincida el tipo (Perro o Gato)
    public static Mascota buscar(List<Mascota> mascotas, String codigo, String tipo) {
        for (Mascota m : mascotas) {
            if (m.getCodigo().equalsIgnoreCase(codigo) && m.getTipo_Mascota().equalsIgnoreCase(tipo)) {
                return m;
            }
        }
        return null;
    }
}