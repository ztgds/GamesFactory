module cl.duoc.gamesfactoryfx { // el nombre de la app y que piezas necesita
    requires javafx.controls; // los botones, tablas y demas de la pantalla
    requires javafx.fxml; // para leer los archivos FXML de las vistas
    requires javafx.web; // el visor web de JavaFX
    requires jdk.jsobject; // para hablar JavaScript si hiciera falta
    requires java.sql; // las consultas a la base de datos
    requires java.desktop; // utilidades del escritorio

    // requires net.synedra.validatorfx; // validadores (de momento no se usa)
    // requires org.kordamp.ikonli.javafx; // iconos (de momento no se usa)
    // requires eu.hansolo.tilesfx; // tarjetas de datos (de momento no se usa)

    exports cl.duoc.gamesfactoryfx.model; // que la app puede ver los modelos
    opens cl.duoc.gamesfactoryfx.model to javafx.base; // que JavaFX pueda leerlos desde FXML

    exports cl.duoc.gamesfactoryfx.application; // el arranque de la app
    opens cl.duoc.gamesfactoryfx.application to javafx.fxml;

    exports cl.duoc.gamesfactoryfx.controller; // los controladores de cada vista
    opens cl.duoc.gamesfactoryfx.controller to javafx.fxml;

    exports cl.duoc.gamesfactoryfx.model.compras; // los modelos de pedidos
    opens cl.duoc.gamesfactoryfx.model.compras to javafx.base;
    exports cl.duoc.gamesfactoryfx.model.productos; // los modelos de productos
    opens cl.duoc.gamesfactoryfx.model.productos to javafx.base;
    exports cl.duoc.gamesfactoryfx.model.clientes; // los modelos de clientes
    opens cl.duoc.gamesfactoryfx.model.clientes to javafx.base;
    exports cl.duoc.gamesfactoryfx.dao.clientes; // los DAO de clientes
    opens cl.duoc.gamesfactoryfx.dao.clientes to javafx.fxml;
    exports cl.duoc.gamesfactoryfx.dao.compras; // los DAO de pedidos
    opens cl.duoc.gamesfactoryfx.dao.compras to javafx.fxml;
    exports cl.duoc.gamesfactoryfx.dao.productos; // los DAO de productos
    opens cl.duoc.gamesfactoryfx.dao.productos to javafx.fxml;
    exports cl.duoc.gamesfactoryfx.dao; // las interfaces de DAO
    opens cl.duoc.gamesfactoryfx.dao to javafx.fxml;
}
