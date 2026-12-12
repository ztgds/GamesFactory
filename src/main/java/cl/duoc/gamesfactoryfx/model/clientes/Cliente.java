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

    // El id nunca puede estar vacio
    public void setId(Integer id) {
        if (id == null) {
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

    // Revisa que el RUT no sea nulo o que este vacio
    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El rut no puede estar vacio");
        }

        String error = "";

        // Revisa que el rut tenga su guion
        if (!rut.contains("-")) {
            error += "El rut debe tener su numero verificador";
        }

        if (rut.length() < 8 || rut.length() > 10) {
            error += "\nEl rut debe tener su numero verificador";
        }

        if (error != "") {
            throw new IllegalArgumentException(error);
        }

        this.rut = rut;
    }

    // Sacar solo el digito verificador (lo que va despues del guion)
    public String getDvRut() {

        Integer pos = getRut().indexOf("-");
        String dv = (pos != -1 ? getRut().substring(pos + 1) : null);

        if (dv == null) {
            throw new IllegalArgumentException("El digito verificador se encuentra vacio.");
        }

        return dv;
    }

    // Sacar solo la parte numerica (lo que va antes del guion)
    public Integer getNumRut() {

        Integer pos = getRut().indexOf("-");
        Integer r = Integer.parseInt((pos != -1 ? getRut().substring(0, pos) : null));

        if (r == null) {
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

    // Revisa que el nombre no este vacio y que no se pase de 100 letras
    public void setNombre(String nombre) {

        if (nombre == null || nombre.isBlank() || nombre.length() > 100) {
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

    // Revisa que el correo tenga @ y punto
    public void setCorreo(String correo) {

        if (correo == null || correo.isBlank() || correo.length() > 120) {
            throw new IllegalArgumentException("El correo esta vacio\nO se supero limite de caracteres para el correo es 120");
        }

        if (!correo.contains("@") || !correo.contains(".")) {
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

    // Revisa que la direccion no este vacia y que no se pase de 80 letras
    public void setDireccion(String direccion) {

        if (direccion == null || direccion.isBlank() || direccion.length() > 80) {
            throw new IllegalArgumentException("La direccion esta vacia\no se supero el limite de caracteres para la direccion de 80");
        }

        this.direccion = direccion;
    }

    private Integer telefono;
    public Integer getTelefono() {
        return telefono;
    }
    public void setTelefono(Integer telefono) {
        if (telefono == null)
        {
            throw new IllegalArgumentException("El telefono no puede estar vacio");
        }

        this.telefono = telefono;
    }

    // Constructor
    public Cliente(Integer id, String rut, String nombre, String correo, String direccion) {
        this.setId(id);
        this.setRut(rut);
        this.setNombre(nombre);
        this.setCorreo(correo);
        this.setTelefono(telefono);
        this.setDireccion(direccion);
    }
}
