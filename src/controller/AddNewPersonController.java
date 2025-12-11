package controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class AddNewPersonController implements Initializable{

    @FXML
    private TextField addTextField;

    @FXML
    private DatePicker bdDatePicker;

    @FXML
    private TextField emailTextField;

    @FXML
    private TextField fnameTextField;

    @FXML
    private ComboBox<String> genderComboBox;

    @FXML
    private TextField idTextField;

    @FXML
    private TextField lnameTextField;

    @FXML
    private TextField mnameTextField;

    @FXML
    private TextField phoneTextField;
    
    private Refreshable refreshable;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    public void setRefreshable(Refreshable refreshable){
        this.refreshable=refreshable;
    }
    
    @FXML
    void cancel(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void submit(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        String sql = "INSERT INTO person VALUES (?, ?, ?, ?, ?, ?,?,?,?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            if (idTextField.getText().isEmpty() || fnameTextField.getText().isEmpty() ||
            mnameTextField.getText().isEmpty() || lnameTextField.getText().isEmpty() ||
            addTextField.getText().isEmpty() || emailTextField.getText().isEmpty() ||
            phoneTextField.getText().isEmpty() || genderComboBox.getValue() == null ||
            bdDatePicker.getValue() == null) {
                JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
                stage.close();
            }
            else {
            int id = Integer.parseInt(idTextField.getText());
            String check="select 1 from person where \"Person ID\"=? limit 1";
            PreparedStatement checkStmt = conn.prepareStatement(check);
            checkStmt.setInt(1,id);
            ResultSet resultset = checkStmt.executeQuery();
            if(resultset.next()){
                JOptionPane.showMessageDialog(null,"Person ID "+id+" already exists", "Duplicate Key Error",JOptionPane.ERROR_MESSAGE);
                stage.close();
                return;
            }
            String fname = fnameTextField.getText();
            String mname = mnameTextField.getText();
            String lname = lnameTextField.getText();
            String address = addTextField.getText();
            String email = emailTextField.getText();
            int phone = Integer.parseInt(phoneTextField.getText());
            String gender = genderComboBox.getValue();
            LocalDate localDate = bdDatePicker.getValue();
            String date=localDate.format(formatter2);
            Date birthDate = null;
                  try {
                     birthDate = formatter.parse(date);
                  } catch (ParseException ex) {
                      Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
                  }
            stmt.setInt(1, id);                 
            stmt.setString(2, fname);   
            stmt.setString(3, mname);
            stmt.setString(4, lname);
            stmt.setInt(5, phone);        
            stmt.setString(6, email);           
            stmt.setString(7, gender);           
            stmt.setDate(8, new java.sql.Date(birthDate.getTime()));            
            stmt.setString(9,address);
           int rowsInserted = stmt.executeUpdate();
           if (rowsInserted > 0) {
               if(refreshable != null)
                   refreshable.refreshTable();
               stage.close();
           }
           
        
            }
       } catch (SQLException e) {
           JOptionPane.showMessageDialog(null,e.toString());
    }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderComboBox.setValue("F");
        genderComboBox.getItems().addAll("F","M");
    }

}
