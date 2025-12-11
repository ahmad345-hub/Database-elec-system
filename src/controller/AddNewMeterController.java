package controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class AddNewMeterController implements Initializable{

    @FXML
    private TextField currTextField;

    @FXML
    private TextField idTextField;

    @FXML
    private TextField prevTextField;

    @FXML
    private TextField statusTextField;

    @FXML
    private ComboBox<Integer> subIDComboBox;

    @FXML
    private ComboBox<String> typeComboBox;
    
    ObservableList<Integer> subIDListFromSub=FXCollections.observableArrayList();
    ObservableList<Integer> subIDListFromMeter=FXCollections.observableArrayList();
    ObservableList<Integer> subIDList=FXCollections.observableArrayList();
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
            String sql = "INSERT INTO meters VALUES (?, ?, ?, ?, ?, ?)";
            try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            conn.setAutoCommit(false);
            if (idTextField.getText().isEmpty() || currTextField.getText().isEmpty() || 
                subIDComboBox.getValue() == null || prevTextField.getText().isEmpty() || 
                statusTextField.getText().isEmpty() || typeComboBox.getValue() == null) {
            JOptionPane.showMessageDialog(null, "All Fields Must Be Filled");
            stage.close();
            }
             else{
                
            int id = Integer.parseInt(idTextField.getText());
            String check="select 1 from meters where \"Meter ID\"=? limit 1";
            PreparedStatement checkStmt = conn.prepareStatement(check);
            checkStmt.setInt(1,id);
            ResultSet resultset = checkStmt.executeQuery();
            if(resultset.next()){
                JOptionPane.showMessageDialog(null,"Meter ID "+id+" already exists", "Duplicate Key Error",JOptionPane.ERROR_MESSAGE);
                stage.close();
                return;
            }
            double prev = Double.parseDouble(prevTextField.getText());
            double curr = Double.parseDouble(currTextField.getText());
            String type=typeComboBox.getValue();
            String status=statusTextField.getText();
            int subID=subIDComboBox.getValue();
            if(curr <= prev){
                 JOptionPane.showMessageDialog(null, "Current Reading Must Be Greater Than The Previous Reading");
                 stage.close();
                 return;
             }
            stmt.setInt(1, id);
            stmt.setString(2, type);
            stmt.setDouble(3, prev);
            stmt.setDouble(4, curr);
            stmt.setString(5,status);
            stmt.setInt(6, subID);
            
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

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String query1="select \"Subscription ID\"  from subscription";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query1);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                subIDListFromSub.add(rs.getInt("Subscription ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        String query2="select \"Subscription ID\"  from meters";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query2);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                subIDListFromMeter.add(rs.getInt("Subscription ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        for (int i=0 ; i<subIDListFromSub.size() ; i++){
            if(!subIDListFromMeter.contains(subIDListFromSub.get(i)))
                subIDList.add(subIDListFromSub.get(i));
        }
        subIDComboBox.setItems(subIDList);
        if(!subIDList.isEmpty())
            subIDComboBox.setValue(subIDList.get(0));
        
        typeComboBox.getItems().addAll("Digital","Analog");
        typeComboBox.setValue("Digital");
    }

}
