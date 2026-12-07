package cl.duoc.gamesfactoryfx.model.productos;

public class Accesorio extends Producto
{
    public final Integer ID_TIPO = 3;

    public Plataforma plataforma;
    public Plataforma getPlataforma() {
        return plataforma;
    }
    public void setPlataforma(Plataforma plataforma) {
        this.plataforma = plataforma;
    }


    public Accesorio(Integer id, String nombre, String sku, Integer precioBase, Boolean usado, Boolean edicionEspecial, Plataforma plataforma)
    {
        super(id, nombre, sku, precioBase, usado, edicionEspecial);
        this.setIdTipo(ID_TIPO);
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
