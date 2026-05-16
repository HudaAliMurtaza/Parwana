module com.parwana {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.web;
    requires org.apache.pdfbox;

    opens com.parwana.reliefsystem to javafx.fxml;
    opens com.parwana.controller to javafx.fxml;
    opens com.parwana.model to javafx.fxml;

    exports com.parwana.reliefsystem;
    exports com.parwana.controller;
    exports com.parwana.model;
    exports com.parwana.db;
    exports com.parwana.db.dao;
    exports com.parwana.db.factory;
    exports com.parwana.exception;
    exports com.parwana.service;
    exports com.parwana.report;
    exports com.parwana.util;
}