package cl.duoc.gamesfactoryfx.model.compras;

import cl.duoc.gamesfactoryfx.model.PrecioCalculable;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.Producto;

import java.util.ArrayList;
import cl.duoc.gamesfactoryfx.model.productos.Producto;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

public class Pedido implements PrecioCalculable
{
    /**
     * Nada xdxd
     */
    public Cliente clienteAsociado;

    public ArrayList<Producto> productos = new ArrayList<>();

    public Pedido()
    {

    }

    @Override
    public Integer getPrecioFinal() {
        // TODO:
        // Obtener los precios en un ciclo con los precios finales de los productos en la lista productos
        return 0;
    }
}
