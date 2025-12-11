package controller;

import Entities.Tariff;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.Date;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javax.swing.JOptionPane;
import utils.DatabaseConnection;

public class SearchTariffController implements Initializable {

    @FXML
    private Button addBtn;

    @FXML
    private Button cancelBtn;

    @FXML
    private ComboBox<String> connectiontypeComboBox;

    @FXML
    private TextField idTextField;

    @FXML
    private TextField rateTextField;
    
    ObservableList<Tariff> tariffList=FXCollections.observableArrayList();
    private TariffController controller;

    public void setController(TariffController controller) {
        this.controller = controller;
    }
    
    
    @FXML
    void cancelButtonPressed(ActionEvent event) {
        Stage stage=(Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void submitButtonPressed(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    
    StringBuilder query = new StringBuilder("SELECT \"Tariff ID\", \"Rate\", \"Connection Type\"  FROM tariffs WHERE 1=1");
    ObservableList<Object> parameters = FXCollections.observableArrayList();  // Holds query parameters to avoid SQL injection

    if (!idTextField.getText().isEmpty()) {
        query.append(" AND \"Tariff ID\" = ?");
        parameters.add(Integer.parseInt(idTextField.getText())); // Ensure id is an integer
    }
    if (!rateTextField.getText().isEmpty()) {
        query.append(" AND \"Rate\" = ?");
        parameters.add(Double.parseDouble(rateTextField.getText()));
    }
    if (connectiontypeComboBox.getValue() != null) {
        query.append(" AND \"Connection Type\" = ?");
        parameters.add(connectiontypeComboBox.getValue());
    }
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query.toString())) {
        
        for (int i = 0; i < parameters.size(); i++) {
            stmt.setObject(i + 1, parameters.get(i));
        }
        
        try (ResultSet rs = stmt.executeQuery()) {
            tariffList.clear();
            while (rs.next()) {
                tariffList.add(new Tariff(
                        rs.getInt("Tariff ID"),
                        rs.getDouble("Rate"),
                        rs.getString("Connection Type")
                ));
            }
        }

        controller.setItems(tariffList);
        controller.refreshData();
        stage.close();

    } catch (SQLException | IOException e) {
        JOptionPane.showMessageDialog(null, e.toString());
        Logger.getLogger(SearchPersonController.class.getName()).log(Level.SEVERE, null, e);
    }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        connectiontypeComboBox.getItems().addAll("Residential", "Commercial","Industrial" );
    }

}
