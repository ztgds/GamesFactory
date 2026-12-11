package cl.duoc.gamesfactoryfx.common;

public final class ProductoConstants {
    /**
     * Descuento calculable como porcentaje si el producto es usado.
     */
    public static final Double DESCUENTO_USADO = 0.40; // un usado sale a 40% del precio

    /**
     * Aumento calculable como porcentaje si el producto pertenece a una edicion especial
     */
    public static final Double AUMENTO_EDICION_ESPECIAL = 1.70; // edicion especial sale 70% mas caro

    // Estos son los numeros que la base guarda para saber de que tipo es cada producto
    public static final int ID_TIPO_CONSOLA = 1;
    public static final int ID_TIPO_JUEGO = 2;
    public static final int ID_TIPO_ACCESORIO = 3;
}
