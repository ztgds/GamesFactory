package cl.duoc.gamesfactoryfx.model.productos; // paquete de los modelos de producto

import cl.duoc.gamesfactoryfx.common.ProductoConstants; // los numeros de tipo de producto

/**
 * Consola de videojuegos.
 * Consola hereda de producto.
 */
public class Consola extends Producto {
    public Consola(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial) {
        super(id, nombre, sku, precioBase, stock, usado, edicionEspecial); // le pasa los datos comunes al padre
        this.setIdTipo(ProductoConstants.ID_TIPO_CONSOLA); // que tipo es: consola
    }

    // Su prefijo de SKU
    @Override
    public String getPrefix() {
        return "CON"; // CON para consola
    }

    // Como se muestra en pantalla
    @Override
    public String getTipoString() {
        return "Consola";
    }
}
