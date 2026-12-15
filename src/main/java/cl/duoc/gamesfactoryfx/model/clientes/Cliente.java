package cl.duoc.gamesfactoryfx.model.clientes;

// Un cliente: los datos compra en la tienda
public class Cliente {
    /**
     * Identificador unico y primario del cliente.
     */
    private Integer id;
    public Integer getId() {
        return id;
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
        // Revisa que el RUT no sea nulo o que este vacio
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El rut no puede estar vacio");
        }

        String error = "";

        // Revisa que el rut tenga su guion
        if (!rut.contains("-")) {
            error += "El rut debe tener su numero verificador";
        }

        if (rut.length() < 8 || rut.length() > 10) {
            error += "\nLa longitud del rut no es valida.";
        }

        if (error != "") {
            throw new IllegalArgumentException(error);
        }

        this.rut = rut;
    }


    /**
     * Obtiene solo la parte numerica del RUT (Aquellos caracteres antes del guion)
      */
    public Integer getNumRut() {

        Integer pos = getRut().indexOf("-");
        Integer r = Integer.parseInt((pos != -1 ? getRut().substring(0, pos) : null));

        if (r == null) {
            throw new IllegalArgumentException("El rut es nulo.");
        }

        return r;
    }

    /**
     * Retorna solo el digito verificador del RUT (lo que va despues del guion)
     */
    public String getDvRut() {

        Integer pos = getRut().indexOf("-");
        String dv = (pos != -1 ? getRut().substring(pos + 1) : null);

        if (dv == null) {
            throw new IllegalArgumentException("El digito verificador se encuentra vacio.");
        }

        return dv;
    }

    /**
     * Nombre completo del cliente.
     */
    private String nombre;
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {

        // Revisa que el nombre no este vacio y que supere las 100 letras
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre esta vacio");
        }

        if (nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre solo puede contener\n100 caracteres.");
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
    public void setCorreo(String correo) {

        // Revisa que el correo sea valido y no supere la longitud de la base de datos.
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo esta vacio");
        }

        // Si no contiene @ o el punto tira un mensaje de error
        if (!correo.contains("@") || !correo.contains(".")) {
            throw new IllegalArgumentException("El correo es invalido.");
        }

        if (correo.length() > 120) {
            throw new IllegalArgumentException("El correo solo puede contener\n120 caracteres.");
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
        // Revisa que la direccion no este vacia y que supere el limite de la base de datos
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La direccion esta vacia");
        }

        if (direccion.length() > 80) {
            throw new IllegalArgumentException("La direccion solo puede\ncontener 80 caracteres.");
        }

        this.direccion = direccion;
    }

    /**
     * Numero telefonico del cliente como Inter
     */
    private Integer telefono;
    public Integer getTelefono() {
        return telefono;
    }
    public void setTelefono(Integer telefono) {
        if (telefono == null) {
            throw new IllegalArgumentException("El telefono no puede estar vacio");
        }

        this.telefono = telefono;
    }

    public Cliente(Integer id, String rut, String nombre, String correo, Integer telefono, String direccion) {
        this.id = id;
        this.setRut(rut);
        this.setNombre(nombre);
        this.setCorreo(correo);
        this.setTelefono(telefono);
        this.setDireccion(direccion);
    }

    // Constructor vacio, usado unicamente para crear instancias vacias con fines de validar valores.
    public Cliente() { }
}
