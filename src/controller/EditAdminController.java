package controller;

import Entities.Admin;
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

public class EditAdminController implements Initializable{

    @FXML
    private Button cancelBtn;

    @FXML
    private Button editBtn;

    @FXML
    private TextField emailTextField;

    @FXML
    private TextField fnameTextField;

    @FXML
    private TextField idTextField;

    @FXML
    private TextField lnameTextField;

    @FXML
    private TextField mnameTextField;

    @FXML
    private TextField passwordTextField;

    @FXML
    private TextField phoneTextField;

    @FXML
    private ComboBox<String> roleComboBox;
    
    private Admin admin;
    private AdminController controller = null;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        roleComboBox.getItems().addAll("Super Admin","Manager");
    }
    public void setController(AdminController controller){
        this.controller = controller;
    }
    public void setAdmin(Admin admin){
        this.admin=admin;
        populateFields();
    }
    private void populateFields(){
        int id=admin.getId();
        String email=admin.getEmail();
        String password=admin.getPassword();
        int phone=admin.getPhoneNumber();
        String role=admin.getRole();
        String name=admin.getName();
        String []names=name.split(" ");
        
        emailTextField.setText(email);
        fnameTextField.setText(names[0]);
        mnameTextField.setText(names[1]);
        lnameTextField.setText(names[2]);
        passwordTextField.setText(password);
        roleComboBox.setValue(role);
        idTextField.setText(""+id);
        phoneTextField.setText(""+phone);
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
        String query="update admin set  \"First Name\"=?, \"Middle Name\"=?, \"Last Name\"=?, \"Password\"=?, \"Email\"=?, \"Phone Number\"=?, \"Role\"=? where \"Admin ID\"=?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            conn.setAutoCommit(false);
            if(idTextField.getText().isEmpty() || fnameTextField.getText().isEmpty() || mnameTextField.getText().isEmpty() || lnameTextField.getText().isEmpty() || passwordTextField.getText().isEmpty() || emailTextField.getText().isEmpty() || phoneTextField.getText().isEmpty() || roleComboBox.getValue().isEmpty() ){
                JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
                stage.close();
            }
            else {
            int id=Integer.parseInt(idTextField.getText());
            String fname=fnameTextField.getText();
            String mname=mnameTextField.getText();
            String lname=lnameTextField.getText();
            String password=passwordTextField.getText();
            String email=emailTextField.getText();
            int phone=Integer.parseInt(phoneTextField.getText());
            String role=roleComboBox.getValue();                 
            stmt.setString(1, fname);   
            stmt.setString(2, mname);
            stmt.setString(3, lname);
            stmt.setString(4, password);        
            stmt.setString(5, email);           
            stmt.setInt(6, phone);           
            stmt.setString(7, role);            
            stmt.setInt(8, id);
            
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

}
