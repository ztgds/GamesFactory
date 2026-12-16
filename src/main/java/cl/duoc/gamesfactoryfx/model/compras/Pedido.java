package cl.duoc.gamesfactoryfx.model.compras; // paquete de los modelos de compras

import cl.duoc.gamesfactoryfx.model.IPrecioCalculable; // interfaz para cosas con precio
import cl.duoc.gamesfactoryfx.model.productos.Producto; // el modelo de producto
import java.time.LocalDate; // para el manejo de fechas
import java.util.ArrayList; // para listas dinamicas
import java.util.List; // interfaz de lista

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
    private Integer id; // su numero unico (id)
    public Integer getId() { // lo devuelve
        return id;
    }

    /**
     * Identificador unico del cliente asociado.
     */
    private Integer idCliente; // id del cliente que compro
    public Integer getIdCliente() { // lo devuelve
        return idCliente;
    }
    public void setIdCliente(Integer idCliente) { // lo cambia
        if (idCliente == null) { // el cliente es obligatorio
            throw new IllegalArgumentException("El Identificador del cliente no puede ser nulo.");
        }

        this.idCliente = idCliente; // guarda el id del cliente
    }

    /**
     * Fecha del pedido
     */
    private LocalDate fecha; // fecha en que se creo
    public LocalDate getFecha() { // la devuelve
        return fecha;
    }
    public void setFecha(LocalDate fecha) { // la cambia
        this.fecha = fecha; // guarda la fecha
    }

    /**
     * Lista de productos que contiene el pedido.
     */
    private ArrayList<Producto> productos = new ArrayList<>(); // lista de items
    public ArrayList<Producto> getProductos() { // la devuelve
        return productos;
    }
    public void setProductos(ArrayList<Producto> productos) { // la cambia
        if (productos == null || productos.isEmpty()) { // si viene vacia o nula
            System.out.println("INFO: LISTA VACIA");
            productos = new ArrayList<>(); // crea una lista limpia
        }

        this.productos = productos; // guarda los productos
    }

    /**
     * La cantidad de productos dentro del pedido
     */
    private Integer cantidad; // total de items
    public Integer getCantidad() { // cuenta y devuelve cuantos son
        Integer len = productos != null ? productos.size() : 0; // largo de la lista
        return cantidad = len; // guarda y devuelve
    }

    /**
     * Estado actual del pedido
     */
    public String estado; // estado en el que esta
    public String getEstado() { // lo devuelve
        return estado;
    }
    public void setEstado(String estado) { // lo cambia
        if (!ESTADOS_DISPONIBLES.contains(estado)) { // debe estar en la lista permitida
            throw new IllegalArgumentException("Estado '" + estado + "' invalido.\nSolo se admiten: " + ESTADOS_DISPONIBLES);
        }

        this.estado = estado; // guarda el estado
    }

    public Pedido(Integer id, Integer idCliente, ArrayList<Producto> productos, LocalDate fecha, String estado) {
        this.id = id; // asigna id
        this.setIdCliente(idCliente); // asigna cliente validado
        this.setProductos(productos); // asigna lista de productos
        this.setFecha(fecha); // asigna fecha
        this.setEstado(estado); // asigna estado validado
    }

    /**
     * Obtiene la suma de los precios finales de todos los productos del pedido
     * (ciclo simple por la lista, usando el precio final de cada producto)
     */
    @Override
    public Integer getPrecioFinal() {
        Integer precio = 0; // acumulador en cero

        if (productos != null && !productos.isEmpty()) { // si hay items
            for (Producto p : productos) { // recorre cada producto
                if (p == null) { // si viene nulo se salta
                    continue;
                }

                precio += p.getPrecioFinal(); // suma el precio final del producto
            }
        }

        return precio; // total acumulado
    }

    /**
     * Agrega un producto al pedido.
     */
    public void agregarProducto(Producto producto) throws Exception {
        if (producto == null) { // no se puede agregar nada nulo
            throw new Exception("El producto a agregar es nulo");
        }

        productos.add(producto); // lo suma a la lista
    }

    /**
     * Remueve un producto del pedido.
     */
    public void removerProducto(Producto producto) throws Exception {
        if (producto == null || !productos.contains(producto)) { // debe estar en la lista
            throw new Exception("El producto a remover es nulo o no esta en la lista.");
        }

        productos.remove(producto); // lo quita
    }

    /**
     * Remueve un producto del pedido a traves de su ID.
     */
    public void removerProductoId(Integer idProducto) {
        for (Producto p : productos) { // busca por cada item
            if (p == null) { // salta nulos
                continue;
            }

            if (p.getId().equals(idProducto)) { // si coincide el id
                productos.remove(p); // lo quita de la lista
                break; // sale del ciclo
            }
        }
    }
}
