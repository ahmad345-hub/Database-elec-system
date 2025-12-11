/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;
import Entities.Admin;
import Entities.Tariff;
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
public class TariffController implements Initializable , Refreshable{
  @FXML
private VBox mainLayout;

@FXML
private TableColumn<Tariff,String> actioncol;

@FXML
private TableView<Tariff> tariffTable;

@FXML
private TableColumn<Tariff,String> ratecol;

@FXML
private TableColumn<Tariff,String> idtCol;

@FXML
private TableColumn<Tariff,String> connectioncol;


ObservableList<Tariff> tariffList=FXCollections.observableArrayList();
Connection conn=null;
Tariff tariff=null;
Refreshable refreshable=this;
TariffController cont = this;
  /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
               loadData();

      
    }    
    
    public void setItems(ObservableList<Tariff> list){
        tariffList.clear();
        tariffList.addAll(list);
    }
    @FXML
    void search(ActionEvent event) throws IOException{
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SearchTariff.fxml"));
         Parent searchTariffLayout = loader.load();
         SearchTariffController controller = loader.getController();
         controller.setController(this);
         Stage stage=new Stage();
         stage.setTitle("Search Tariff");
         stage.setScene(new Scene(searchTariffLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }
    @FXML
    void addt(ActionEvent event) throws IOException {
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddNewTariff.fxml"));
         Parent newTariffLayout = loader.load();
         AddNewTariffController controller = loader.getController();
         controller.setRefreshable(this);
         Stage stage=new Stage();
         stage.setTitle("Add New Tariff");
         stage.setScene(new Scene(newTariffLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }
   @FXML
    public void view(ActionEvent e) {
        refreshTable();
    }
       public void refreshTable(){
        tariffList.clear();
        String query="select \"Tariff ID\",\"Rate\", \"Connection Type\"  from tariffs";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                tariffList.add(new Tariff(
                        rs.getInt("Tariff ID"),
                        rs.getDouble("Rate"),
                        rs.getString("Connection Type")
                ));
            }
             tariffTable.setItems(tariffList);
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    public void refreshData()throws IOException{
       
        tariffTable.setItems(tariffList);
        
    }

    private void loadData() {
         try {
            conn = DatabaseConnection.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        refreshTable();
        idtCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        ratecol.setCellValueFactory(new PropertyValueFactory<>("rate"));
        connectioncol.setCellValueFactory(new PropertyValueFactory<>("connectionType"));
        Callback<TableColumn<Tariff,String>, TableCell<Tariff,String>> cellFactory=(TableColumn<Tariff,String> param) ->{
            final TableCell<Tariff,String> cell=new TableCell<Tariff,String>(){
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
                            tariff = getTableView().getItems().get(getIndex());
                            String query = "delete from tariffs where \"Tariff ID\"="+tariff.getId();
                            try {
                                conn=DatabaseConnection.getConnection();
                                PreparedStatement stmt = conn.prepareStatement(query);
                                stmt.execute();
                            } catch (SQLException ex) {
                                Logger.getLogger(TariffController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            refreshTable();
                        });
                        
                        editButton.setOnAction(event->{
                            tariff = getTableView().getItems().get(getIndex());
                            try {
                                 FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/EditTariff.fxml"));
                                 Parent editTariffLayout=loader.load();
                                 EditTariffController controller=loader.getController();
                                 controller.setController(cont);
                                 controller.setTariff(tariff);
                                 Stage stage=new Stage();
                                 stage.setTitle("Edit Tariff");
                                 stage.setScene(new Scene(editTariffLayout));
                                 stage.initStyle(StageStyle.UTILITY);
                                 stage.show();
                            } catch (IOException ex) {
                                Logger.getLogger(TariffController.class.getName()).log(Level.SEVERE, null, ex);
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
        actioncol.setCellFactory(cellFactory);
        tariffTable.setItems(tariffList);
    }
}
