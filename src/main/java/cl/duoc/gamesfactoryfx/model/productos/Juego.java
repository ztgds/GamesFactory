package cl.duoc.gamesfactoryfx.model.productos;

import cl.duoc.gamesfactoryfx.common.ProductoConstants;
import cl.duoc.gamesfactoryfx.model.IPoseePlataforma;

/**
 * Juego compatible para una plataforma.
 * hereda atributos y metodos de Producto, agregando plataforma compatible.
 */
public class Juego extends Producto implements IPoseePlataforma {
    /**
     * Plataforma compatible con el juego
     */
    private Plataforma plataforma;
    @Override
    public Plataforma getPlataforma() {
        return plataforma;
    }
    public void setPlataforma(Plataforma plataforma) {
        this.plataforma = plataforma;
    }

    public Juego(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial, Plataforma plataforma) {
        super(id, nombre, sku, precioBase, stock, usado, edicionEspecial);
        this.setIdTipo(ProductoConstants.ID_TIPO_JUEGO);
        this.setPlataforma(plataforma);
    }

    // Su prefijo de SKU
    @Override
    public String getPrefix() {
        return "JGO";
    }

    // Como se muestra en pantalla
    @Override
    public String getTipoString() {
        return "Juego";
    }

    // Retorna la plataforma del Juego
    @Override
    public String getInformacionAdicional() {
        return getPlataforma().toString();
    }
}
