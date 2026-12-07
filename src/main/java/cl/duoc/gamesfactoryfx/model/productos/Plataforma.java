package cl.duoc.gamesfactoryfx.model.productos;

import java.lang.reflect.Array;
import java.util.ArrayList;

public class Plataforma
{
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
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.length() > 30)
        {
            throw new IllegalArgumentException("El limite de caracteres para la plataforma es de 30.");
        }

        this.nombre = nombre;
    }

    public Plataforma(Integer id, String nombre) {
        this.id = id;
        this.setNombre(nombre);
    }

    public static Plataforma getById(Integer id, ArrayList<Plataforma> plataformas)
    {
        for (Plataforma plataforma : plataformas)
        {
            if (plataforma.getId().equals(id))
            {
                return plataforma;
            }
        }

        return null;
    }

    public static Plataforma getByNombre(String nombre, ArrayList<Plataforma> plataformas)
    {
        for (Plataforma plataforma : plataformas)
        {
            if (plataforma.getNombre().equals(nombre))
            {
                return plataforma;
            }
        }

        return null;
    }
}