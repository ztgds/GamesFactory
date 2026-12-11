package cl.duoc.gamesfactoryfx.model.productos;

import java.lang.reflect.Array;
import java.util.ArrayList;

// Plataforma (Playstation o Xbox)
public class Plataforma {
    /**
     * Identificador de la plataforma
     */
    private Integer id;
    public Integer getId() {
        return id;
    }

    /**
     * Nombre de la plataforma (Unico)
     */
    private String nombre;

    public String getNombre() {
        return nombre;
    }
    // No puede ser vacio ni mas largo de 30 letras
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.length() > 30) {
            throw new IllegalArgumentException("El limite de caracteres para la plataforma es de 30.");
        }

        this.nombre = nombre;
    }

    // Constructor
    public Plataforma(Integer id, String nombre) {
        this.id = id;
        this.setNombre(nombre);
    }

    // Buscar una plataforma por su id dentro de una lista
    public static Plataforma getById(Integer id, ArrayList<Plataforma> plataformas) {
        for (Plataforma plataforma : plataformas) {
            if (plataforma.getId().equals(id)) {
                return plataforma;
            }
        }

        return null;
    }

    // Buscar una plataforma por su nombre dentro de una lista
    public static Plataforma getByNombre(String nombre, ArrayList<Plataforma> plataformas) {
        for (Plataforma plataforma : plataformas) {
            if (plataforma.getNombre().equals(nombre)) {
                return plataforma;
            }
        }

        return null;
    }
}
