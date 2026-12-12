package cl.duoc.gamesfactoryfx.model.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;

/**
 * Consola de videojuegos.
 * Consola hereda de producto.
 */
public class Consola extends Producto {
    public Consola(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial) {
        super(id, nombre, sku, precioBase, stock, usado, edicionEspecial);
        this.setIdTipo(ProductoConstants.ID_TIPO_CONSOLA);
    }

    // Su prefijo de SKU
    @Override
    public String getPrefix() {
        return "CON";
    }

    // Como se muestra en pantalla
    @Override
    public String getTipoString() {
        return "Consola";
    }
}
