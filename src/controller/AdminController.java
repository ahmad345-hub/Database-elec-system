/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import Entities.Admin;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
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
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import utils.DatabaseConnection;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import javax.swing.JFrame;
import net.sf.jasperreports.swing.JRViewer;

import java.io.*;
/**
 * FXML Controller class
 *
 * @author star
 */
public class AdminController implements Initializable,Refreshable {

    @FXML
    private VBox mainLayout;
    
    @FXML
    private TableColumn<Admin,String> actionCol;
    
    @FXML
    private TableView<Admin> adminTable;
    
    @FXML
    private TableColumn<Admin,String> emailCol;
    
    @FXML
    private TableColumn<Admin,String> idCol;
    
    @FXML
    private TableColumn<Admin,String> nameCol;
    
    @FXML
    private TableColumn<Admin,String> phoneCol;
    
    @FXML
    private TableColumn<Admin,String> roleCol;
    
    @FXML
    private TableColumn<Admin,String> passwordCol;
    
    ObservableList<Admin> adminList=FXCollections.observableArrayList();
    Connection conn=null;
    Admin admin=null;
    Refreshable refreshable=this;
    AdminController controller = this;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
       loadData();
    }    
   
    public void setItems(ObservableList<Admin> list){
        adminList.clear();
        adminList.addAll(list);
    }
    @FXML
    public void search(ActionEvent e) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SearchAdmin.fxml"));
        Parent searchAdminLayout = loader.load();
        SearchAdminController controller = loader.getController();
        controller.setController(this);
        Stage stage=new Stage();
        stage.setTitle("Search Admin");
        stage.setScene(new Scene(searchAdminLayout));
        stage.initStyle(StageStyle.UTILITY);
        stage.show();
    }
    @FXML
    public void addForm(ActionEvent e) throws IOException {
     FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddNewAdmin.fxml"));
     Parent newAdminLayout = loader.load();
     AddNewAdminController controller = loader.getController();
     controller.setRefreshable(this);
     Stage stage=new Stage();
     stage.setTitle("Add New Admin");
     stage.setScene(new Scene(newAdminLayout));
     stage.initStyle(StageStyle.UTILITY);
     stage.show();
    }
    
    @FXML
    public void viewRecords(){
        refreshTable();
    }
  
    public void refreshTable(){
        adminList.clear();
        String query="select \"Admin ID\",\"First Name\"|| ' '|| \"Middle Name\"|| ' ' || \"Last Name\" as \"Name\",\"Password\",\"Email\",\"Phone Number\",\"Role\" from admin";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                adminList.add(new Admin(
                        rs.getInt("Admin ID"),
                        rs.getString("Name"),
                        rs.getString("Password"),
                        rs.getString("Email"),
                        rs.getInt("Phone Number"),
                        rs.getString("Role")
                ));
            }
             adminTable.setItems(adminList);
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void refreshData()throws IOException{
        adminTable.setItems(adminList);
    }
    private void loadData(){
        try {
            conn = DatabaseConnection.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        refreshTable();
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        passwordCol.setCellValueFactory(new PropertyValueFactory<>("password"));
        Callback<TableColumn<Admin,String>, TableCell<Admin,String>> cellFactory=(TableColumn<Admin,String> param) ->{
            final TableCell<Admin,String> cell=new TableCell<Admin,String>(){
                public void updateItem(String item, boolean empty){
                    super.updateItem(item, empty);
                    if(empty){
                        setGraphic(null);
                        setText(null);
                    }
                    else {
                        FontAwesomeIconView deleteIcon = new FontAwesomeIconView(FontAwesomeIcon.TRASH);
                        FontAwesomeIconView editIcon = new FontAwesomeIconView(FontAwesomeIcon.PENCIL_SQUARE);
                        editIcon.setStyle("-fx-fill: white; -fx-font-size: 16px;");
                        deleteIcon.setStyle("-fx-fill: white; -fx-font-size: 16px");
                        
                        Button editButton=new Button("Edit",editIcon);
                        Button deleteButton=new Button("Delete",deleteIcon);
                        editButton.setStyle(
                                "-fx-background-color: #F4C542;"+ 
                                "-fx-text-fill: #FFFFFF;"+
                                "-fx-padding: 5 15;"+
                                "-fx-font-size: 14px;"+
                                "-fx-border-color: #d1a738;"+
                                "-fx-border-width: 1px;"+
                                "-fx-border-radius: 3px;"+
                                "-fx-background-radius: 3px;"
                        );
                        deleteButton.setStyle(
                                "-fx-background-color: #E57373;"+
                                "-fx-text-fill: #FFFFFF;"+
                                "-fx-padding: 5 15;"+
                                "-fx-font-size: 14px;"+
                                "-fx-border-color: #d06666;"+
                                "-fx-border-width: 1px;"+
                                "-fx-border-radius: 3px;"+
                                "-fx-background-radius: 3px;"
                                );
                        deleteButton.setOnAction(event->{
                            admin = getTableView().getItems().get(getIndex());
                            String query = "delete from admin where \"Admin ID\"="+admin.getId();
                            try {
                                conn=DatabaseConnection.getConnection();
                                PreparedStatement stmt = conn.prepareStatement(query);
                                stmt.execute();
                            } catch (SQLException ex) {
                                Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            refreshTable();
                        });
                        
                        editButton.setOnAction(event->{
                            admin = getTableView().getItems().get(getIndex());
                            try {
                                 FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/EditAdmin.fxml"));
                                 Parent editAdminLayout=loader.load();
                                 EditAdminController editController=loader.getController();
                                 editController.setController(controller);
                                 editController.setAdmin(admin);
                                 Stage stage=new Stage();
                                 stage.setTitle("Edit Admin");
                                 stage.setScene(new Scene(editAdminLayout));
                                 stage.initStyle(StageStyle.UTILITY);
                                 stage.show();
                            } catch (IOException ex) {
                                Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            
                        });
                        
                        HBox managebtn = new HBox(editButton, deleteButton);
                        managebtn.setStyle("-fx-alignment:center");
                        HBox.setMargin(deleteButton, new Insets(2, 2, 0, 3));
                        HBox.setMargin(editButton, new Insets(2, 3, 0, 2));

                        setGraphic(managebtn);

                        setText(null);
                    }
                }
            };
            return cell;
        };
        
        actionCol.setCellFactory(cellFactory);
        adminTable.setItems(adminList);
        
    }
    
    }
    

