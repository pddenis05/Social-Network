module ro.ubbcluj.map.socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens domain to javafx.base, javafx.fxml;
    opens ui to javafx.graphics, javafx.fxml;
    opens controller to javafx.fxml;

    exports domain;
    exports service;
    exports repository;
    exports exceptions;
    exports validation;
    exports utils.paging;
    exports ui;
    exports utils.observer;
}