package controller;

import Entities.Admin;
import Entities.Person;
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
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import utils.DatabaseConnection;

public class PersonController implements Initializable,Refreshable{

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private TableColumn<Person, String> actionCol;

    @FXML
    private TableColumn<Person, String> addCol;

    @FXML
    private TableColumn<Person, String> bdCol;

    @FXML
    private TableColumn<Person, String> emailCol;

    @FXML
    private TableColumn<Person, String> genderCol;

    @FXML
    private TableColumn<Person, String> idCol;

    @FXML
    private VBox mainLayout;

    @FXML
    private TableColumn<Person, String> nameCol;

    @FXML
    private TableColumn<Person, String> phoneCol;
    
    @FXML
    private TableView<Person> personTable;
    
    ObservableList<Person> personList=FXCollections.observableArrayList();
    Connection conn=null;
    Person person=null;
    Refreshable refreshable=this;
    PersonController cont = this;
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
       loadData();
    }    

    public void setItems(ObservableList<Person> list){
        personList.clear();
        personList.addAll(list);
    }
    @FXML
    void add(ActionEvent event) throws IOException {
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddNewPerson.fxml"));
         Parent newPersonLayout = loader.load();
         AddNewPersonController controller = loader.getController();
         controller.setRefreshable(this);
         Stage stage=new Stage();
         stage.setTitle("Add New Person");
         stage.setScene(new Scene(newPersonLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }

    @FXML
    void search(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SearchPerson.fxml"));
        Parent searchPersonLayout = loader.load();
        SearchPersonController controller = loader.getController();
        controller.setController(this);
        Stage stage=new Stage();
        stage.setTitle("Search Person");
        stage.setScene(new Scene(searchPersonLayout));
        stage.initStyle(StageStyle.UTILITY);
        stage.show();
    }

    @FXML
    void viewRecords(ActionEvent event) {
        refreshTable();
    }
    
    public void refreshData()throws IOException{
        personTable.setItems(personList);
        
    }
    private void loadData(){
        try {
            conn = DatabaseConnection.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
        }
        refreshTable();
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));
        bdCol.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        addCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        Callback<TableColumn<Person,String>, TableCell<Person,String>> cellFactory=(TableColumn<Person,String> param) ->{
            final TableCell<Person,String> cell=new TableCell<Person,String>(){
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
                            person = getTableView().getItems().get(getIndex());
                            String query = "delete from person where \"ID\"="+person.getId();
                            try {
                                conn=DatabaseConnection.getConnection();
                                PreparedStatement stmt = conn.prepareStatement(query);
                                stmt.execute();
                            } catch (SQLException ex) {
                                Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                            refreshTable();
                        });
                        
                        editButton.setOnAction(event->{
                            person = getTableView().getItems().get(getIndex());
                            try {
                                 FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/EditPerson.fxml"));
                                 Parent editPersonLayout=loader.load();
                                 EditPersonController controller=loader.getController();
                                 controller.setController(cont);
                                 controller.setPerson(person);
                                 Stage stage=new Stage();
                                 stage.setTitle("Edit Person");
                                 stage.setScene(new Scene(editPersonLayout));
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
        personTable.setItems(personList);
    }
    @Override
    public void refreshTable() {
        personList.clear();
        String query="select \"ID\" as \"Person ID\", \"First Name\"|| ' ' || \"Middle Name\" || ' ' || \"Last Name\" as \"Name\", \"Address\", \"Phone Number\",\"Email\",\"Gender\",\"Birth Date\" from person;";
        
        try{
            conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                personList.add(new Person(
                        rs.getInt("Person ID"),
                        rs.getString("Name"),
                        rs.getString("Address"),
                        rs.getInt("Phone Number"),
                        rs.getString("Email"),
                        rs.getString("Gender"),
                        rs.getDate("Birth Date")
                ));
            }
            personTable.setItems(personList);
            conn.close();
        } catch (SQLException ex) {
            Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
