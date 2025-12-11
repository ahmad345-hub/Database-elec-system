package controller;

import Entities.Meter;
import Entities.Tariff;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class SearchMeterController implements Initializable {

    @FXML
    private TextField currTextField;

    @FXML
    private TextField idTextField;

    @FXML
    private TextField prevTextField;

    @FXML
    private TextField statusTextField;

    @FXML
    private ComboBox<Integer> subIDComboBox;

    @FXML
    private ComboBox<String> typeComboBox;
    
    ObservableList<Integer> subIDListFromSub=FXCollections.observableArrayList();
    ObservableList<Integer> subIDListFromMeter=FXCollections.observableArrayList();
    ObservableList<Integer> subIDList=FXCollections.observableArrayList();
    ObservableList<Meter> meterList=FXCollections.observableArrayList();
    private MeterController controller;

    public void setController(MeterController controller) {
        this.controller = controller;
    }
    @FXML
    void cancel(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void submit(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    
    StringBuilder query = new StringBuilder("SELECT *  FROM meters WHERE 1=1");
    ObservableList<Object> parameters = FXCollections.observableArrayList();  // Holds query parameters to avoid SQL injection

    if (!idTextField.getText().isEmpty()) {
        query.append(" AND \"Meter ID\" = ?");
        parameters.add(Integer.parseInt(idTextField.getText())); // Ensure id is an integer
    }
    if (!statusTextField.getText().isEmpty()) {
        query.append(" AND \"Status\" = ?");
        parameters.add(statusTextField.getText());
    }
    if (typeComboBox.getValue() != null) {
        query.append(" AND \"Meter Type\" = ?");
        parameters.add(typeComboBox.getValue());
    }
    if (!prevTextField.getText().isEmpty()) {
        query.append(" AND \"Previous Meter Reading\" = ?");
        parameters.add(Double.parseDouble(prevTextField.getText()));
    }
    if (!currTextField.getText().isEmpty()) {
        query.append(" AND \"Current Meter Reading\" = ?");
        parameters.add(Double.parseDouble(currTextField.getText()));
    }
    if (subIDComboBox.getValue() != null) {
        query.append(" AND \"Subscription ID\" = ?");
        parameters.add(subIDComboBox.getValue());
    }
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query.toString())) {
        
        for (int i = 0; i < parameters.size(); i++) {
            stmt.setObject(i + 1, parameters.get(i));
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            meterList.clear();
            while (rs.next()) {
                meterList.add(new Meter(
                        rs.getInt("Meter ID"),
                        rs.getString("Meter Type"),
                        rs.getDouble("Previous Meter Reading"),
                        rs.getDouble("Current Meter Reading"),
                        rs.getString("Status"),
                        rs.getInt("Subscription ID")
                ));
            }
        }
        controller.setItems(meterList);
        controller.refreshData();
        stage.close();

    } catch (SQLException | IOException e) {
        JOptionPane.showMessageDialog(null, e.toString());
        Logger.getLogger(SearchMeterController.class.getName()).log(Level.SEVERE, null, e);
    }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
       String query1="select \"Subscription ID\"  from subscription";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query1);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                subIDListFromSub.add(rs.getInt("Subscription ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        String query2="select \"Subscription ID\"  from meters";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query2);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                subIDListFromMeter.add(rs.getInt("Subscription ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        for (int i=0 ; i<subIDListFromSub.size() ; i++){
            if(!subIDListFromMeter.contains(subIDListFromSub.get(i)))
                subIDList.add(subIDListFromSub.get(i));
        }
        subIDComboBox.setItems(subIDList);
        typeComboBox.getItems().addAll("Digital","Analog");
    }

}
