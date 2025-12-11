package controller;
import Entities.Bill;
import Entities.Subscription;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.awt.Desktop;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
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
import javafx.scene.control.Alert;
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
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.swing.JRViewer;
import net.sf.jasperreports.view.JasperViewer;
import org.apache.commons.collections4.map.ReferenceMap;

public class BillController implements Initializable, Refreshable {

    @FXML
    private TableColumn<Bill, String> actionCol;

    @FXML
    private TableColumn<Bill, String> billDateCol;

    @FXML
    private TableView<Bill> billTable;

    @FXML
    private TableColumn<Bill, String> dueDateCol;

    @FXML
    private TableColumn<Bill, String> idCol;

    @FXML
    private VBox mainLayout;

    @FXML
    private TableColumn<Bill, String> meterIDCol;

    @FXML
    private TableColumn<Bill, String> remDeptCol;

    @FXML
    private TableColumn<Bill, String> statusCol;

    @FXML
    private TableColumn<Bill, String> totalAmountCol;

    @FXML
    private TableColumn<Bill, String> unitsCol;
    
    @FXML
    private TableColumn<Bill, String> subIDCol;
    
    ObservableList<Bill> billList=FXCollections.observableArrayList();
    Connection conn=null;
    Bill bill=null;
    Refreshable refreshable= this;
    BillController controller = this;
    
    public void setItems(ObservableList<Bill> list){
        billList.clear();
        billList.addAll(list);
    }
    
@FXML
void jasper(ActionEvent event) {
    try {
    DriverManager.registerDriver(new org.postgresql.Driver());
    String url = "jdbc:postgresql://localhost:5432/postgres"; // Replace with actual DB URL
    String un = "postgres";
    String up = "123456";

    // Establish database connection
    Connection con = DriverManager.getConnection(url, un, up);
     //    InputStream inp = new FileInputStream(new File("\"C:\\Users\\Admin\\Desktop\\project\\DashboardProject\\Leaf_Violet.jrxml\""));
InputStream inp = new FileInputStream(new File("\"C:\\Users\\Admin\\Desktop\\project\\DashboardProject\\bill.jrxml\""));

        // Load and compile the JasperDesign
        JasperDesign jd = JRXmlLoader.load(inp);
        JasperReport jr = JasperCompileManager.compileReport(jd);

        // Fill the report with data from the connection
        JasperPrint jp = JasperFillManager.fillReport(jr, null, con);

       /* OutputStream os = new FileOutputStream(new File("rep.pdf"));
        JasperExportManager.exportReportToPdfStream(jp, os);
        os.close();*/
      
        
        // Display the report in a JFrame
        JFrame Myframe = new JFrame("report");
        Myframe.getContentPane().add(new JRViewer(jp));
        Myframe.pack();
        Myframe.setVisible(true);
          con.close();
        inp.close();
    
} catch (Exception ex) {
    JOptionPane.showMessageDialog(null, ex.toString());
}
}



    @FXML
    void addForm(ActionEvent event) throws IOException {
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddNewBill.fxml"));
         Parent newBillLayout = loader.load();
         AddNewBillController controller = loader.getController();
         controller.setRefreshable(this);
         Stage stage=new Stage();
         stage.setTitle("Add New Bill");
         stage.setScene(new Scene(newBillLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }

    @FXML
    void search(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SearchBill.fxml"));
        Parent searchBillLayout = loader.load();
        SearchBillController controller = loader.getController();
        controller.setController(this);
        Stage stage=new Stage();
        stage.setTitle("Search Bill");
        stage.setScene(new Scene(searchBillLayout));
        stage.initStyle(StageStyle.UTILITY);
        stage.show();
    }

    @FXML
    void view(ActionEvent event) {
        refreshTable();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        loadData();
    }

    @Override
    public void refreshTable() {
        billList.clear();
        String query="select * from bill";
        
        try{
            conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                billList.add(new Bill(
                        rs.getInt("Bill ID"),
                        rs.getDate("Bill Date"),
                        rs.getDate("Due Date"),
                        rs.getDouble("Total Amount"),
                        rs.getDouble("Remaining Debt"),
                        rs.getDouble("Units Consumed"),
                        rs.getString("Status"),
                        rs.getInt("Meter ID"),
                        rs.getInt("Subscription ID")
                ));
            }
            billTable.setItems(billList);
            conn.close();
        } catch (SQLException ex) {
            Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void refreshData()throws IOException{
        billTable.setItems(billList);
        
    }
    
     private void loadData(){
        try {
            conn = DatabaseConnection.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(PersonController.class.getName()).log(Level.SEVERE, null, ex);
        }
        refreshTable();
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        billDateCol.setCellValueFactory(new PropertyValueFactory<>("billDate"));
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        totalAmountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        remDeptCol.setCellValueFactory(new PropertyValueFactory<>("remDept"));
        unitsCol.setCellValueFactory(new PropertyValueFactory<>("units"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        meterIDCol.setCellValueFactory(new PropertyValueFactory<>("meterID"));
        subIDCol.setCellValueFactory(new PropertyValueFactory<>("subID"));
        
        Callback<TableColumn<Bill,String>, TableCell<Bill,String>> cellFactory=(TableColumn<Bill,String> param) ->{
            final TableCell<Bill,String> cell=new TableCell<Bill,String>(){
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
                            bill = getTableView().getItems().get(getIndex());
                            String query = "delete from bill where \"Bill ID\"="+bill.getId();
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
                            bill = getTableView().getItems().get(getIndex());
                            try {
                                 FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/EditBill.fxml"));
                                 Parent editBillLayout=loader.load();
                                 EditBillController editController=loader.getController();
                                 editController.setController(controller);
                                 editController.setBill(bill);
                                 Stage stage=new Stage();
                                 stage.setTitle("Edit Bill");
                                 stage.setScene(new Scene(editBillLayout));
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
        billTable.setItems(billList);
     }
}
