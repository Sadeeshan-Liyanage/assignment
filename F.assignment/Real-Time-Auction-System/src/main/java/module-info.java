module org.example.realtimeauctionsystem {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.realtimeauctionsystem to javafx.fxml;
    exports org.example.realtimeauctionsystem;
}