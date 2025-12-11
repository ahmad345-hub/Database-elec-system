/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 *
 * @author star
 */
public class FXMLDocumentController implements Initializable {
    
    @FXML
    private VBox centerLayout;  // VBox to hold the form and table
    @FXML
    private ScrollPane scrollPane;

    // This method will be called automatically after FXML elements are loaded
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // This is where you initialize your UI components
        // For example, set default content in the center area or listeners
        loadPersonTable();  // Load the table in the center layout by default
    }

    // Method to load the table when the "Person" button is clicked
    public void loadPersonTable() {
        // Create the table and configure its columns and data
        TableView<?> table = new TableView<>();
        
        // Add table columns and rows (for simplicity, this part is omitted)
        
        // Add the table to the center layout
        centerLayout.getChildren().clear();  // Clear previous content
        centerLayout.getChildren().add(table);

        // Add an "Add" button below the table
        Button addButton = new Button("Add");
        addButton.setOnAction(event -> addForm());  // Set action on button
        centerLayout.getChildren().add(addButton);
    }

    // Method to add a form dynamically when the "Add" button is clicked
    public void addForm() {
        // Create the form layout
        HBox form = new HBox(10);  // Horizontal layout for the form
        form.getChildren().addAll(new Label("Name:"), new TextField(), new Button("Submit"));

        // Add the form at the top of the center layout
        centerLayout.getChildren().add(0, form);

        // Scroll to the top of the layout to show the form
        scrollPane.setVvalue(0);
    }
}