package controller;

import Entities.Meter;
import Entities.Payment;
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
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class SearchPaymentController implements Initializable{

    @FXML
    private ComboBox<Integer> billIDComboBox;

    @FXML
    private TextField idTextField;

    @FXML
    private ComboBox<String> methodComboBox;

    @FXML
    private TextField paidAmountTextField;

    @FXML
    private DatePicker payDatePicker;
    
    ObservableList<Integer> billIDList=FXCollections.observableArrayList();
    ObservableList<Payment> paymentList=FXCollections.observableArrayList();
    private PaymentController controller;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    public void setController(PaymentController controller) {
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
    
    StringBuilder query = new StringBuilder("SELECT *  FROM payment WHERE 1=1");
    ObservableList<Object> parameters = FXCollections.observableArrayList();  // Holds query parameters to avoid SQL injection

    if (!idTextField.getText().isEmpty()) {
        query.append(" AND \"Payment ID\" = ?");
        parameters.add(Integer.parseInt(idTextField.getText())); // Ensure id is an integer
    }
    if (methodComboBox.getValue() != null) {
        query.append(" AND \"Payment Method\" = ?");
        parameters.add(methodComboBox.getValue());
    }
    if (!paidAmountTextField.getText().isEmpty()) {
        query.append(" AND \"Paid Amount\" = ?");
        parameters.add(Double.parseDouble(paidAmountTextField.getText()));
    }
    if (payDatePicker.getValue() != null) {
        query.append(" AND \"Payment Date\" = ?");
        LocalDate localDate=payDatePicker.getValue();
        String date=localDate.format(formatter2);
        Date payDate = null;
               try {
                   payDate = formatter.parse(date);
               } catch (ParseException ex) {
                   Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
               }
        parameters.add(new java.sql.Date(payDate.getTime()));
    }
    if (billIDComboBox.getValue() != null) {
        query.append(" AND \"Bill ID\" = ?");
        parameters.add(billIDComboBox.getValue());
    }
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query.toString())) {
        
        for (int i = 0; i < parameters.size(); i++) {
            stmt.setObject(i + 1, parameters.get(i));
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            paymentList.clear();
            while (rs.next()) {
                paymentList.add(new Payment(
                        rs.getInt("Payment ID"),
                        rs.getDate("Payment Date"),
                        rs.getString("Payment Method"),
                        rs.getDouble("Paid Amount"),
                        rs.getInt("Bill ID")
                ));
            }
        }
        controller.setItems(paymentList);
        controller.refreshData();
        stage.close();

    } catch (SQLException | IOException e) {
        JOptionPane.showMessageDialog(null, e.toString());
        Logger.getLogger(SearchMeterController.class.getName()).log(Level.SEVERE, null, e);
    }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
       // Open a single database connection
    try (Connection conn = DatabaseConnection.getConnection()) {
        
        // Fetch "Subscription ID" from "subscription" table
        String query1 = "SELECT \"Bill ID\" FROM bill";
        try (PreparedStatement stmt1 = conn.prepareStatement(query1);
             ResultSet rs1 = stmt1.executeQuery()) {
            while (rs1.next()) {
                billIDList.add(rs1.getInt("Bill ID"));
            }
        }

       

    } catch (SQLException ex) {
        Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        JOptionPane.showMessageDialog(null, "Database error occurred: " + ex.getMessage());
        return;  // Stop further execution if there's a database error
    }

    billIDComboBox.setItems(billIDList);   
    methodComboBox.getItems().addAll("Cash","Credit Card","Bank Transfer");
    }

}
