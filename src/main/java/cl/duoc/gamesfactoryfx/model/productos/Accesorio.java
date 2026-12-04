package cl.duoc.gamesfactoryfx.model.productos;

public class Accesorio extends Producto
{
    public final Integer ID_TIPO = 3;

    public Accesorio(Integer id, String nombre, String sku, Integer precioBase, Boolean usado, Boolean edicionEspecial)
    {
        super(id, nombre, sku, precioBase, usado, edicionEspecial);
        this.setIdTipo(ID_TIPO);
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
