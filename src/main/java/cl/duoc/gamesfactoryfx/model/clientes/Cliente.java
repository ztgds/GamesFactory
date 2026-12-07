package cl.duoc.gamesfactoryfx.model.clientes;

public class Cliente
{
    /**
     * Identificador unico y primario del cliente.
     */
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

    /**
     * Rol unico nacional o Rol unico tributario del cliente.
     * Identificador unico
     */
    private String rut;
    public String getRut() {
        return rut;
    }
    public void setRut(String rut) {
        if (rut == null || rut.isBlank())
        {
            throw new IllegalArgumentException("El rut no puede estar vacio");
        }

        String error = "";

        if (!rut.contains("-"))
        {
            error += "El rut debe tener su numero verificador";
        }
        if (rut.length() < 8 || rut.length() > 10)
        {
            error += "\nEl rut debe tener su numero verificador";
        }
        if (error != "")
        {
            throw new IllegalArgumentException(error);
        }

        this.rut = rut;
    }
    public String getDvRut()
    {
        Integer pos = getRut().indexOf("-");
        String dv = (pos != -1 ? getRut().substring(pos + 1) : null);
        if (dv == null)
        {
            throw new IllegalArgumentException("El digito verificador se encuentra vacio.");
        }

        return dv;
    }

    public Integer getNumRut()
    {
        Integer pos = getRut().indexOf("-");
        Integer r = Integer.parseInt((pos != -1 ? getRut().substring(0, pos) : null));
        if (r == null)
        {
            throw new IllegalArgumentException("El rut es nulo.");
        }

        return r;
    }

    /**
     * Nombre completo del cliente.
     */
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

    /**
     * Direccion del correo electronico del cliente.
     */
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

    /**
     * Direccion del cliente.
     */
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

    public Cliente(Integer id, String rut, String nombre, String correo, String direccion)
    {
        this.setId(id);
        this.setRut(rut);
        this.setNombre(nombre);
        this.setCorreo(correo);
        this.setDireccion(direccion);
    }
}
