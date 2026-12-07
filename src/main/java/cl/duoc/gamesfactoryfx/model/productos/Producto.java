package cl.duoc.gamesfactoryfx.model.productos;

import cl.duoc.gamesfactoryfx.model.PrecioCalculable;

import java.util.ArrayList;
import java.util.List;

public abstract class Producto implements PrecioCalculable
{
    /**
     * Descuento calculable como porcentaje si el producto es usado.
     */
    private final Double descuentoUsado = 0.40;

    /**
     * Aumento calculable como porcentaje si el producto pertenece a una edicion especial
     */
    private final Double aumentoEdEspecial = 1.70;

    /**
     * Identificador unico del producto
     */
    private final Integer id;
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
        if (idTipo == null)
        {
            throw new IllegalArgumentException("El id del tipo no puede ser nulo");
        }

        if (this.idTipo != null)
        {
            throw new IllegalArgumentException("El id del tipo de producto no se puede cambiar.");
        }

        this.idTipo = idTipo;
    }

    /**
     * SKU del producto, unico a un modelo especifico de producto
     * Por ejemplo: PS4 = CON-004
     * (No es unico al producto como el ID).
     */
    private String sku;
    public String getSku() {
        return sku;
    }
    public void setSku(String sku)
    {
        if (sku == null || sku.isEmpty() || sku.isBlank())
        {
            throw new IllegalArgumentException("El sku no puede estar vacio.");
        }

        this.sku = getPrefix() + " " + sku;
    }

    /**
     * Precio base del producto para poder calcular su precio final.
     */
    private Integer precioBase;
    public Integer getPrecioBase() {
        return precioBase;
    }
    public void setPrecioBase(Integer precioBase) {
        if (precioBase == null || precioBase <= 0)
        {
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
    public void setEdicionEspecial(Boolean edicionEspecial)
    {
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
        if (nombre == null || nombre.isEmpty() || nombre.isBlank())
        {
            throw new IllegalArgumentException("El nombre no puede estar en blanco");
        }

        this.nombre = nombre;
    }

    public final ArrayList<String> ESTADOS_DISPONIBLES = new ArrayList<>(
        List.of("Disponible", "Agotado")
    );

    public String estado;
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        if (!ESTADOS_DISPONIBLES.contains(estado))
        {
            throw new IllegalArgumentException("Estado '" + estado + "' invalido.\nSolo se admiten: " + ESTADOS_DISPONIBLES);
        }

        this.estado = estado;
    }

    public Producto(Integer id, String nombre, String sku, Integer precioBase, Boolean usado, Boolean edicionEspecial) {
        this.id = id;
        this.nombre = nombre;
        this.sku = sku;
        this.precioBase = precioBase;
        this.usado = usado;
        this.edicionEspecial = edicionEspecial;

        this.setEstado("Disponible");
    }

    @Override
    public Integer getPrecioFinal()
    {
        Long precio = Math.round((precioBase * (edicionEspecial ? aumentoEdEspecial : 1.0)) * (usado ? descuentoUsado : 1.0));
        return precio.intValue();
    }

    public abstract String getPrefix();
    public abstract String getTipoString();
}
