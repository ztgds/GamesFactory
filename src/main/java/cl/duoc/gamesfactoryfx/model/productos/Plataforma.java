package cl.duoc.gamesfactoryfx.model.productos;

import java.util.ArrayList;

/**
 * Plataforma (Como PlayStation 5, o Xbox Series)
 * Por ID, o por Nombre
 */
public class Plataforma {
    /**
     * Identificador de la plataforma
     */
    private Integer ID;
    public Integer getId() {
        return ID;
    }

    /**
     * Nombre de la plataforma (Unico)
     */
    private String nombre;

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        // No puede ser vacio ni mas largo de 30 letras
        if (nombre == null || nombre.isBlank() || nombre.length() > 30) {
            throw new IllegalArgumentException("El limite de caracteres para la plataforma es de 30.");
        }

        this.nombre = nombre;
    }

    public Plataforma(Integer id, String nombre) {
        this.ID = id;
        this.setNombre(nombre);
    }

    /**
     * Buscar una plataforma por su id dentro de una lista de plataformas
     */
    public static Plataforma get(Integer id, ArrayList<Plataforma> plataformas) {
        for (Plataforma plataforma : plataformas) {
            if (plataforma.getId().equals(id)) {
                return plataforma;
            }
        }

        return null;
    }

    /**
     * Buscar una plataforma por su nombre dentro de una lista de plataformas
     */
    public static Plataforma get(String nombre, ArrayList<Plataforma> plataformas) {
        for (Plataforma plataforma : plataformas) {
            if (plataforma.getNombre().equals(nombre)) {
                return plataforma;
            }
        }

        return null;
    }

    @Override
    public String toString() {
        return this.getNombre() + " (ID " + ID + ")";
    }
}
