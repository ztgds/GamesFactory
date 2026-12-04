package cl.duoc.gamesfactoryfx.model.productos;

public class Juego extends Producto
{
    public final Integer ID_TIPO = 2;

    public Juego(Integer id, String nombre, String sku, Integer precioBase, Boolean usado, Boolean edicionEspecial)
    {
        super(id, nombre, sku, precioBase, usado, edicionEspecial);
        this.setIdTipo(ID_TIPO);
    }

    @Override
    public String getPrefix() {
        return "JGO";
    }

    @Override
    public String getTipoString() {
        return "Juego";
    }
}
