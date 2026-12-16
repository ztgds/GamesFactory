package cl.duoc.gamesfactoryfx.model.productos; // paquete de los modelos de producto

import cl.duoc.gamesfactoryfx.common.ProductoConstants; // los numeros de tipo de producto
import cl.duoc.gamesfactoryfx.model.IPoseePlataforma; // el contrato de "tiene plataforma"

/**
 * Juego compatible para una plataforma.
 * hereda atributos y metodos de Producto, agregando plataforma compatible.
 */
public class Juego extends Producto implements IPoseePlataforma {
    /**
     * Plataforma compatible con el juego
     */
    private Plataforma plataforma; // su plataforma
    @Override
    public Plataforma getPlataforma() { // la devuelve
        return plataforma;
    }
    public void setPlataforma(Plataforma plataforma) { // la cambia
        this.plataforma = plataforma;
    }

    public Juego(Integer id, String nombre, String sku, Integer precioBase, Integer stock, Boolean usado, Boolean edicionEspecial, Plataforma plataforma) {
        super(id, nombre, sku, precioBase, stock, usado, edicionEspecial); // le pasa los datos comunes al padre
        this.setIdTipo(ProductoConstants.ID_TIPO_JUEGO); // que tipo es: juego
        this.setPlataforma(plataforma); // su plataforma
    }

    // Su prefijo de SKU
    @Override
    public String getPrefix() {
        return "JGO"; // JGO para juego
    }

    // Como se muestra en pantalla
    @Override
    public String getTipoString() {
        return "Juego";
    }

    // Retorna la plataforma del Juego
    @Override
    public String getInformacionAdicional() {
        return getPlataforma().toString(); // el dato extra que muestra es su plataforma
    }
}
