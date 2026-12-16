package cl.duoc.gamesfactoryfx.model.productos; // paquete de los modelos de producto

import cl.duoc.gamesfactoryfx.common.ProductoConstants; // los numeros fijos de la app
import cl.duoc.gamesfactoryfx.model.IPrecioCalculable; // el contrato de "tiene precio final"

import java.util.ArrayList; // para la lista de estados
import java.util.List; // para la lista de productos

// Producto clase padre abstracta (plantilla que no se puede instanciar directamente) que implementa PrecioCalculable
public abstract class Producto implements IPrecioCalculable {
    /**
     * Identificador unico del producto
     */
    private Integer id; // su numero unico
    public Integer getId() { // lo devuelve
        return id;
    }

    /**
     * Id del tipo de producto.
     */
    private Integer idTipo = null; // de que tipo es (1 consola, 2 juego, 3 accesorio)
    public Integer getIdTipo() { // lo devuelve
        return idTipo;
    }

    public void setIdTipo(Integer idTipo) { // lo cambia
        if (idTipo == null) { // no puede quedarse sin tipo
            throw new IllegalArgumentException("El id del tipo no puede ser nulo");
        }

        if (this.idTipo != null) { // el tipo se pone una sola vez
            throw new IllegalArgumentException("El id del tipo de producto no se puede cambiar.");
        }

        this.idTipo = idTipo;
    }

    /**
     * Nombre de presentacion del tipo del producto (Ej "Consola", "Juego"...)
     */
    private String tipoString; // el nombre del tipo
    public abstract String getTipoString(); // cada hijo dice como se llama su tipo

    /**
     * SKU del producto, unico a un modelo especifico de producto
     * Por ejemplo: PS4 = CON-004
     * (No es unico a la instancia del producto como el ID).
     */
    private String sku; // su codigo de modelo
    public String getSku() { // lo devuelve
        return sku;
    }

    /**
     * Retorna el SKU sin su prefijo.
     */
    public String getSkuSufijo() { // el sku sin la parte de adelante
        Integer pos = getSku().indexOf("-"); // donde esta el guion
        String dv = (pos != -1 ? getSku().substring(pos + 1) : null); // lo que va despues del guion
        return dv;
    }

    // Al guardar el SKU lo guarda con el prefijo del tipo (CON-, JGO-, etc)
    public void setSku(String sku) {
        if (sku == null || sku.isBlank()) { // no puede venir vacio
            throw new IllegalArgumentException("El sku no puede estar vacio.");
        }

        if (sku.length() > 12) { // el numero solo trae 12 casillas
            throw new IllegalArgumentException("El sku solo puede contener\n12 caracteres.");
        }

        this.sku = getPrefix() + "-" + sku; // lo guarda con su prefijo pegado
    }

    /**
     * Precio base del producto para poder calcular su precio final.
     */
    private Integer precioBase; // su precio de etiqueta
    public Integer getPrecioBase() { // lo devuelve
        return precioBase;
    }
    public void setPrecioBase(Integer precioBase) {

        // El precio base no puede ser cero o negativo
        if (precioBase == null || precioBase <= 0) {
            throw new IllegalArgumentException("El precio base no puede ser nulo\ny debe ser positivo");
        }

        this.precioBase = precioBase;
    }

    /**
     * Si el producto es usado. A este se le aplicara un descuento.
     */
    private Boolean usado; // si tiene uso
    public Boolean getUsado() { // lo devuelve
        return usado;
    }

    public void setUsado(Boolean usado) { // lo cambia
        this.usado = (usado == null ? false : usado); // si viene vacio, no esta usado
    }

    /**
     * Si el producto pertenece a una edicion especial.
     */
    private Boolean edicionEspecial; // si es la version especial
    public Boolean getEdicionEspecial() { // lo devuelve
        return edicionEspecial;
    }

    public void setEdicionEspecial(Boolean edicionEspecial) { // lo cambia
        this.edicionEspecial = (edicionEspecial != null && edicionEspecial); // si viene vacio, no lo es
    }

    /**
     * Nombre de presentacion del producto.
     */
    private String nombre; // su nombre
    public String getNombre() { // lo devuelve
        return nombre;
    }
    public void setNombre(String nombre) { // lo cambia
        if (nombre == null || nombre.isBlank()) { // no puede venir vacio
            throw new IllegalArgumentException("El nombre no puede estar en blanco");
        }

        this.nombre = nombre;
    }

    // Los estados que puede tener
    public final ArrayList<String> ESTADOS_DISPONIBLES = new ArrayList<>(
        List.of("Disponible", "En espera", "Agotado", "No disponible") // la lista fija de estados
    );

    private Integer stock; // cuantos quedan
    public Integer getStock() { // lo devuelve
        return stock;
    }
    // No puede haber stock negativo
    public void setStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser nulo o negativo.");
        }

        this.stock = stock;
    }

    public void calcularStock(List<Producto> productos) { // cuenta cuantos de este sku hay disponibles
        Integer stock = 0; // el contador desde cero
        for (Producto producto : productos) { // revisa uno por uno
            if (producto.getSku().equals(getSku()) && producto.getEstado().equals("Disponible")) { // si es el mismo modelo y esta disponible
                stock++;
            }
        }

        setStock(stock); // lo guarda
    }

    // Estado actual
    private String estado; // en que estado esta
    public String getEstado() {
        if (estado == null || estado.isBlank()) { // si aun no tiene, lo saca del stock
            estado = (stock > 0 ? ESTADOS_DISPONIBLES.get(0) : ESTADOS_DISPONIBLES.get(1)); // con stock va disponible, sin stock va en espera
        }

        return estado;
    }

    public void setEstado(String estado) { // lo cambia
        if (!ESTADOS_DISPONIBLES.contains(estado)) { // solo los de la lista
            throw new IllegalArgumentException("Estado '" + estado + "' invalido.\nSolo se admiten: " + ESTADOS_DISPONIBLES);
        }

        this.estado = estado;
    }

    // Cuanto vale al final, precio base, sube si es edicion especial, baja si esta usado
    private Integer precioFinal; // su precio real de venta
    @Override
    public Integer getPrecioFinal() {
        Long precio = Math.round((precioBase // parte del precio base
            * (edicionEspecial ? ProductoConstants.AUMENTO_EDICION_ESPECIAL : 1.0)) // y le sube si es edicion especial
            * (usado ? ProductoConstants.DESCUENTO_USADO : 1.0) // y le baja si esta usado
        );
        return precioFinal = precio.intValue();
    }

    /**
     * Informacion adicional de una subclase (ej: la Plataforma para un juego o un accesorio).
     */
    public String getInformacionAdicional() {
        return ""; // el padre no trae nada extra
    }

    // Constructor
    public Producto(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial) {
        this.id = id; // su id
        this.setNombre(nombre); // validando cada campo
        this.setSku(sku);
        this.setPrecioBase(precioBase);
        this.setStock(stock);
        this.setUsado(usado);
        this.setEdicionEspecial(edicionEspecial);
    }

    // Constructor vacio, usado solo para el Sample usado para validaciones.
    public Producto() {}

    // Cada tipo de producto tiene su propio prefijo de SKU
    public abstract String getPrefix();

    @Override
    public String toString() {
        return getNombre() + " - (ID " + getId() + ") - (SKU: " + getSku() + ")"; // como se muestra en la tabla
    }
}
