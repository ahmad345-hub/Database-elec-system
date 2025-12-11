package controller;

import Entities.Person;
import Entities.Subscription;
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

public class SearchSubscriptionController implements Initializable {


    @FXML
    private TextField idTextField;

    @FXML
    private TextField locTextField;

    @FXML
    private ComboBox<Integer> personIDComboBox;

    @FXML
    private DatePicker regDatePicker;

    @FXML
    private TextField subStatusTextField;

    @FXML
    private ComboBox<Integer> tariffIDComboBox;
    
    ObservableList<Integer> personIDList=FXCollections.observableArrayList();
    ObservableList<Integer> tariffIDList=FXCollections.observableArrayList();
    ObservableList<Subscription> subscriptionList=FXCollections.observableArrayList();
    private SubscriptionController controller;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    public void setController(SubscriptionController controller) {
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
    
    StringBuilder query = new StringBuilder("SELECT * FROM subscription WHERE 1=1");
    ObservableList<Object> parameters = FXCollections.observableArrayList();  // Holds query parameters to avoid SQL injection

    if (!idTextField.getText().isEmpty()) {
        query.append(" AND \"Subscription ID\" = ?");
        parameters.add(Integer.parseInt(idTextField.getText())); // Ensure id is an integer
    }
    if (!subStatusTextField.getText().isEmpty()) {
        query.append(" AND \"Subscription Status\" = ?");
        parameters.add(subStatusTextField.getText());
    }
    if (!locTextField.getText().isEmpty()) {
        query.append(" AND \"Location\" = ?");
        parameters.add(locTextField.getText());
    }
    if (personIDComboBox.getValue() != null) {
        query.append(" AND \"Person ID\" = ?");
        parameters.add(personIDComboBox.getValue());
    }
    if (tariffIDComboBox.getValue() != null) {
        query.append(" AND \"Tariff ID\" = ?");
        parameters.add(tariffIDComboBox.getValue());
    }
    if (regDatePicker.getValue() != null) {
        query.append(" AND \"Registration Date\" = ?");
        LocalDate localDate=regDatePicker.getValue();
        String date=localDate.format(formatter2);
        Date regDate = null;
               try {
                   regDate = formatter.parse(date);
               } catch (ParseException ex) {
                   Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
               }
        parameters.add(new java.sql.Date(regDate.getTime())); // Convert LocalDate to java.sql.Date
    }
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query.toString())) {
        
        for (int i = 0; i < parameters.size(); i++) {
            stmt.setObject(i + 1, parameters.get(i));
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            subscriptionList.clear();
            while (rs.next()) {
                subscriptionList.add(new Subscription(
                        rs.getInt("Subscription ID"),
                        rs.getDate("Registration Date"),
                        rs.getString("Subscription Status"),
                        rs.getString("Location"),
                        rs.getInt("Person ID"),
                        rs.getInt("Tariff ID")
                ));
            }
        }

        controller.setItems(subscriptionList);
        controller.refreshData();
        stage.close();

    } catch (SQLException | IOException e) {
        JOptionPane.showMessageDialog(null, e.toString());
        Logger.getLogger(SearchPersonController.class.getName()).log(Level.SEVERE, null, e);
    }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String query1="select \"Tariff ID\"  from tariffs";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query1);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                tariffIDList.add(rs.getInt("Tariff ID"));
            }
            tariffIDComboBox.setItems(tariffIDList);
            
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        String query2="select \"ID\"  from person";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query2);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                personIDList.add(rs.getInt("ID"));
            }
            personIDComboBox.setItems(personIDList);
           
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
