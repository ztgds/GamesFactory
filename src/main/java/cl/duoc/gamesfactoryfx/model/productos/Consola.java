package cl.duoc.gamesfactoryfx.model.productos;

public class Consola extends Producto
{
    public final Integer ID_TIPO = 1;

    public Consola(Integer id, String nombre, String sku, Integer precioBase, Boolean usado, Boolean edicionEspecial)
    {
        super(id, nombre, sku, precioBase, usado, edicionEspecial);
        this.setIdTipo(ID_TIPO);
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
