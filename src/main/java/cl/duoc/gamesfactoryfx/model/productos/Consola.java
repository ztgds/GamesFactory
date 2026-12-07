package cl.duoc.gamesfactoryfx.model.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;

public class Consola extends Producto {
    public Consola(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial) {
        super(id, nombre, sku, precioBase, stock, usado, edicionEspecial);
        this.setIdTipo(ProductoConstants.ID_TIPO_CONSOLA);
    }

    @Override
    public String getPrefix() {
        return "CON";
    }

    @Override
    public String getTipoString() {
        return "Consola";
    }
}
