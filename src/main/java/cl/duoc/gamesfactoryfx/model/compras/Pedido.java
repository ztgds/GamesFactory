package cl.duoc.gamesfactoryfx.model.compras;

import cl.duoc.gamesfactoryfx.model.PrecioCalculable;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.Producto;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.gamesfactoryfx.model.productos.Producto;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

public class Pedido implements PrecioCalculable
{
    private final Integer id;
    public Integer getId() {
        return id;
    }

    public Integer idCliente;
    public Integer getIdCliente() {
        return idCliente;
    }
    public void setIdCliente(Integer idCliente) {
        if (idCliente == null)
        {
            throw new IllegalArgumentException("El Identificador del cliente no puede ser nulo.");
        }

        this.idCliente = idCliente;
    }

    public ArrayList<Producto> productos = new ArrayList<>();

    public ArrayList<Producto> getProductos() {
        return productos;
    }
    public void setProductos(ArrayList<Producto> productos) {
        if (productos == null || productos.isEmpty())
        {
            System.out.println("INFO: LISTA VACIA");
            productos = new ArrayList<>();
        }

        this.productos = productos;
    }

    public final ArrayList<String> ESTADOS_DISPONIBLES = new ArrayList<>(List.of(
            "Procesando", "En espera", "Confirmado", "Listo para retiro", "Cancelado")
    );

    public String estado;
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        if (!ESTADOS_DISPONIBLES.contains(estado))
        {
            throw new IllegalArgumentException("Estado '" + estado + "' invalido.\nSolo se admiten: " + ESTADOS_DISPONIBLES);
        }

        this.estado = estado;
    }

    public Pedido(Integer id, ArrayList<Producto> productos)
    {
        this.id = id;
        this.setProductos(productos);
        this.setEstado(ESTADOS_DISPONIBLES.get(0));
    }

    /**
     * Obteniene los precios en un ciclo con los precios finales de todos los productos en la lista
     */
    @Override
    public Integer getPrecioFinal() {
        Integer precio = 0;

        for (Producto p : productos)
        {
            if (p == null)
            {
                continue;
            }

            precio += p.getPrecioFinal();
        }

        return precio;
    }
}
