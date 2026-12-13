package cl.duoc.gamesfactoryfx.model.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;
import cl.duoc.gamesfactoryfx.model.IPrecioCalculable;

import java.util.ArrayList;
import java.util.List;

// Producto clase padre abstracta (plantilla que no se puede instanciar directamente) que implementa PrecioCalculable
public abstract class Producto implements IPrecioCalculable {
    /**
     * Identificador unico del producto
     */
    private Integer id;
    public Integer getId() {
        return id;
    }

    /**
     * Id del tipo de producto.
     */
    private Integer idTipo = null;
    public Integer getIdTipo() {
        return idTipo;
    }

    public void setIdTipo(Integer idTipo) {
        if (idTipo == null) {
            throw new IllegalArgumentException("El id del tipo no puede ser nulo");
        }

        if (this.idTipo != null) {
            throw new IllegalArgumentException("El id del tipo de producto no se puede cambiar.");
        }

        this.idTipo = idTipo;
    }

    /**
     * Nombre de presentacion del tipo del producto (Ej "Consola", "Juego"...)
     */
    private String tipoString;
    public abstract String getTipoString();

    /**
     * SKU del producto, unico a un modelo especifico de producto
     * Por ejemplo: PS4 = CON-004
     * (No es unico a la instancia del producto como el ID).
     */
    private String sku;
    public String getSku() {
        return sku;
    }

    /**
     * Retorna el SKU sin su prefijo.
     */
    public String getSkuSufijo() {
        Integer pos = getSku().indexOf("-");
        String dv = (pos != -1 ? getSku().substring(pos + 1) : null);
        return dv;
    }

    // Al guardar el SKU lo guarda con el prefijo del tipo (CON-, JGO-, etc)
    public void setSku(String sku) {
        if (sku == null || sku.isEmpty() || sku.isBlank()) {
            throw new IllegalArgumentException("El sku no puede estar vacio.");
        }

        this.sku = getPrefix() + "-" + sku;
    }

    /**
     * Precio base del producto para poder calcular su precio final.
     */
    private Integer precioBase;
    public Integer getPrecioBase() {
        return precioBase;
    }
    // El precio base no puede ser cero o negativo
    public void setPrecioBase(Integer precioBase) {
        if (precioBase == null || precioBase <= 0) {
            throw new IllegalArgumentException("El precio base no puede estar nulo y debe ser positivo");
        }

        this.precioBase = precioBase;
    }

    /**
     * Si el producto es usado. A este se le aplicara un descuento.
     */
    private Boolean usado;
    public Boolean getUsado() {
        return usado;
    }

    public void setUsado(Boolean usado) {
        this.usado = (usado == null ? false : usado);
    }

    /**
     * Si el producto pertenece a una edicion especial.
     */
    private Boolean edicionEspecial;
    public Boolean getEdicionEspecial() {
        return edicionEspecial;
    }

    public void setEdicionEspecial(Boolean edicionEspecial) {
        this.edicionEspecial = (edicionEspecial == null ? false : edicionEspecial);
    }

    /**
     * Nombre de presentacion del producto.
     */
    private String nombre;
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isEmpty() || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar en blanco");
        }

        this.nombre = nombre;
    }

    // Los estados que puede tener
    public final ArrayList<String> ESTADOS_DISPONIBLES = new ArrayList<>(
        List.of("Disponible", "Agotado", "No disponible")
    );

    private Integer stock;
    public Integer getStock() {
        return stock;
    }
    // No puede haber stock negativo
    public void setStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser nulo o negativo.");
        }

        this.stock = stock;
    }

    public void calcularStock(List<Producto> productos) {
        setStock(productos.stream()
            .filter(p -> p.getSku().equals(getSku()) && p.getEstado().equals("Disponible"))
            .toList()
            .size());
    }

    // Estado actual
    private String estado;
    public String getEstado() {
        if (estado == null || estado.isBlank()) {
            estado = (stock > 0 ? ESTADOS_DISPONIBLES.get(0) : ESTADOS_DISPONIBLES.get(1));
        }

        return estado;
    }

    public void setEstado(String estado) {
        if (!ESTADOS_DISPONIBLES.contains(estado)) {
            throw new IllegalArgumentException("Estado '" + estado + "' invalido.\nSolo se admiten: " + ESTADOS_DISPONIBLES);
        }

        this.estado = estado;
    }

    // Cuanto vale al final, precio base, sube si es edicion especial, baja si esta usado
    private Integer precioFinal;
    @Override
    public Integer getPrecioFinal() {
        Long precio = Math.round((precioBase
            * (edicionEspecial ? ProductoConstants.AUMENTO_EDICION_ESPECIAL : 1.0))
            * (usado ? ProductoConstants.DESCUENTO_USADO : 1.0)
        );
        return precioFinal = precio.intValue();
    }

    /**
     * Usado internamente por el programa para mostrar informacion adicional de una subclase
     * (Como Plataforma para aquellos que lo implementen)
     */
    public String informacionAdicional;
    public String getInformacionAdicional() {
        return informacionAdicional = "";
    }

    // Constructor
    public Producto(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial) {
        this.id = id;
        this.setNombre(nombre);
        this.setSku(sku);
        this.setPrecioBase(precioBase);
        this.setStock(stock);
        this.setUsado(usado);
        this.setEdicionEspecial(edicionEspecial);
    }

    // Cada tipo de producto tiene su propio prefijo de SKU
    public abstract String getPrefix();

    @Override
    public String toString() {
        return getNombre() + " - (ID " + getId() + ") - (SKU: " + getSku() + ")";
    }
}
