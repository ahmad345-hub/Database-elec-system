/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

/**
 * FXML Controller class
 *
 * @author star
 */
public class LoginController implements Initializable {

    @FXML
    private CheckBox show;
    
    @FXML
    private TextField emailTextField;

    @FXML
    private Button loginBtn;

    @FXML
    private TextField passTextField;

    @FXML
    private PasswordField passwordField;

    @FXML
    void forgotPassword(ActionEvent event) {

    }

    @FXML
    void login(ActionEvent event) {
        
        if(emailTextField.getText().isEmpty() || passwordField.getText().isEmpty()){
            JOptionPane.showMessageDialog(null, "Incorrect Email/Password", "ERROR MESSAGE", JOptionPane.ERROR_MESSAGE);
        }
        else{
            try {
                String query="select \"Email\",\"Password\" from admin where \"Email\"=? and \"Password\"=?";
                Connection conn=DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1,emailTextField.getText());
                stmt.setString(2, passwordField.getText());
                ResultSet rs= stmt.executeQuery();
                
                if(rs.next()){ 
                    // Close the current stage (login window)
                    Stage currentStage = (Stage) loginBtn.getScene().getWindow();
                    currentStage.close();

                     // Load the main application window
                    try {
                        Parent root = FXMLLoader.load(getClass().getResource("/fxml/MainFxml.fxml"));
                        Stage mainStage = new Stage();
                        Scene scene = new Scene(root);
                        mainStage.setTitle("Main Application");
                        mainStage.setScene(scene);
                        mainStage.setMaximized(true);
                        mainStage.show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                else {
                    JOptionPane.showMessageDialog(null, "Incorrect Email/Password", "ERROR MESSAGE", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                Logger.getLogger(LoginController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    @FXML
    void showPassword(ActionEvent event) {
        if(show.isSelected()){
            passTextField.setText(passwordField.getText());
            passwordField.setVisible(false);
            passTextField.setVisible(true);
        }
        else {
            passwordField.setText(passTextField.getText());
            passwordField.setVisible(true);
            passTextField.setVisible(false);
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        
    }    
   
     
}
