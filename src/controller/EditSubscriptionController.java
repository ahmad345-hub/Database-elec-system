/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import Entities.Subscription;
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

public class EditSubscriptionController implements Initializable{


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
    
    private SubscriptionController controller = null;
    private Subscription subscription;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    ObservableList<Integer> personIDList=FXCollections.observableArrayList();
    ObservableList<Integer> tariffIDList=FXCollections.observableArrayList();
    
    
    public void setController(SubscriptionController controller) {
        this.controller = controller;
    }

    public void setSubscription(Subscription subscription) {
        this.subscription = subscription;
        populateFields();
    }
    
    private void populateFields(){
        int id=subscription.getId();
        String location=subscription.getLocation();
        int personID=subscription.getPersonID();
        String subStatus=subscription.getSubStatus();
        int tariffID=subscription.getTariffID();
        Date regDate=subscription.getRegDate();
        idTextField.setText(""+id);
        locTextField.setText(location);
        subStatusTextField.setText(subStatus);
        tariffIDComboBox.setValue(tariffID);
        personIDComboBox.setValue(personID);
        String date=formatter.format(regDate);
        LocalDate localDate = LocalDate.parse(date,formatter2);
        regDatePicker.setValue(localDate);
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
        String query = "UPDATE subscription SET \"Registration Date\"=?, \"Subscription Status\"=?, \"Location\"=?, \"Person ID\"=?, \"Tariff ID\"=? WHERE \"Subscription ID\"=?";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            
            if (idTextField.getText().isEmpty() ||
             subStatusTextField.getText().isEmpty() || tariffIDComboBox.getValue() == null || 
             personIDComboBox.getValue()==null || locTextField.getText().isEmpty() || regDatePicker.getValue() == null) {
                JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
                stage.close();
            }
            else {
            int id = Integer.parseInt(idTextField.getText());
            String location = locTextField.getText();
            String subStatus = subStatusTextField.getText();
            int personID = personIDComboBox.getValue();
            int tariffID = tariffIDComboBox.getValue();
            LocalDate localDate = regDatePicker.getValue();
            String date=localDate.format(formatter2);
            Date regDate = null;
                  try {
                     regDate = formatter.parse(date);
                  } catch (ParseException ex) {
                      Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
                  }
            stmt.setDate(1, new java.sql.Date(regDate.getTime()));  
            stmt.setString(2, subStatus);   
            stmt.setString(3, location);           
            stmt.setInt(4, personID);            
            stmt.setInt(5,tariffID);
            stmt.setInt(6,id);
           int rowsInserted = stmt.executeUpdate();
           if (rowsInserted > 0) {
               try{
                   controller.refreshData();
               }catch(Exception ex){
                   
               }
               stage.close();
           }
           
        
            }
       } catch (SQLException e) {
           JOptionPane.showMessageDialog(null,e.toString());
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
            tariffIDComboBox.setValue(tariffIDList.get(0));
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
            personIDComboBox.setValue(personIDList.get(0));
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}


