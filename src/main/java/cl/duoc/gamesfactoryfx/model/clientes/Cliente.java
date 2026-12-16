package cl.duoc.gamesfactoryfx.model.clientes; // paquete de los modelos de cliente

public class Cliente {
    /**
     * Identificador unico y primario del cliente.
     */
    private Integer id; // su numero unico (id)
    public Integer getId() { // lo devuelve
        return id;
    }

    /**
     * Rol unico nacional o Rol unico tributario del cliente.
     * Identificador unico
     */
    private String rut; // rut
    public String getRut() { // lo devuelve
        return rut;
    }
    public void setRut(String rut) { // lo cambia
        // Revisa que el RUT no sea nulo o que este vacio
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El rut no puede estar vacio");
        }

        String error = ""; // acumulador de mensaje de error

        // Revisa que el rut tenga su guion
        if (!rut.contains("-")) {
            error += "El rut debe tener su numero verificador";
        }

        if (rut.length() < 8 || rut.length() > 10) { // largo entre 8 y 10 caracteres
            error += "\nLa longitud del rut no es valida.";
        }

        if (error != "") { // si se acumulo algun error
            throw new IllegalArgumentException(error);
        }

        this.rut = rut; // guarda el rut
    }


    /**
     * Obtiene solo la parte numerica del RUT (Aquellos caracteres antes del guion)
      */
    public Integer getNumRut() { // saca solo los numeros del rut

        Integer pos = getRut().indexOf("-"); // busca la posicion del guion
        Integer r = Integer.parseInt((pos != -1 ? getRut().substring(0, pos) : null)); // corta antes del guion

        if (r == null) { // si no hay numero
            throw new IllegalArgumentException("El rut es nulo.");
        }

        return r; // devuelve el numero
    }

    /**
     * Retorna solo el digito verificador del RUT (lo que va despues del guion)
     */
    public String getDvRut() { // saca la letra o numero verificador

        Integer pos = getRut().indexOf("-"); // busca la posicion del guion
        String dv = (pos != -1 ? getRut().substring(pos + 1) : null); // corta despues del guion

        if (dv == null) { // si no hay verificador
            throw new IllegalArgumentException("El digito verificador se encuentra vacio.");
        }

        return dv; // devuelve el verificador
    }

    /**
     * Nombre completo del cliente.
     */
    private String nombre; // su nombre
    public String getNombre() { // lo devuelve
        return nombre;
    }
    public void setNombre(String nombre) { // lo cambia

        // Revisa que el nombre no este vacio y que supere las 100 letras
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre esta vacio");
        }

        if (nombre.length() > 100) { // maximo 100 caracteres
            throw new IllegalArgumentException("El nombre solo puede contener\n100 caracteres.");
        }


        this.nombre = nombre; // guarda el nombre
    }

    /**
     * Direccion del correo electronico del cliente.
     */
    private String correo; // su correo electronico
    public String getCorreo() { // lo devuelve
        return correo;
    }
    public void setCorreo(String correo) { // lo cambia

        // Revisa que el correo sea valido y no supere la longitud de la base de datos.
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo esta vacio");
        }

        // Si no contiene @ o el punto tira un mensaje de error
        if (!correo.contains("@") || !correo.contains(".")) {
            throw new IllegalArgumentException("El correo es invalido.");
        }

        if (correo.length() > 120) { // maximo 120 caracteres
            throw new IllegalArgumentException("El correo solo puede contener\n120 caracteres.");
        }

        this.correo = correo.trim(); // guarda el correo limpio
    }

    /**
     * Direccion del cliente.
     */
    private String direccion; // su direccion de domicilio
    public String getDireccion() { // la devuelve
        return direccion;
    }
    public void setDireccion(String direccion)
    {
        // Revisa que la direccion no este vacia y que supere el limite de la base de datos
        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La direccion esta vacia");
        }

        if (direccion.length() > 80) { // maximo 80 caracteres
            throw new IllegalArgumentException("La direccion solo puede\ncontener 80 caracteres.");
        }

        this.direccion = direccion; // guarda la direccion
    }

    /**
     * Numero telefonico del cliente como Inter
     */
    private Integer telefono; // su numero de contacto
    public Integer getTelefono() { // lo devuelve
        return telefono;
    }
    public void setTelefono(Integer telefono) { // lo cambia
        if (telefono == null) { // no puede ser nulo
            throw new IllegalArgumentException("El telefono no puede estar vacio");
        }

        this.telefono = telefono; // guarda el telefono
    }

    public Cliente(Integer id, String rut, String nombre, String correo, Integer telefono, String direccion) {
        this.id = id; // su id
        this.setRut(rut); // asigna rut validado
        this.setNombre(nombre); // asigna nombre validado
        this.setCorreo(correo); // asigna correo validado
        this.setTelefono(telefono); // asigna telefono validado
        this.setDireccion(direccion); // asigna direccion validada
    }

    // Constructor vacio, usado unicamente para crear instancias vacias con fines de validar valores.
    public Cliente() { }
}
