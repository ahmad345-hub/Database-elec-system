/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.io.IOException;
import java.net.URL;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import utils.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javax.swing.JOptionPane;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.Node;


public class AddNewTariffController implements Initializable {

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
    
    private Refreshable refreshable;
    public void setRefreshable(Refreshable refreshable) {
    this.refreshable = refreshable;
    }
    @FXML
@Override
    public void initialize(URL url, ResourceBundle rb) {
        connectiontypeComboBox.setValue("Residential");
        connectiontypeComboBox.getItems().addAll("Residential", "Commercial","Industrial" );

    } 
     @FXML
    void submitButtonPressed(ActionEvent event) {
        
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            String sql = "INSERT INTO tariffs VALUES (?, ?, ?)";
            try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            conn.setAutoCommit(false);
            if (idTextField.getText().isEmpty() || rateTextField.getText().isEmpty() || connectiontypeComboBox.getValue().isEmpty()) {
            JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
            stage.close();}
             else{
            int id = Integer.parseInt(idTextField.getText());
            String check="select 1 from tariffs where \"Tariff ID\"=? limit 1";
            PreparedStatement checkStmt = conn.prepareStatement(check);
            checkStmt.setInt(1,id);
            ResultSet resultset = checkStmt.executeQuery();
            if(resultset.next()){
                JOptionPane.showMessageDialog(null,"Tariff ID "+id+" already exists", "Duplicate Key Error",JOptionPane.ERROR_MESSAGE);
                stage.close();
                return;
            }
            double rate = Double.parseDouble(rateTextField.getText());
            String connectiontype=connectiontypeComboBox.getValue();
            stmt.setInt(1, id);
            stmt.setDouble(2, rate);
            stmt.setString(3, connectiontype);
            
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
            if(refreshable != null)
                refreshable.refreshTable();
            stage.close();
        }
        conn.commit();
        conn.close();
        
            }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null,e.toString());
    }
   
    }
    @FXML
    void cancelButtonPressed(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    
       
    
}
