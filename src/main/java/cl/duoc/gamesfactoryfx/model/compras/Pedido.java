package cl.duoc.gamesfactoryfx.model.compras;

import cl.duoc.gamesfactoryfx.model.IPrecioCalculable;
import cl.duoc.gamesfactoryfx.model.productos.Producto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Un pedido, lo que compro un cliente, cuando lo compro y en que estado esta
 * Implementa PrecioCalculable para poder saber cuanto va a costar al final
 */
public class Pedido implements IPrecioCalculable {
    /**
     * Los estados que puede tener un pedido
     */
    public final ArrayList<String> ESTADOS_DISPONIBLES = new ArrayList<>(List.of(
            "Procesando", "En espera", "Confirmado", "Listo para retiro", "Cancelado")
    );

    /**
     * Identificador unico del pedido.
     */
    private final Integer ID;
    public Integer getId() {
        return ID;
    }

    /**
     * Identificador unico del cliente asociado.
     */
    private Integer idCliente;
    public Integer getIdCliente() {
        return idCliente;
    }
    public void setIdCliente(Integer idCliente) {
        if (idCliente == null) {
            throw new IllegalArgumentException("El Identificador del cliente no puede ser nulo.");
        }

        this.idCliente = idCliente;
    }

    /**
     * Fecha del pedido
     */
    private LocalDate fecha;
    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /**
     * Lista de productos que contiene el pedido.
     */
    private ArrayList<Producto> productos = new ArrayList<>();
    public ArrayList<Producto> getProductos() {
        return productos;
    }
    public void setProductos(ArrayList<Producto> productos) {
        if (productos == null || productos.isEmpty()) {
            System.out.println("INFO: LISTA VACIA");
            productos = new ArrayList<>();
        }

        this.productos = productos;
    }

    /**
     * La cantidad de productos dentro del pedido
     */
    private Integer cantidad;
    public Integer getCantidad() {
        Integer len = productos != null ? productos.size() : 0;
        return cantidad = len;
    }

    /**
     * Estado actual del pedido
     */
    public String estado;
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        if (!ESTADOS_DISPONIBLES.contains(estado)) {
            throw new IllegalArgumentException("Estado '" + estado + "' invalido.\nSolo se admiten: " + ESTADOS_DISPONIBLES);
        }

        this.estado = estado;
    }

    public Pedido(Integer id, Integer idCliente, ArrayList<Producto> productos, LocalDate fecha, String estado) {
        this.ID = id;
        this.setIdCliente(idCliente);
        this.setProductos(productos);
        this.setFecha(fecha);
        this.setEstado(estado);
    }

    /**
     * Obtiene la suma de los precios finales de todos los productos del pedido
     * (ciclo simple por la lista, usando el precio final de cada producto)
     */
    @Override
    public Integer getPrecioFinal() {
        Integer precio = 0;

        if (productos != null && !productos.isEmpty()) {
            for (Producto p : productos) {
                if (p == null) {
                    continue;
                }

                precio += p.getPrecioFinal();
            }
        }

        return precio;
    }

    /**
     * Agrega un producto al pedido.
     */
    public void agregarProducto(Producto producto) throws Exception {
        if (producto == null) {
            throw new Exception("El producto a agregar es nulo");
        }

        productos.add(producto);
    }

    /**
     * Remueve un producto del pedido.
     */
    public void removerProducto(Producto producto) throws Exception {
        if (producto == null || !productos.contains(producto)) {
            throw new Exception("El producto a remover es nulo o no esta en la lista.");
        }

        productos.remove(producto);
    }

    /**
     * Remueve un producto del pedido a traves de su ID.
     */
    public void removerProductoId(Integer idProducto) {
        for (Producto p : productos) {
            if (p == null) {
                continue;
            }

            if (p.getId().equals(idProducto)) {
                productos.remove(p);
                break;
            }
        }
    }
}