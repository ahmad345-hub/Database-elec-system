/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;

/**
 * FXML Controller class
 *
 * @author star
 */
public class MainFxmlController implements Initializable {

    @FXML
    private ScrollPane centerLayout;
    Parent subscriptionLayout;
    Parent meterLayout;
    Parent billLayout;
    Parent printBillLayout;
    Parent paymentLayout;
    Parent tariffLayout;
    Parent adminLayout;
    Parent personLayout;
    Parent aboutLayout;
    Parent dashboardLayout;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
       centerLayout.setContent(null); // Clear previous content
        try {
            dashboardLayout = FXMLLoader.load(getClass().getResource("/fxml/Dashboard.fxml"));
        } catch (IOException ex) {
            Logger.getLogger(MainFxmlController.class.getName()).log(Level.SEVERE, null, ex);
        }
        centerLayout.setContent(dashboardLayout);
    }    
     // Method to load the table when the "Person" button is clicked
    
    @FXML
    public void loadSubscriptionLayout(ActionEvent e) throws IOException {
       
        
        // Add table columns and rows (for simplicity, this part is omitted)
        
        // Add the table to the center layout
        centerLayout.setContent(null); // Clear previous content
        subscriptionLayout = FXMLLoader.load(getClass().getResource("/fxml/Subscription.fxml"));
        centerLayout.setContent(subscriptionLayout);

      
     
    }
    @FXML
    public void loadMeterLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        meterLayout = FXMLLoader.load(getClass().getResource("/fxml/Meter.fxml"));
        centerLayout.setContent(meterLayout);

      
     
    }
    @FXML
    public void loadBillLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        billLayout = FXMLLoader.load(getClass().getResource("/fxml/Bill.fxml"));
        centerLayout.setContent(billLayout);

      
     
    }
    @FXML
    public void loadPrintBillLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        printBillLayout = FXMLLoader.load(getClass().getResource("/fxml/PrintBill.fxml"));
        centerLayout.setContent(printBillLayout);

      
     
    }
    @FXML
    public void loadPaymentLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        paymentLayout = FXMLLoader.load(getClass().getResource("/fxml/Payment.fxml"));
        centerLayout.setContent(paymentLayout);

      
     
    }
    @FXML
    public void loadTariffLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        tariffLayout = FXMLLoader.load(getClass().getResource("/fxml/Tariff.fxml"));
        centerLayout.setContent(tariffLayout);

      
     
    }
    @FXML
    public void loadAdminLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        adminLayout = FXMLLoader.load(getClass().getResource("/fxml/Admin.fxml"));
        centerLayout.setContent(adminLayout);

      
     
    }
    @FXML
    public void loadPersonLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        personLayout = FXMLLoader.load(getClass().getResource("/fxml/Person.fxml"));
        centerLayout.setContent(personLayout);

      
     
    }
    @FXML
    public void loadAboutLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        aboutLayout = FXMLLoader.load(getClass().getResource("/fxml/About.fxml"));
        centerLayout.setContent(aboutLayout);

      
     
    }
     @FXML
    public void loadDashboardLayout(ActionEvent e) throws IOException {
        
        centerLayout.setContent(null); // Clear previous content
        dashboardLayout = FXMLLoader.load(getClass().getResource("/fxml/Dashboard.fxml"));
        centerLayout.setContent(dashboardLayout);

      
     
    }

}
