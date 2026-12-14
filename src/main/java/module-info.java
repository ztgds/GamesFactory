module cl.duoc.gamesfactoryfx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires jdk.jsobject;
    requires java.sql;
    requires java.desktop;

    // requires net.synedra.validatorfx;
    // requires org.kordamp.ikonli.javafx;
    // requires eu.hansolo.tilesfx;

    exports cl.duoc.gamesfactoryfx.model;
    opens cl.duoc.gamesfactoryfx.model to javafx.base;

    exports cl.duoc.gamesfactoryfx.application;
    opens cl.duoc.gamesfactoryfx.application to javafx.fxml;

    exports cl.duoc.gamesfactoryfx.controller;
    opens cl.duoc.gamesfactoryfx.controller to javafx.fxml;

    exports cl.duoc.gamesfactoryfx.model.compras;
    opens cl.duoc.gamesfactoryfx.model.compras to javafx.base;
    exports cl.duoc.gamesfactoryfx.model.productos;
    opens cl.duoc.gamesfactoryfx.model.productos to javafx.base;
    exports cl.duoc.gamesfactoryfx.model.clientes;
    opens cl.duoc.gamesfactoryfx.model.clientes to javafx.base;
    exports cl.duoc.gamesfactoryfx.dao.clientes;
    opens cl.duoc.gamesfactoryfx.dao.clientes to javafx.fxml;
    exports cl.duoc.gamesfactoryfx.dao.compras;
    opens cl.duoc.gamesfactoryfx.dao.compras to javafx.fxml;
    exports cl.duoc.gamesfactoryfx.dao.productos;
    opens cl.duoc.gamesfactoryfx.dao.productos to javafx.fxml;
    exports cl.duoc.gamesfactoryfx.dao;
    opens cl.duoc.gamesfactoryfx.dao to javafx.fxml;
}
