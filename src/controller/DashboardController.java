package controller;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.Axis;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.util.Duration;
import utils.DatabaseConnection;

/**
 * FXML Controller class
 *
 * @author star
 */
public class DashboardController implements Initializable {
 
    @FXML
    private Label totalRevenue;

    @FXML
    private Label totalsubscriptions;
    
    @FXML
    private Label pendingBills;
    
    @FXML
    private Label activeMeters;
    
    @FXML
    private LineChart<String, Number> revenueChart;
    @FXML
    private LineChart<String, Number> energyChart;
    @FXML
    private BarChart<String, Number> subscribersChart;
    @FXML
    private PieChart paymentChart;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
         revenueChart();
         energyChart();
         subscribersChart();
         populateChart();
         totalRevenue();
         totalSub();
         totalBills();
         activeMeters();
    }    
    
    private void totalRevenue(){
        String query = "SELECT SUM(\"Total Amount\") AS total_revenue " +
               "FROM bill " +
               "WHERE EXTRACT(YEAR FROM \"Bill Date\") = EXTRACT(YEAR FROM CURRENT_DATE)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                double totRevenue = rs.getDouble("total_revenue");
                totalRevenue.setText(totRevenue+"$");
            }
        } catch (SQLException ex) {
            Logger.getLogger(DashboardController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    
    private void totalSub(){
        String query = "SELECT COUNT(*) AS total_subscriptions FROM subscription";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                double totSub = rs.getDouble("total_subscriptions");
                totalsubscriptions.setText(totSub+"");
            }
        } catch (SQLException ex) {
            Logger.getLogger(DashboardController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void activeMeters(){
        String query = "SELECT COUNT(*) AS total_meters FROM meters where \"Status\"='active'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                double totMeters = rs.getDouble("total_meters");
                activeMeters.setText(totMeters+"");
            }
        } catch (SQLException ex) {
            Logger.getLogger(DashboardController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void totalBills(){
        String query = "SELECT COUNT(*) AS total_bills FROM bill where \"Status\"='unpaid'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                double totBills = rs.getDouble("total_bills");
                pendingBills.setText(totBills+"");
            }
        } catch (SQLException ex) {
            Logger.getLogger(DashboardController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
    private void revenueChart() {
        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        revenueSeries.setName("Monthly Revenue");

        // Configure the Y-Axis
        NumberAxis yAxis = (NumberAxis) revenueChart.getYAxis();
        yAxis.setAutoRanging(false); // Disable auto-ranging to use custom range
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(25000); // Adjust based on your data range
        yAxis.setTickUnit(5000);

        // Fetch revenue data from the database
        revenueSeries.getData().addAll(getRevenueData());

        // Add the series to the chart
        revenueChart.getData().add(revenueSeries);
    }

    private ObservableList<XYChart.Data<String, Number>> getRevenueData() {
        ObservableList<XYChart.Data<String, Number>> data = FXCollections.observableArrayList();
        String query = "SELECT DATE_TRUNC('month', \"Bill Date\") AS month, " +
                       "SUM(\"Total Amount\") AS total_revenue " +
                       "FROM bill " +
                       "WHERE EXTRACT(YEAR FROM \"Bill Date\") = EXTRACT(YEAR FROM CURRENT_DATE) " +
                       "GROUP BY month " +
                       "ORDER BY month";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String monthName = getMonthName(rs.getDate("month").toLocalDate().getMonthValue());
                double totalRevenue = rs.getDouble("total_revenue");
                data.add(new XYChart.Data<>(monthName, totalRevenue));
            }
        } catch (SQLException ex) {
            Logger.getLogger(DashboardController.class.getName()).log(Level.SEVERE, null, ex);
        }
        return data;
    }

    private void energyChart() {
        XYChart.Series<String, Number> energySeries = new XYChart.Series<>();
        energySeries.setName("Energy Consumption (KWh)");

        // Configure the Y-Axis
        NumberAxis yAxis = (NumberAxis) energyChart.getYAxis();
        yAxis.setAutoRanging(false);
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(7000);
        yAxis.setTickUnit(1000);
        
        // Fetch data from the database and populate the series
        energySeries.getData().addAll(getEnergyConsumptionData());

        // Add the series to the energy chart
        energyChart.getData().add(energySeries);
    }

   private ObservableList<XYChart.Data<String, Number>> getEnergyConsumptionData() {
    ObservableList<XYChart.Data<String, Number>> data = FXCollections.observableArrayList();
    String query = "SELECT to_char(\"Bill Date\", 'YYYY-MM') AS month, " +
                   "SUM(\"Units Consumed\") AS total_consumed " +
                   "FROM bill " +
                   "GROUP BY month " +
                   "ORDER BY month";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query);
         ResultSet rs = stmt.executeQuery()) {

        while (rs.next()) {
            String month = rs.getString("month");
            int totalConsumed = rs.getInt("total_consumed");
            data.add(new XYChart.Data<>(month, totalConsumed));
        }
    } catch (SQLException ex) {
        Logger.getLogger(DashboardController.class.getName()).log(Level.SEVERE, null, ex);
    }
    return data;
}

    private ObservableList<XYChart.Data<String,Number>> getNewSubscriptionsData(){
            ObservableList<XYChart.Data<String,Number>> data=FXCollections.observableArrayList();
            String query="SELECT EXTRACT(MONTH FROM \"Registration Date\") AS month, "+
                    "COUNT(*) AS new_subscriptions "+
                    "FROM subscription "+
                    "WHERE EXTRACT(YEAR FROM \"Registration Date\") = EXTRACT(YEAR FROM CURRENT_DATE) "+
                    "GROUP BY EXTRACT(MONTH FROM \"Registration Date\") "+
                    "ORDER BY month";
            try{
            Connection conn=DatabaseConnection.getConnection();
            PreparedStatement stmt=conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while(rs.next()){
                int month = rs.getInt("month");
                int count = rs.getInt("new_subscriptions");
                String monthName = getMonthName(month);
                data.add(new XYChart.Data<>(monthName, count));
            }
        } catch (SQLException ex) {
            Logger.getLogger(DashboardController.class.getName()).log(Level.SEVERE, null, ex);
        }
            return data;
    }
    
    private String getMonthName(int month){
        return java.time.Month.of(month).name().substring(0,3);
    }
    private void subscribersChart() {
        XYChart.Series<String, Number> subsSeries = new XYChart.Series<>();
        subsSeries.setName("New Subscriptions");
        NumberAxis yAxis = (NumberAxis) subscribersChart.getYAxis();
        yAxis.setAutoRanging(false); // Disable auto-ranging to use custom range
        yAxis.setLowerBound(0);
        yAxis.setUpperBound(120);
        yAxis.setTickUnit(20);
        // Add data points
        subsSeries.getData().addAll(getNewSubscriptionsData());
        // Add the series to the chart
        subscribersChart.getData().add(subsSeries);
    }
    private ObservableList<PieChart.Data> getPaymentMethodData() {
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

        String query = "SELECT \"Payment Method\", COUNT(*) AS count FROM payment GROUP BY \"Payment Method\"";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
               String method = rs.getString("Payment Method");
               int count = rs.getInt("count");
               data.add(new PieChart.Data(method, count));
            }

        } catch (SQLException e) {
        e.printStackTrace();
          }

        return data;
}
    private void populateChart() {
        ObservableList<PieChart.Data> paymentData = getPaymentMethodData();
        paymentChart.setData(paymentData);

        // Optional: Display percentages on hover
        for (PieChart.Data data : paymentData) {
            data.nameProperty().bind(
                data.pieValueProperty().asString("%.0f").concat(" - ").concat(data.getName())
            );
        }


    }
    
    

}
