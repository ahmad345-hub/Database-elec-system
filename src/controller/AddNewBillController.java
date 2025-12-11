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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class AddNewBillController implements Initializable {

    @FXML
    private DatePicker billDatePicker;

    @FXML
    private Button btn;

    @FXML
    private Button btn1;

    @FXML
    private DatePicker dueDatePicker;

    @FXML
    private TextField idTextField;

    @FXML
    private ComboBox<Integer> meterIDComboBox;
    
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    ObservableList<Integer> meterIDList=FXCollections.observableArrayList();
    private Refreshable refreshable;
    
    public void setRefreshable(Refreshable refreshable) {
    this.refreshable = refreshable;
    }
    @FXML
    void cancel(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void submit(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            String sql = "INSERT INTO bill VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            if (idTextField.getText().isEmpty()  ||  meterIDComboBox.getValue() == null  
                || billDatePicker.getValue() == null || dueDatePicker.getValue() == null) {
            JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
            stage.close();
            }
             else{
                
            int id = Integer.parseInt(idTextField.getText());
            String check="select 1 from bill where \"Bill ID\"=? limit 1";
            PreparedStatement checkStmt = conn.prepareStatement(check);
            checkStmt.setInt(1,id);
            ResultSet resultset = checkStmt.executeQuery();
            if(resultset.next()){
                JOptionPane.showMessageDialog(null,"Bill ID "+id+" already exists", "Duplicate Key Error",JOptionPane.ERROR_MESSAGE);
                stage.close();
                return;
            }
            String status = "unpaid";
            int meterID = meterIDComboBox.getValue();
            LocalDate localDate =billDatePicker.getValue();
            String date=localDate.format(formatter2);
            Date billDate = null;
                  try {
                     billDate = formatter.parse(date);
                  } catch (ParseException ex) {
                      Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
                  }
            localDate =dueDatePicker.getValue();
            date=localDate.format(formatter2);
            Date dueDate = null;
                  try {
                     dueDate = formatter.parse(date);
                  } catch (ParseException ex) {
                      Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
                  }
            conn = DatabaseConnection.getConnection(); 
            String query = "select \"Subscription ID\", \"Previous Meter Reading\", \"Current Meter Reading\" from meters where \"Meter ID\"=?";
            PreparedStatement st = conn.prepareStatement(query);
            st.setInt(1, meterID);
            ResultSet r = st.executeQuery();
            int subID=0;
            double prev = 0;
            double curr = 0;
            if (r.next()) {
                subID = r.getInt("Subscription ID");
                prev = r.getDouble("Previous Meter Reading");
                curr = r.getDouble("Current Meter Reading");
            }
            conn = DatabaseConnection.getConnection();
            query = "select \"Tariff ID\" from subscription where \"Subscription ID\"=?";
            st = conn.prepareStatement(query);
            st.setInt(1,subID);
            r = st.executeQuery();
            int tariffID = 0;
            if(r.next())
                tariffID = r.getInt("Tariff ID");
            conn = DatabaseConnection.getConnection();
            query = "select \"Rate\" from tariffs where \"Tariff ID\"=?";
            st = conn.prepareStatement(query);
            st.setInt(1, tariffID);
            r = st.executeQuery();
            double rate =0;
            if(r.next())
                rate = r.getDouble("Rate");
            double units = curr - prev;
            double totalAmount = units*rate;
            
            stmt.setInt(1, id);
            stmt.setDate(2, new java.sql.Date(billDate.getTime()));
            stmt.setDate(3, new java.sql.Date(dueDate.getTime()));
            stmt.setDouble(4, totalAmount);
            stmt.setDouble(5,0);
            stmt.setDouble(6, units);
            stmt.setString(7, status);
            stmt.setInt(8,meterID);
            stmt.setInt(9,subID);
            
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
        String query="select \"Meter ID\"  from meters";
        Connection conn=null;
        try{
            conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                meterIDList.add(rs.getInt("Meter ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        meterIDComboBox.setItems(meterIDList);
        if(!meterIDList.isEmpty())
            meterIDComboBox.setValue(meterIDList.get(0));
      
        
    }
}
