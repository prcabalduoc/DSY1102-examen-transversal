module bicicletas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens bicicletas to javafx.graphics;
    opens bicicletas.controller to javafx.fxml;
    opens bicicletas.model to javafx.base;

    exports bicicletas;
    exports bicicletas.model;
    exports bicicletas.controller;
    exports bicicletas.repository;
    exports bicicletas.dao;
    exports bicicletas.conexion;
}
