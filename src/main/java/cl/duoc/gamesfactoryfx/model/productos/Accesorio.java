package cl.duoc.gamesfactoryfx.model.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;

/**
 * Accesorio diseñado para una plataforma.
 * hereda atributos y metodos de Producto, agregando plataforma compatible.
 */
public class Accesorio extends Producto {
    /**
     * Plataforma compatible con el accesorio
     */
    public Plataforma plataforma;
    public Plataforma getPlataforma() {
        return plataforma;
    }
    public void setPlataforma(Plataforma plataforma) {
        this.plataforma = plataforma;
    }

    public Accesorio(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial, Plataforma plataforma) {
        super(id, nombre, sku, precioBase, stock, usado, edicionEspecial);
        this.setIdTipo(ProductoConstants.ID_TIPO_ACCESORIO);
        this.setPlataforma(plataforma);
    }

    // Su prefijo de SKU
    @Override
    public String getPrefix() {
        return "ACC";
    }

    // Como se muestra en pantalla
    @Override
    public String getTipoString() {
        return "Accesorio";
    }
}
