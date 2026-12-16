package cl.duoc.gamesfactoryfx.model.productos; // paquete de los modelos de producto

/**
 * Clase vacia utilizada unicamente para crear instancias con el fin de validaciones.
 */
public class ProductoSample extends Producto // un producto en blanco para las pruebas de validacion
{
    @Override
    public String getTipoString() { return ""; } // no tiene tipo, devuelve nada

    @Override
    public String getPrefix() { return ""; } // no tiene prefijo de sku

    public ProductoSample() {} // constructor sin datos
}
