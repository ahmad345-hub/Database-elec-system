package controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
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
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class AddNewSubscriptionController implements Initializable{

    @FXML
    private TextField idTextField;

    @FXML
    private ComboBox<Integer> personIDComboBox;

    @FXML
    private DatePicker regDatePicker;

    @FXML
    private TextField subStatusTextField;
    
    @FXML
    private TextField locTextField;
    @FXML
    private ComboBox<Integer> tariffIDComboBox;
    
    private Refreshable refreshable;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    ObservableList<Integer> personIDList=FXCollections.observableArrayList();
    ObservableList<Integer> tariffIDList=FXCollections.observableArrayList();
    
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
            if(!personIDList.isEmpty())
                personIDComboBox.setValue(personIDList.get(0));
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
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
        String sql = "INSERT INTO subscription VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            if (idTextField.getText().isEmpty()  || subStatusTextField.getText().isEmpty() 
                 || tariffIDComboBox.getValue() == null || personIDComboBox.getValue()==null || 
                    locTextField.getText().isEmpty() || regDatePicker.getValue() == null) {
                JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
                stage.close();
            }
            else {
            int id = Integer.parseInt(idTextField.getText());
            String check="select 1 from subscription where \"Subscription ID\"=? limit 1";
            PreparedStatement checkStmt = conn.prepareStatement(check);
            checkStmt.setInt(1,id);
            ResultSet resultset = checkStmt.executeQuery();
            if(resultset.next()){
                JOptionPane.showMessageDialog(null,"Subscription ID "+id+" already exists", "Duplicate Key Error",JOptionPane.ERROR_MESSAGE);
                stage.close();
                return;
            }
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
            stmt.setInt(1, id);                 
            stmt.setDate(2, new java.sql.Date(regDate.getTime()));  
            stmt.setString(3, subStatus);      
            stmt.setString(4, location);           
            stmt.setInt(5, personID);            
            stmt.setInt(6,tariffID);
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

}
