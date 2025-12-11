package controller;

import Entities.Meter;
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
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import utils.DatabaseConnection;

public class MeterController implements Initializable , Refreshable{

    @FXML
    private TableColumn<Meter, String> actionCol;

    @FXML
    private TableColumn<Meter, String> currCol;

    @FXML
    private TableColumn<Meter, String> idCol;

    @FXML
    private VBox mainLayout;

    @FXML
    private TableView<Meter> meterTable;

    @FXML
    private TableColumn<Meter, String> prevCol;

    @FXML
    private TableColumn<Meter, String> statusCol;

    @FXML
    private TableColumn<Meter, String> subIDCol;

    @FXML
    private TableColumn<Meter, String> typeCol;
    
    ObservableList<Meter> meterList=FXCollections.observableArrayList();
    Connection conn=null;
    Meter meter=null;
    Refreshable refreshable=this;
    MeterController cont = this;
    
    public void setItems(ObservableList<Meter> list){
        meterList.clear();
        meterList.addAll(list);
    }
    @FXML
    void addForm(ActionEvent event) throws IOException{
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddNewMeter.fxml"));
         Parent newMeterLayout = loader.load();
         AddNewMeterController controller = loader.getController();
         controller.setRefreshable(this);
         Stage stage=new Stage();
         stage.setTitle("Add New Meter");
         stage.setScene(new Scene(newMeterLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }

   @FXML
    void search(ActionEvent event) throws IOException {
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SearchMeter.fxml"));
         Parent searchMeterLayout = loader.load();
         SearchMeterController controller = loader.getController();
         controller.setController(this);
         Stage stage=new Stage();
         stage.setTitle("Search Meter");
         stage.setScene(new Scene(searchMeterLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }
    


    @FXML
    void view(ActionEvent event)  {
        
        refreshTable();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources)  {
        
       loadData();
    }
    
     public void refreshData()throws IOException{
        meterTable.setItems(meterList);
     }
    private void loadData(){
        try {
            conn = DatabaseConnection.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        refreshTable();
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        prevCol.setCellValueFactory(new PropertyValueFactory<>("prev"));
        currCol.setCellValueFactory(new PropertyValueFactory<>("curr"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        subIDCol.setCellValueFactory(new PropertyValueFactory<>("subID"));
        Callback<TableColumn<Meter,String>, TableCell<Meter,String>> cellFactory=(TableColumn<Meter,String> param) ->{
            final TableCell<Meter,String> cell=new TableCell<Meter,String>(){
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
                            meter = getTableView().getItems().get(getIndex());
                            String query = "delete from meters where \"Meter ID\"="+meter.getId();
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
                            meter = getTableView().getItems().get(getIndex());
                            try {
                                 FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/EditMeter.fxml"));
                                 Parent editMeterLayout=loader.load();
                                 EditMeterController controller=loader.getController();
                                 controller.setController(cont);
                                 controller.setMeter(meter);
                                 Stage stage=new Stage();
                                 stage.setTitle("Edit Meter");
                                 stage.setScene(new Scene(editMeterLayout));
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
        actionCol.setCellFactory(cellFactory);
        meterTable.setItems(meterList);
    }
    @Override
    public void refreshTable() {
        meterList.clear();
        String query="select *  from meters";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                meterList.add(new Meter(
                        rs.getInt("Meter ID"),
                        rs.getString("Meter Type"),
                        rs.getDouble("Previous Meter Reading"),
                        rs.getDouble("Current Meter Reading"),
                        rs.getString("Status"),
                        rs.getInt("Subscription ID")
                ));
            }
             meterTable.setItems(meterList);
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
