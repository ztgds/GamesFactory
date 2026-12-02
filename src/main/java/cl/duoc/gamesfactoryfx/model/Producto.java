package cl.duoc.gamesfactoryfx.model;

public class Consola {

    private Integer precioBase;
    private String modelo;
    private String nombre;
    private final String SKU;


    public Consola(String SKU, Integer precioBase, String modelo, String nombre) {
        this.SKU = SKU;
        this.precioBase = precioBase;
        this.modelo = modelo;
        this.nombre = nombre;
    }

    public Integer getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(Integer precioBase) {
        this.precioBase = precioBase;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSKU() {
        return SKU;
    }
}
