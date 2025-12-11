package controller;

import Entities.Meter;
import Entities.Payment;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.swing.JRViewer;
import utils.DatabaseConnection;

public class PaymentController implements  Initializable,Refreshable{

    @FXML
    private TableColumn<Payment, String> actionCol;

    @FXML
    private TableColumn<Payment, String> billIDCol;

    @FXML
    private TableColumn<Payment, String> dateCol;

    @FXML
    private TableColumn<Payment, String> idCol;

    @FXML
    private VBox mainLayout;

    @FXML
    private TableColumn<Payment, String> methodCol;

    @FXML
    private TableColumn<Payment, String> paidAmountCol;

    @FXML
    private TableView<Payment> payTable;
    
    ObservableList<Payment> paymentList=FXCollections.observableArrayList();
    Connection conn=null;
    Payment payment=null;
    Refreshable refreshable=this;
    private PaymentController cont = this;
    
    @Override
    public void initialize(URL location, ResourceBundle resources)  {
        
       loadData();
    }
    
    public void setItems(ObservableList<Payment> list){
        paymentList.clear();
        paymentList.addAll(list);
    }
    private void loadData(){
        try {
            conn = DatabaseConnection.getConnection();
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
        refreshTable();
        idCol.setCellValueFactory(new PropertyValueFactory<>("paymentID"));
        paidAmountCol.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));
        methodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        billIDCol.setCellValueFactory(new PropertyValueFactory<>("billID"));
        dateCol.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        Callback<TableColumn<Payment,String>, TableCell<Payment,String>> cellFactory=(TableColumn<Payment,String> param) ->{
            final TableCell<Payment,String> cell=new TableCell<Payment,String>(){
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
                            payment = getTableView().getItems().get(getIndex());
                            String query = "delete from payment where \"Payment ID\"="+payment.getPaymentID();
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
                            payment = getTableView().getItems().get(getIndex());
                            try {
                                 FXMLLoader loader=new FXMLLoader(getClass().getResource("/fxml/EditPayment.fxml"));
                                 Parent editPaymentLayout=loader.load();
                                 EditPaymentController controller=loader.getController();
                                 controller.setController(cont);
                                 controller.setPayment(payment);
                                 Stage stage=new Stage();
                                 stage.setTitle("Edit Payment");
                                 stage.setScene(new Scene(editPaymentLayout));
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
        payTable.setItems(paymentList);
    }
    
    @Override
    public void refreshTable() {
        paymentList.clear();
        String query="select *  from payment";
        
        try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
       
            ResultSet rs= stmt.executeQuery();
            while(rs.next()){
                paymentList.add(new Payment(
                        rs.getInt("Payment ID"),
                        rs.getDate("Payment Date"),
                        rs.getString("Payment Method"),
                        rs.getDouble("Paid Amount"),
                        rs.getInt("Bill ID")
                ));
            }
             payTable.setItems(paymentList);
        } catch (SQLException ex) {
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    public void refreshData()throws IOException{
        payTable.setItems(paymentList);
        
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
         InputStream inp = new FileInputStream(new File("\"C:\\Users\\Admin\\Desktop\\project\\DashboardProject\\paymentRep.jrxml\""));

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
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddNewPayment.fxml"));
         Parent newPaymentLayout = loader.load();
         AddNewPaymentController controller = loader.getController();
         controller.setRefreshable(this);
         Stage stage=new Stage();
         stage.setTitle("Add New Payment");
         stage.setScene(new Scene(newPaymentLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }

    @FXML
    void search(ActionEvent event) throws IOException{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SearchPayment.fxml"));
         Parent searchPaymentLayout = loader.load();
         SearchPaymentController controller = loader.getController();
         controller.setController(this);
         Stage stage=new Stage();
         stage.setTitle("Search Payment");
         stage.setScene(new Scene(searchPaymentLayout));
         stage.initStyle(StageStyle.UTILITY);
         stage.show();
    }

    @FXML
    void view(ActionEvent event) {
       refreshTable();
    }

}
