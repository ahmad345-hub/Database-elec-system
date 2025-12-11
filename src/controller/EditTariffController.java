package controller;

import Entities.Tariff;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class EditTariffController implements Initializable{

    @FXML
    private Button addBtn;

    @FXML
    private Button cancelBtn;

    @FXML
    private ComboBox<String> connectiontypeComboBox;

    @FXML
    private TextField idTextField;

    @FXML
    private TextField rateTextField;
    
    private TariffController controller = null;
    private Tariff tariff=null;

    public void setTariff(Tariff tariff) {
        this.tariff = tariff;
        populateFields();
    }

    public void setController(TariffController controller) {
        this.controller = controller;
    }
    
    private void populateFields(){
        int id=tariff.getId();
        double rate=tariff.getRate();
        String connType=tariff.getConnectionType();
        
        idTextField.setText(""+id);
        rateTextField.setText(""+rate);
        connectiontypeComboBox.setValue(connType);
        idTextField.setEditable(false);
    }
    @FXML
    void cancelButtonPressed(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void submitButtonPressed(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        String query="update tariffs set  \"Rate\"=?, \"Connection Type\"=? where \"Tariff ID\"=?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            conn.setAutoCommit(false);
            if(idTextField.getText().isEmpty() || rateTextField.getText().isEmpty() || connectiontypeComboBox.getValue().isEmpty() ){
                JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
                stage.close();
            }
            else {
            int id=Integer.parseInt(idTextField.getText());
            double rate=Double.parseDouble(rateTextField.getText());
            String connType=connectiontypeComboBox.getValue();                 
            stmt.setDouble(1, rate);   
            stmt.setString(2, connType);
            stmt.setInt(3, id);
            
        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected > 0) {
            try{
                controller.refreshData();
            } catch(Exception ex){
                
            }
            stage.close();
        }
        conn.commit();
        conn.close();
        
            }
    } catch (SQLException e) {
    }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
       connectiontypeComboBox.getItems().addAll("Residential", "Commercial","Industrial" );
    }

}
