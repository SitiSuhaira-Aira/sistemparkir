module com.mycompany.sistemparkir {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    
    
    opens com.mycompany.sistemparkir to javafx.fxml;
    opens com.mycompany.sistemparkir.controller to javafx.fxml;


    exports com.mycompany.sistemparkir;
}