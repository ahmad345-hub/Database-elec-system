package controller;

import Entities.Person;
import java.io.IOException;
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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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

public class SearchPersonController implements Initializable{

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
    
    ObservableList<Person> personList=FXCollections.observableArrayList();
    private PersonController controller;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    public void setController(PersonController controller) {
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
    
    StringBuilder query = new StringBuilder("SELECT \"ID\" as \"Person ID\", \"First Name\" || ' ' || \"Middle Name\" || ' ' || \"Last Name\" AS \"Name\", \"Phone Number\", \"Email\", \"Gender\", \"Birth Date\", \"Address\" FROM person WHERE 1=1");
    ObservableList<Object> parameters = FXCollections.observableArrayList();  // Holds query parameters to avoid SQL injection

    if (!idTextField.getText().isEmpty()) {
        query.append(" AND \"ID\" = ?");
        parameters.add(Integer.parseInt(idTextField.getText())); // Ensure id is an integer
    }
    if (!fnameTextField.getText().isEmpty()) {
        query.append(" AND \"First Name\" = ?");
        parameters.add(fnameTextField.getText());
    }
    if (!mnameTextField.getText().isEmpty()) {
        query.append(" AND \"Middle Name\" = ?");
        parameters.add(mnameTextField.getText());
    }
    if (!lnameTextField.getText().isEmpty()) {
        query.append(" AND \"Last Name\" = ?");
        parameters.add(lnameTextField.getText());
    }
    if (!addTextField.getText().isEmpty()) {
        query.append(" AND \"Address\" = ?");
        parameters.add(addTextField.getText());
    }
    if (!emailTextField.getText().isEmpty()) {
        query.append(" AND \"Email\" = ?");
        parameters.add(emailTextField.getText());
    }
    if (genderComboBox.getValue() != null) {
        query.append(" AND \"Gender\" = ?");
        parameters.add(genderComboBox.getValue());
    }
    if (bdDatePicker.getValue() != null) {
        query.append(" AND \"Birth Date\" = ?");
        LocalDate localDate=bdDatePicker.getValue();
        String date=localDate.format(formatter2);
        Date birthDate = null;
               try {
                   birthDate = formatter.parse(date);
               } catch (ParseException ex) {
                   Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
               }
        parameters.add(new java.sql.Date(birthDate.getTime())); // Convert LocalDate to java.sql.Date
    }
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query.toString())) {
        
        for (int i = 0; i < parameters.size(); i++) {
            stmt.setObject(i + 1, parameters.get(i));
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            personList.clear();
            while (rs.next()) {
                personList.add(new Person(
                        rs.getInt("Person ID"),
                        rs.getString("Name"),
                        rs.getString("Address"),
                        rs.getInt("Phone Number"),
                        rs.getString("Email"),
                        rs.getString("Gender"),
                        rs.getDate("Birth Date")
                ));
            }
        }

        controller.setItems(personList);
        controller.refreshData();
        stage.close();

    } catch (SQLException | IOException e) {
        JOptionPane.showMessageDialog(null, e.toString());
        Logger.getLogger(SearchPersonController.class.getName()).log(Level.SEVERE, null, e);
    }
}

    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderComboBox.getItems().addAll("F","M");
    }

}
