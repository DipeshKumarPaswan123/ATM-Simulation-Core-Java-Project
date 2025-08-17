module com.atm.atmsimulation {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.atm.atmsimulation to javafx.fxml;
    exports com.atm.atmsimulation;
}