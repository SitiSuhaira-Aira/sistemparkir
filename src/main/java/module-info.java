module com.mycompany.sistemparkir {
    requires javafx.controls;
    requires javafx.fxml;
    
    
    opens com.mycompany.sistemparkir to javafx.fxml;
    

    exports com.mycompany.sistemparkir;
}