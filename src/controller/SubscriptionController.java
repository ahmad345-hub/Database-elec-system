package controller;

import Entities.Subscription;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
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
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import utils.DatabaseConnection;
import java.sql.ResultSet;

public class SubscriptionController implements Initializable,Refreshable {

    @FXML
    private TableColumn<Subscription, String> actionCol;

    @FXML
    private TableColumn<Subscription, String> locCol;

    @FXML
    private VBox mainLayout;

    @FXML
    private TableColumn<Subscription, String> personIDCol;

    @FXML
    private TableColumn<Subscription, String> regCol;

    @FXML
    private TableColumn<Subscription, String> subCol;

    @FXML
    private TableColumn<Subscription, String> subStatusCol;

    @FXML
    private TableView<Subscription> subTable;

    @FXML
    private TableColumn<Subscription, Integer> tariffIDCol;
    
    ObservableList<Subscription> SubscriptionList=FXCollections.observableArrayList();
    Connection conn=null;
    Subscription subscription=null;
    Refreshable refreshable=(Refreshable) this;
    SubscriptionController cont = this;
    
    public void setItems(ObservableList<Subscription> list){
        SubscriptionList.clear();
        SubscriptionList.addAll(list);
    }

   
    @FXML
    void search(ActionEvent event) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SearchSubscription.fxml"));
        Parent searchSubscriptionLayout = loader.load();
        SearchSubscriptionController controller = loader.getController();
        controller.setController(this);
        Stage stage=new Stage();
        stage.setTitle("Search Subscription");
        stage.setScene(new Scene(searchSubscriptionLayout));
        stage.initStyle(StageStyle.UTILITY);
        stage.show();
    }

    @FXML
    void view(ActionEvent event) {
        refreshTable();
    }
    
    public void initialize(URL url, ResourceBundle rb) {
        
       loadData();
    }    
    @FXML
    void addForm(ActionEvent event) throws IOException {
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddNewSubscription.fxml"));
         Parent newSubscriptionLayout = loader.load();
         AddNewSubscriptionController controller = loader.getController();
         controller.setRefreshable(this);
         Stage stage=new Stage();
         stage.setTitle("Add New Subscription");
         stage.setScene(new Scene(newSubscriptionLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }

    
    public void refreshData()throws IOException{
        subTable.setItems(SubscriptionList);
        
    }
    private void loadData(){
        try {
            conn = DatabaseConnection.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
        }
        refreshTable();
        subCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        regCol.setCellValueFactory(new PropertyValueFactory<>("regDate"));
        subStatusCol.setCellValueFactory(new PropertyValueFactory<>("subStatus"));
        locCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        personIDCol.setCellValueFactory(new PropertyValueFactory<>("personID"));
        tariffIDCol.setCellValueFactory(new PropertyValueFactory<>("tariffID"));

        Callback<TableColumn<Subscription,String>, TableCell<Subscription,String>> cellFactory=(TableColumn<Subscription,String> param) ->{
            final TableCell<Subscription,String> cell=new TableCell<Subscription,String>(){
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
                            subscription = getTableView().getItems().get(getIndex());
                            String query = "delete from subscription where \"Subscription ID\"="+subscription.getId();
                            try {
                                conn=DatabaseConnection.getConnection();
                                PreparedStatement stmt = conn.prepareStatement(query);
                                stmt.execute();
                            } catch (SQLException ex) {
                                Logger.getLogger(SubscriptionController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            refreshTable();
                        });
                        
                        editButton.setOnAction(event->{
                            subscription = getTableView().getItems().get(getIndex());
                            try {
                                 FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/EditSubscription.fxml"));
                                 Parent editSubscriptionLayout=loader.load();
                                 EditSubscriptionController controller=loader.getController();
                                 controller.setController(cont);
                                 controller.setSubscription(subscription);
                                 Stage stage=new Stage();
                                 stage.setTitle("Edit Subscription");
                                 stage.setScene(new Scene(editSubscriptionLayout));
                                 stage.initStyle(StageStyle.UTILITY);
                                 stage.show();
                            } catch (IOException ex) {
                                Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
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
        subTable.setItems(SubscriptionList);
    }
    @Override
    public void refreshTable() {
        SubscriptionList.clear();
        String query="select * from subscription";
        
        try{
            conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                SubscriptionList.add(new Subscription(
                        rs.getInt("Subscription ID"),
                        rs.getDate("Registration Date"),
                        rs.getString("Subscription Status"),
                        rs.getString("Location"),
                        rs.getInt("Person ID"),
                        rs.getInt("Tariff ID")
                ));
            }
            subTable.setItems(SubscriptionList);
            conn.close();
        } catch (SQLException ex) {
            Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
