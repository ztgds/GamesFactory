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
    private Integer ID; // su numero unico
    public Integer getId() { // lo devuelve
        return ID;
    }

    /**
     * Nombre de la plataforma (Unico)
     */
    private String nombre; // su nombre

    public String getNombre() { // lo devuelve
        return nombre;
    }
    public void setNombre(String nombre) { // lo cambia
        // No puede ser vacio ni mas largo de 30 letras
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la plataforma no puede estar vacio.");
        }

        if (nombre.length() > 30) {
            throw new IllegalArgumentException("El limite de caracteres para la plataforma es de 30.");
        }

        this.nombre = nombre;
    }

    public Plataforma(Integer id, String nombre) {
        this.ID = id; // su id
        this.setNombre(nombre); // su nombre, validado
    }

    /**
     * Buscar una plataforma por su id dentro de una lista de plataformas
     */
    public static Plataforma get(Integer id, ArrayList<Plataforma> plataformas) {
        for (Plataforma plataforma : plataformas) { // recorre la lista
            if (plataforma.getId().equals(id)) { // si el id coincide
                return plataforma; // la devuelve
            }
        }

        return null; // si no la encontro
    }

    /**
     * Buscar una plataforma por su nombre dentro de una lista de plataformas
     */
    public static Plataforma get(String nombre, ArrayList<Plataforma> plataformas) {
        for (Plataforma plataforma : plataformas) { // recorre la lista
            if (plataforma.getNombre().equals(nombre)) { // si el nombre coincide
                return plataforma; // la devuelve
            }
        }

        return null; // si no la encontro
    }

    @Override
    public String toString() {
        return this.getNombre() + " (ID " + ID + ")"; // como se muestra en la pantalla
    }
}
