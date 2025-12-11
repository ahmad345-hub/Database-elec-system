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
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;
import Entities.Meter;
import javafx.scene.control.Alert;

public class AddNewPaymentController implements Initializable {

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
    
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    ObservableList<Integer> billIDListFromBill=FXCollections.observableArrayList();
    ObservableList<Integer> billIDListFromPay=FXCollections.observableArrayList();
    ObservableList<Integer> billIDList=FXCollections.observableArrayList();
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
        int id=0;
        Connection conn=null;
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            String sql = "INSERT INTO payment VALUES (?, ?, ?, ?, ?)";
            try {
            conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            conn.setAutoCommit(false);
            if (idTextField.getText().isEmpty() || paidAmountTextField.getText().isEmpty() || 
                billIDComboBox.getValue() == null  || payDatePicker.getValue() == null ||
                methodComboBox.getValue() == null) {
            JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
            stage.close();
            }
             else{
                
            id = Integer.parseInt(idTextField.getText());
            String check="select 1 from payment where \"Payment ID\"=? limit 1";
            PreparedStatement checkStmt = conn.prepareStatement(check);
            checkStmt.setInt(1,id);
            ResultSet resultset = checkStmt.executeQuery();
            if(resultset.next()){
                JOptionPane.showMessageDialog(null,"Payment ID "+id+" already exists", "Duplicate Key Error",JOptionPane.ERROR_MESSAGE);
                stage.close();
                return;
            }
            double paidAmount = Double.parseDouble(paidAmountTextField.getText());
            String method=methodComboBox.getValue();
            LocalDate localDate =payDatePicker.getValue();
            String date=localDate.format(formatter2);
            Date payDate = null;
                  try {
                     payDate = formatter.parse(date);
                  } catch (ParseException ex) {
                      Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
                  }
            int billID=billIDComboBox.getValue();
            
            stmt.setInt(1, id);
            stmt.setDate(2, new java.sql.Date(payDate.getTime()));
            stmt.setString(3, method);
            stmt.setDouble(4,paidAmount);
            stmt.setInt(5, billID);
            calcRemDept(billID,paidAmount);
            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
            if(refreshable != null)
                refreshable.refreshTable();
            stage.close();
        }
        conn.commit();
        conn.close();
        
            }
    } catch (SQLException e) {
        JOptionPane.showMessageDialog(null,e.toString());
        
    }
    }
    
    private void calcRemDept(int id, double paidAmount) {
    double remDept = 0;
    String query = "select \"Total Amount\" from bill where \"Bill ID\"=?";
    try {
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            double totalAmount = rs.getDouble("Total Amount");
            remDept = totalAmount - paidAmount;
        }

        query = "select \"Meter ID\" from bill where \"Bill ID\"=?";
        stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        rs = stmt.executeQuery();

        if (rs.next()) {
            int meterID = rs.getInt("Meter ID");
            
            query = "select \"Bill ID\" from bill where \"Meter ID\"=? order by \"Bill Date\" desc limit 1 offset 1";
            stmt = conn.prepareStatement(query);
            stmt.setInt(1, meterID);
            rs = stmt.executeQuery();

            if (rs.next()) {
                int billID = rs.getInt("Bill ID");
                
                query = "select \"Remaining Debt\" from bill where \"Bill ID\"=?";
                stmt = conn.prepareStatement(query);
                stmt.setInt(1, billID);
                rs = stmt.executeQuery();

                if (rs.next()) {
                    remDept += rs.getDouble("Remaining Debt");
                }

                query = "update bill set \"Remaining Debt\"=? where \"Bill ID\"=?";
                stmt = conn.prepareStatement(query);
                stmt.setDouble(1, remDept);
                stmt.setInt(2, id);
                stmt.executeUpdate();
                
                query = "update bill set \"Status\"=? where \"Bill ID\"=?";
                stmt = conn.prepareStatement(query);
                stmt.setString(1, "paid");
                stmt.setInt(2, id);
                stmt.executeUpdate();
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
}
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String query1="select \"Bill ID\"  from bill";
        Connection conn=null;
        try{
            conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query1);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                billIDListFromBill.add(rs.getInt("Bill ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        String query2="select \"Bill ID\"  from payment";
        
        try{
           
            PreparedStatement stmt = conn.prepareStatement(query2);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                billIDListFromPay.add(rs.getInt("Bill ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        for (int i=0 ; i<billIDListFromBill.size() ; i++){
            if(!billIDListFromPay.contains(billIDListFromBill.get(i)))
                billIDList.add(billIDListFromBill.get(i));
        }
        billIDComboBox.setItems(billIDList);
        if(!billIDList.isEmpty())
            billIDComboBox.setValue(billIDList.get(0));
        
        methodComboBox.getItems().addAll("Cash","Credit Card","Bank Transfer");
        methodComboBox.setValue("Cash");
        
    }

}
