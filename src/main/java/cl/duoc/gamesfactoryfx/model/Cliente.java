package cl.duoc.gamesfactoryfx.model;

public class Cliente
{
    private Integer id;
    public Integer getId() {
        return id;
    }
    public void setId(Integer id)
    {
        if (id == null)
        {
            throw new IllegalArgumentException("El ID no puede estar vacio");
        }

        this.id = id;
    }

    private String nombre;
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre)
    {
        if (nombre == null || nombre.isBlank() || nombre.length() > 100)
        {
            throw new IllegalArgumentException("El nombre esta vacio\nO se supero limite de caracteres para el nombre es 100");
        }

        this.nombre = nombre;
    }

    private String correo;
    public String getCorreo() {
        return correo;
    }
    public void setCorreo(String correo)
    {
        if (correo == null || correo.isBlank() || correo.length() > 120)
        {
            throw new IllegalArgumentException("El correo esta vacio\nO se supero limite de caracteres para el correo es 120");
        }

        if (!correo.contains("@") || !correo.contains("."))
        {
            throw new IllegalArgumentException("El correo no es valido.");
        }

        this.correo = correo.trim();
    }

    private String ciudad;
    public String getCiudad() {
        return ciudad;
    }
    public void setCiudad(String ciudad)
    {
        if (ciudad == null || ciudad.isBlank() || ciudad.length() > 80)
        {
            throw new IllegalArgumentException("La ciudad esta vacia\no se supero el limite de caracteres para la ciudad de 80");
        }

        this.ciudad = ciudad;
    }


    public Cliente(Integer id, String nombre, String correo, String ciudad)
    {
        if (id != null)
        {
            this.setId(id);
        }

        this.setNombre(nombre);
        this.setCorreo(correo);
        this.setCiudad(ciudad);
    }
}
