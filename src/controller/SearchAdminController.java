package controller;

import Entities.Admin;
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

public class SearchAdminController implements Initializable{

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
    
    ObservableList<Admin> adminList=FXCollections.observableArrayList();
    private AdminController controller;

    public void setController(AdminController controller) {
        this.controller = controller;
    }
    
    @FXML
    void cancelButtonPressed(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    
    @FXML
    void submitButtonPressed(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        
        boolean flag=false;
    String id=idTextField.getText();
    String fname=fnameTextField.getText();
    String mname=mnameTextField.getText();
    String lname=lnameTextField.getText();
    String password=passwordTextField.getText();
    String email=emailTextField.getText();
    String role=roleComboBox.getValue();
    
    String query="select \"Admin ID\",\"First Name\"|| ' '|| \"Middle Name\"|| ' ' || \"Last Name\" as \"Name\",\"Password\",\"Email\",\"Phone Number\",\"Role\" from admin where ";
    if(!id.isEmpty()) {
        query+="\"Admin ID\" ="+"\'"+id+"\'";
        flag=true;
    }
    if(!fname.isEmpty()){
        if(flag) query+=" and ";
        query+="\"First Name\" ="+"\'"+fname+"\'";
        flag=true;
    }
    if(!mname.isEmpty()) {
        if(flag) query+=" and ";
        query+="\"Middle Name\" ="+"\'"+mname+"\'";
        flag=true;
    }
    if(!lname.isEmpty()) {
        if(flag) query+=" and ";
        query+="\"Last Name\" ="+"\'"+lname+"\'";
        flag=true;
    }
    if(!password.isEmpty()){
        if(flag) query+=" and ";
        query+="\"Password\" ="+"\'"+password+"\'";
        flag=true;
    }
    if(!email.isEmpty()){
        if(flag) query+=" and ";
        query+="\"Email\" ="+"\'"+email+"\'";
        flag=true;
    }
    if(role!=null && !role.isEmpty()){
        if(flag) query+=" and ";
        query+="\"Role\" ="+"\'"+role+"\'";
    }
    query+=";";
    
    try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            conn.setAutoCommit(false);
            ResultSet rs=stmt.executeQuery();
            adminList.clear();   
            while(rs.next()){
                adminList.add(new Admin(
                        rs.getInt("Admin ID"),
                        rs.getString("Name"),
                        rs.getString("Password"),
                        rs.getString("Email"),
                        rs.getInt("Phone Number"),
                        rs.getString("Role")
                ));
            }
        
        conn.commit();
        conn.close();
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null,e.toString());
            }
        try {
            controller.setItems(adminList);
            controller.refreshData();
            stage.close();
        } catch (IOException ex) {
            Logger.getLogger(SearchAdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        
        roleComboBox.getItems().addAll("Super Admin","Manager");
    }
}
