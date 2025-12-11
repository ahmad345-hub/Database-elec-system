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
public class AddNewAdminController implements Initializable {
    
    @FXML
    private TextField emailTextField;
    
    @FXML
    private TextField idTextField;
    
    @FXML
    private TextField fnameTextField;
   
    @FXML
    private TextField lnameTextField;

    @FXML
    private TextField passwordTextField;

    @FXML
    private TextField phoneTextField;

    @FXML
    private ComboBox<String> roleComboBox;
    
    @FXML
    private TextField mnameTextField;
   
    private Refreshable refreshable;
    
    public void setRefreshable(Refreshable refreshable){
        this.refreshable=refreshable;
    }
    
    @FXML
    public void initialize(URL location, ResourceBundle resources) {
        
        roleComboBox.setValue("Super Admin");
        roleComboBox.getItems().addAll("Super Admin","Manager");
    }
    
    @FXML
    public void submitButtonPressed(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        String sql = "INSERT INTO admin VALUES (?, ?, ?, ?, ?, ?,?,?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            conn.setAutoCommit(false);
            if(idTextField.getText().isEmpty() || fnameTextField.getText().isEmpty() || mnameTextField.getText().isEmpty() || lnameTextField.getText().isEmpty() || passwordTextField.getText().isEmpty() || emailTextField.getText().isEmpty() || phoneTextField.getText().isEmpty() || roleComboBox.getValue().isEmpty() ){
                JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
                stage.close();
            }
            else {
            int id=Integer.parseInt(idTextField.getText());
            String check="select 1 from admin where \"Admin ID\"=? limit 1";
            PreparedStatement checkStmt = conn.prepareStatement(check);
            checkStmt.setInt(1,id);
            ResultSet resultset = checkStmt.executeQuery();
            if(resultset.next()){
                JOptionPane.showMessageDialog(null,"Admin ID "+id+" already exists", "Duplicate Key Error",JOptionPane.ERROR_MESSAGE);
                stage.close();
                return;
            }
            String fname=fnameTextField.getText();
            String mname=mnameTextField.getText();
            String lname=lnameTextField.getText();
            String password=passwordTextField.getText();
            String email=emailTextField.getText();
            int phone=Integer.parseInt(phoneTextField.getText());
            String role=roleComboBox.getValue();
            stmt.setInt(1, id);                 
            stmt.setString(2, fname);   
            stmt.setString(3, mname);
            stmt.setString(4, lname);
            stmt.setString(5, password);        
            stmt.setString(6, email);           
            stmt.setInt(7, phone);           
            stmt.setString(8, role);            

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
    public void cancelButtonPressed(ActionEvent event) throws IOException {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
   
}