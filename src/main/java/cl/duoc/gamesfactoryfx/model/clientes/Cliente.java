package cl.duoc.gamesfactoryfx.model.clientes;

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

    private String direccion;
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion)
    {
        if (direccion == null || direccion.isBlank() || direccion.length() > 80)
        {
            throw new IllegalArgumentException("La direccion esta vacia\no se supero el limite de caracteres para la direccion de 80");
        }

        this.direccion = direccion;
    }

    public Cliente(Integer id, String nombre, String correo, String direccion)
    {
        if (id != null)
        {
            this.setId(id);
        }

        this.setNombre(nombre);
        this.setCorreo(correo);
        this.setDireccion(direccion);
    }
}
