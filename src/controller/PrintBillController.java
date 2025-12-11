/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import Entities.Bill;
import java.io.IOException;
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
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

/**
 * FXML Controller class
 *
 * @author star
 */
public class PrintBillController implements Initializable {

    @FXML
    private VBox mainLayout;

    Parent billGenerationLayout;
    
    @FXML
    private Button generate;
    
    @FXML
    private ComboBox<Integer> billID;

    static int id;
    boolean isAdded = false;
    ObservableList<Integer> list = FXCollections.observableArrayList();
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        String query1="select \"Bill ID\"  from bill";
        Connection conn=null;
        try{
            conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query1);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                list.add(rs.getInt("Bill ID"));
            }
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        billID.getItems().addAll(list);
        if(!list.isEmpty())
            billID.setValue(list.get(0));
       
    }    
    
    public int getID(){
       
        return id;
    }
    @FXML
    public void addForm(ActionEvent e) throws IOException {
        id = billID.getValue();
       
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/BillGeneration.fxml"));
        Parent billGenerationLayout = loader.load();
        BillGenerationController controller = loader.getController();
        controller.setId(id);
       // mainLayout.getChildren().add(0, billGenerationLayout);
       mainLayout.getChildren().clear();
        mainLayout.getChildren().add(billGenerationLayout);
       
    }
}
