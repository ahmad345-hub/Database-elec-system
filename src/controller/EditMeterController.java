/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import Entities.Meter;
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

public class EditMeterController implements Initializable{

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
    private MeterController controller = null;
    
    private Meter meter;

    public void setController(MeterController controller){
        this.controller = controller;
    }

    public void setMeter(Meter meter) {
        this.meter = meter;
        populateFields();
    }
    
    private void populateFields(){
        int id=meter.getId();
        String type=meter.getType();
        double prev=meter.getPrev();
        double curr=meter.getCurr();
        String status=meter.getStatus();
        int subID=meter.getSubID();
        
        idTextField.setText(""+id);
        idTextField.setEditable(false);
        typeComboBox.setValue(type);
        prevTextField.setText(""+prev);
        currTextField.setText(""+curr);
        statusTextField.setText(status);
        subIDComboBox.setValue(subID);
    }
    @FXML
    void cancel(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void submit(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        String query="update meters set  \"Meter Type\"=?, \"Previous Meter Reading\"=?, \"Current Meter Reading\"=?, \"Status\"=?, \"Subscription ID\"=? where \"Meter ID\"=?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            conn.setAutoCommit(false);
            if (idTextField.getText().isEmpty() || currTextField.getText().isEmpty() || 
                subIDComboBox.getValue() == null || prevTextField.getText().isEmpty() || 
                statusTextField.getText().isEmpty() || typeComboBox.getValue() == null){
                JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
                stage.close();
            }
            else {
            
            int id = Integer.parseInt(idTextField.getText());
            double prev = Double.parseDouble(prevTextField.getText());
            double curr = Double.parseDouble(currTextField.getText());
            String type=typeComboBox.getValue();
            String status=statusTextField.getText();
            int subID=subIDComboBox.getValue();
           
            stmt.setString(1, type);
            stmt.setDouble(2, prev);
            stmt.setDouble(3, curr);
            stmt.setString(4,status);
            stmt.setInt(5, subID);
            stmt.setInt(6, id);
            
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
  
    // Open a single database connection
    try (Connection conn = DatabaseConnection.getConnection()) {
        
        // Fetch "Subscription ID" from "subscription" table
        String query1 = "SELECT \"Subscription ID\" FROM subscription";
        try (PreparedStatement stmt1 = conn.prepareStatement(query1);
             ResultSet rs1 = stmt1.executeQuery()) {
            while (rs1.next()) {
                subIDListFromSub.add(rs1.getInt("Subscription ID"));
            }
        }

        // Fetch "Subscription ID" from "meters" table
        String query2 = "SELECT \"Subscription ID\" FROM meters";
        try (PreparedStatement stmt2 = conn.prepareStatement(query2);
             ResultSet rs2 = stmt2.executeQuery()) {
            while (rs2.next()) {
                subIDListFromMeter.add(rs2.getInt("Subscription ID"));
            }
        }

    } catch (SQLException ex) {
        Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        JOptionPane.showMessageDialog(null, "Database error occurred: " + ex.getMessage());
        return;  // Stop further execution if there's a database error
    }

    // Populate `subIDList` with items in `subIDListFromSub` not present in `subIDListFromMeter`
    for (Integer id : subIDListFromSub) {
        if (!subIDListFromMeter.contains(id)) {
            subIDList.add(id);
        }
    }

    // Set items in `subIDComboBox`
    subIDComboBox.setItems(subIDList);   

    // Clear and set items in `typeComboBox`
    typeComboBox.getItems().clear();
    typeComboBox.getItems().addAll("Digital", "Analog");
}


}