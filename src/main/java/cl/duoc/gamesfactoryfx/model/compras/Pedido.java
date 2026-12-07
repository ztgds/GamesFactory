package cl.duoc.gamesfactoryfx.model.compras;

import cl.duoc.gamesfactoryfx.model.PrecioCalculable;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;
import cl.duoc.gamesfactoryfx.model.productos.Producto;

import java.io.IOException;
import java.lang.reflect.Array;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import cl.duoc.gamesfactoryfx.model.productos.Producto;
import cl.duoc.gamesfactoryfx.model.clientes.Cliente;

public class Pedido implements PrecioCalculable
{
    public final ArrayList<String> ESTADOS_DISPONIBLES = new ArrayList<>(List.of(
            "Procesando", "En espera", "Confirmado", "Listo para retiro", "Cancelado")
    );

    private final Integer id;
    public Integer getId() {
        return id;
    }

    private Integer idCliente;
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

    private LocalDate fecha;
    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    /*public void setFechaYMD(Integer yyyy, Integer mm, Integer dd) {
        this.fecha = LocalDate.of(yyyy, mm, dd);
    }*/

    private ArrayList<Producto> productos = new ArrayList<>();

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

    private Integer cantidad;
    public Integer getCantidad() {
        Integer len = productos != null ? productos.size() : 0;
        return len;
    }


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

    public Pedido(Integer id, Integer idCliente, ArrayList<Producto> productos, LocalDate fecha, String estado)
    {
        this.id = id;
        this.setIdCliente(idCliente);
        this.setProductos(productos);
        this.setFecha(fecha);
        this.setEstado(estado);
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

    public void addProducto(Producto producto) throws Exception
    {
        if (producto == null)
        {
            throw new Exception("El producto a agregar es nulo");
        }

        productos.add(producto);
    }
    public void removeProducto(Producto producto) throws Exception {
        if (producto == null || !productos.contains(producto))
        {
            throw new Exception("El producto a remover es nulo o no esta en la lista.");
        }

        productos.remove(producto);
    }

    public void removeProductoId(Integer idProducto)
    {
        for (Producto p : productos)
        {
            if (p == null)
            {
                continue;
            }

            if (p.getId().equals(idProducto))
            {
                productos.remove(p);
                break;
            }
        }
    }
}
