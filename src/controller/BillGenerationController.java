/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

/**
 * FXML Controller class
 *
 * @author star
 */
public class BillGenerationController implements Initializable {
 
    @FXML
    private VBox myVbox;

    @FXML
    private Button printBtn;
    
    @FXML
    private Label address;

    @FXML
    private Label amount;

    @FXML
    private Label billDate;

    @FXML
    private Label billID;

    @FXML
    private Label curr;

    @FXML
    private Label dueDate;

    @FXML
    private Label email;
    
    @FXML
    private Label name;

    @FXML
    private Label phone;

    @FXML
    private Label prev;
    
     @FXML
    private Label rate;

    @FXML
    private Label remDebt;

    @FXML
    private Label subID;

    @FXML
    private Label units;
    
    private PrintBillController cont = null;
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    private int id;

    public void setId(int id) {
        this.id = id;
    }
    
    public void setController(PrintBillController cont) {
        this.cont = cont;
    }
    
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            id=PrintBillController.id;
            billID.setText(id+"");
            
            int subid = 0;
            int pid = 0;
            int mid = 0;
            int tid = 0;
            Connection conn = DatabaseConnection.getConnection();
            String q1 = "select \"Subscription ID\",\"Bill Date\", \"Due Date\",\"Units Consumed\",\"Total Amount\", \"Remaining Debt\",\"Meter ID\" from bill where \"Bill ID\"="+id;
            PreparedStatement stmt1 = conn.prepareStatement(q1);
            ResultSet rs1 = stmt1.executeQuery();
            if(rs1.next()){
                subid = rs1.getInt("Subscription ID");
                subID.setText(subid+"");
                billDate.setText(formatter.format(rs1.getDate("Bill Date")));
                dueDate.setText(formatter.format(rs1.getDate("Due Date")));
                units.setText(rs1.getDouble("Units Consumed")+"KWh");
                amount.setText("$"+rs1.getDouble("Total Amount"));
                remDebt.setText("$"+rs1.getDouble("Remaining Debt"));
                mid = rs1.getInt("Meter ID");
            }
            String q2 = "select \"Person ID\",\"Tariff ID\" from subscription where \"Subscription ID\"="+subid;
            PreparedStatement stmt2 = conn.prepareStatement(q2);
            ResultSet rs2 = stmt2.executeQuery();
            if(rs2.next()){
                pid=rs2.getInt("Person ID");
                tid=rs2.getInt("Tariff ID");
            }
            String q3 = "select \"First Name\"|| ' ' || \"Middle Name\" || ' ' || \"Last Name\" as \"Name\", \"Phone Number\", \"Email\", \"Address\" from person where \"ID\"="+pid;
            PreparedStatement stmt3 = conn.prepareStatement(q3);
            ResultSet rs3 = stmt3.executeQuery();
            if(rs3.next()){
                name.setText(rs3.getString("Name"));
                phone.setText(rs3.getString("Phone Number"));
                email.setText(rs3.getString("Email"));
                address.setText(rs3.getString("Address"));
            }
            String q4 = "select \"Current Meter Reading\", \"Previous Meter Reading\" from meters where \"Meter ID\"="+mid;
            PreparedStatement stmt4 = conn.prepareStatement(q4);
            ResultSet rs4 = stmt4.executeQuery();
            if(rs4.next()){
                curr.setText(rs4.getDouble("Current Meter Reading")+"");
                prev.setText(rs4.getDouble("Previous Meter Reading")+"");
            }
            String q5 ="select \"Rate\" from tariffs where \"Tariff ID\"="+tid;
            PreparedStatement stmt5 = conn.prepareStatement(q5);
            ResultSet rs5 = stmt5.executeQuery();
            if(rs5.next()){
                rate.setText("$"+rs5.getDouble("Rate")+"/KWh");
            }
        } catch (SQLException ex) {
            Logger.getLogger(BillGenerationController.class.getName()).log(Level.SEVERE, null, ex);
        }
        printBtn.setOnAction(event ->{
                        print(myVbox);
                        System.out.println("b1");
                    });
    }    
  
    

    // Method to print a given Node (VBox in this case)
    private void print(Node node) {
        // Create a printer job
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(null)) {
            // Print the VBox
            boolean success = job.printPage(node);
            if (success) {
                job.endJob();
            } else {
                System.out.println("Printing failed");
            }
        } else {
            System.out.println("Print job was canceled or could not be created");
        }
    }
}