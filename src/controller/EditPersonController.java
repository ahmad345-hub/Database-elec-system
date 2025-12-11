package controller;

import Entities.Person;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.scene.Node;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;
public class EditPersonController implements Initializable {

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


    private PersonController controller = null;
    private Person person;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    public void setPerson(Person person){
        this.person=person;
        populateFields();
    }
    public void setController(PersonController controller){
        this.controller = controller;
    }
    
    private void populateFields(){
        int id=person.getId();
        String email=person.getEmail();
        String gender=person.getGender();
        int phone=person.getPhone();
        String address=person.getAddress();
        String name=person.getName();
        Date birthDate=person.getBirthDate();
        String []names=name.split(" ");
        emailTextField.setText(email);
        fnameTextField.setText(names[0]);
        mnameTextField.setText(names[1]);
        lnameTextField.setText(names[2]);
        addTextField.setText(address);
        genderComboBox.setValue(gender);
        String date=formatter.format(birthDate);
        LocalDate localDate = LocalDate.parse(date,formatter2);
        bdDatePicker.setValue(localDate);
        idTextField.setText(""+id);
        phoneTextField.setText(""+phone);
        idTextField.setEditable(false);
    }
    
    @FXML
    void cancel(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void submit(ActionEvent event) {
           Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    String query = "UPDATE person SET \"First Name\"=?, \"Middle Name\"=?, \"Last Name\"=?,\"Address\"=?, \"Phone Number\"=?, \"Email\"=?, \"Gender\"=?,\"Birth Date\"=? WHERE \"ID\"=?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {
        
       // conn.setAutoCommit(false);
        
        if (idTextField.getText().isEmpty() || fnameTextField.getText().isEmpty() ||
            mnameTextField.getText().isEmpty() || lnameTextField.getText().isEmpty() ||
            addTextField.getText().isEmpty() || emailTextField.getText().isEmpty() ||
            phoneTextField.getText().isEmpty() || genderComboBox.getValue() == null ||
            bdDatePicker.getValue() == null) {
            
            JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
            stage.close();
            return;
        }

        int id = Integer.parseInt(idTextField.getText());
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
        
        stmt.setString(1, fname);
        stmt.setString(2, mname);
        stmt.setString(3, lname);
        stmt.setString(4, address);
        stmt.setInt(5, phone);
        stmt.setString(6, email);
        stmt.setString(7, gender);
        stmt.setDate(8,new java.sql.Date(birthDate.getTime()));
        stmt.setInt(9, id);
        
        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected > 0) {
            try{
                controller.refreshData();
            } catch(Exception ex){
                
            }
            stage.close();
        }
        
        
    } catch (SQLException e) {
        e.printStackTrace(); // Log or show an error dialog
        JOptionPane.showMessageDialog(null, "Error occurred while updating the record: " + e.getMessage());
    }
    }


    @Override
    public void initialize(URL location, ResourceBundle resources) {
       genderComboBox.getItems().addAll("F","M");
    }

}
