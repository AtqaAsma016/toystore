//
//module com.example.wonderlandtoystore {
//    // Required for basic JavaFX functionality (Controls and FXML loading)
//    requires javafx.controls;
//    requires javafx.fxml;
//    requires javafx.web;
//    requires javafx.swing;
//
//    // *** CRITICAL FOR DATABASE CONNECTION ***
//    // This imports the standard Java SQL package (JDBC)
//    requires java.sql;
//
//    // Required third-party libraries
//    requires org.controlsfx.controls;
//    requires com.dlsc.formsfx;
//    requires org.kordamp.ikonli.javafx;
//    requires org.kordamp.bootstrapfx.core;
//    requires eu.hansolo.tilesfx;
//
//    // Opens the main package and controller package to the JavaFX runtime (for FXML)
//    opens com.example.wonderlandtoystore to javafx.fxml;
//    opens com.example.wonderlandtoystore.controllers to javafx.fxml;
//
//    // Exports the main package and utility packages for application use
//    exports com.example.wonderlandtoystore;
//    exports com.example.wonderlandtoystore.controllers;
//    exports com.example.wonderlandtoystore.utils;
//    exports com.example.wonderlandtoystore.models;
//    exports com.example.wonderlandtoystore.dao;
//    exports com.example.wonderlandtoystore.services;
//}

module com.example.wonderlandtoystore {
    // JavaFX Requirements
    requires javafx.controls;
    requires javafx.fxml;

    // Database Requirements
    requires java.sql;
   // requires com.mysql.connector.j;
    requires com.zaxxer.hikari;
    //requires com.mysql.cj.jdbc;

    // Security Requirements - FIXED
    requires bcrypt;  // This is the correct module name for at.favre.lib.bcrypt

    // Logging Requirements
    requires org.slf4j;

    // Open packages to JavaFX for FXML reflection
    opens com.example.wonderlandtoystore to javafx.fxml;
    opens com.example.wonderlandtoystore.controllers to javafx.fxml;
    opens com.example.wonderlandtoystore.models to javafx.base;

    // Export packages
    exports com.example.wonderlandtoystore;
    exports com.example.wonderlandtoystore.controllers;
    exports com.example.wonderlandtoystore.utils;
    exports com.example.wonderlandtoystore.models;
    exports com.example.wonderlandtoystore.dao;
    exports com.example.wonderlandtoystore.services;
}