package controller;

import Entities.Bill;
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
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class SearchBillController implements Initializable{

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

    @FXML
    private TextField statusTextField;
    
    ObservableList<Integer> meterIDList=FXCollections.observableArrayList();
    ObservableList<Bill> billList=FXCollections.observableArrayList();
    private BillController controller;
    SimpleDateFormat formatter = new SimpleDateFormat("MM/dd/yyyy");
    DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    
    public void setController(BillController controller) {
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
    
    StringBuilder query = new StringBuilder("SELECT *  FROM bill WHERE 1=1");
    ObservableList<Object> parameters = FXCollections.observableArrayList();  // Holds query parameters to avoid SQL injection

    if (!idTextField.getText().isEmpty()) {
        query.append(" AND \"Bill ID\" = ?");
        parameters.add(Integer.parseInt(idTextField.getText())); // Ensure id is an integer
    }
    if (meterIDComboBox.getValue() != null) {
        query.append(" AND \"Meter ID\" = ?");
        parameters.add(meterIDComboBox.getValue());
    }
    if (!statusTextField.getText().isEmpty()) {
        query.append(" AND \"Status\" = ?");
        parameters.add(statusTextField.getText());
    }
    if (billDatePicker.getValue() != null) {
        query.append(" AND \"Bill Date\" = ?");
        LocalDate localDate=billDatePicker.getValue();
        String date=localDate.format(formatter2);
        Date billDate = null;
               try {
                   billDate = formatter.parse(date);
               } catch (ParseException ex) {
                   Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
               }
        parameters.add(new java.sql.Date(billDate.getTime()));
    }
    if (dueDatePicker.getValue() != null) {
        query.append(" AND \"Due Date\" = ?");
        LocalDate localDate=dueDatePicker.getValue();
        String date=localDate.format(formatter2);
        Date dueDate = null;
               try {
                   dueDate = formatter.parse(date);
               } catch (ParseException ex) {
                   Logger.getLogger(EditPersonController.class.getName()).log(Level.SEVERE, null, ex);
               }
        parameters.add(new java.sql.Date(dueDate.getTime()));
    }
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query.toString())) {
        
        for (int i = 0; i < parameters.size(); i++) {
            stmt.setObject(i + 1, parameters.get(i));
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            billList.clear();
            while (rs.next()) {
               billList.add(new Bill(
                        rs.getInt("Bill ID"),
                        rs.getDate("Bill Date"),
                        rs.getDate("Due Date"),
                        rs.getDouble("Total Amount"),
                        rs.getDouble("Remaining Debt"),
                        rs.getDouble("Units Consumed"),
                        rs.getString("Status"),
                        rs.getInt("Meter ID"),
                        rs.getInt("Subscription ID")
                ));
            }
        }
        controller.setItems(billList);
        controller.refreshData();
        stage.close();

    } catch (SQLException | IOException e) {
        JOptionPane.showMessageDialog(null, e.toString());
        Logger.getLogger(SearchMeterController.class.getName()).log(Level.SEVERE, null, e);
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
 
      
        
    }
}
