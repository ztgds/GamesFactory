package cl.duoc.gamesfactoryfx.model.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;

public class Accesorio extends Producto
{
    public Plataforma plataforma;
    public Plataforma getPlataforma() {
        return plataforma;
    }
    public void setPlataforma(Plataforma plataforma) {
        this.plataforma = plataforma;
    }

    public Accesorio(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial, Plataforma plataforma)
    {
        super(id, nombre, sku, precioBase, stock, usado, edicionEspecial);
        this.setIdTipo(ProductoConstants.ID_TIPO_ACCESORIO);
        this.setPlataforma(plataforma);
    }

    @Override
    public String getPrefix() {
        return "ACC";
    }

    @Override
    public String getTipoString() {
        return "Accesorio";
    }
}
