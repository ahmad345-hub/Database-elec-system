/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Entities;

import java.util.Date;

/**
 *
 * @author Admin
 */
public class Bill {
    int id;
    Date billDate;
    Date dueDate;
    double totalAmount;
    double remDept;
    double units;
    String status;
    int meterID;
    int subID;
    
    public Bill(int id, Date billDate, Date dueDate, double totalAmount, double remDept, double units, String status, int meterID, int subID) {
        this.id = id;
        this.billDate = billDate;
        this.dueDate = dueDate;
        this.totalAmount = totalAmount;
        this.remDept = remDept;
        this.units = units;
        this.status = status;
        this.meterID = meterID;
        this.subID = subID;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getBillDate() {
        return billDate;
    }

    public void setBillDate(Date billDate) {
        this.billDate = billDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getRemDept() {
        return remDept;
    }

    public void setRemDept(double remDept) {
        this.remDept = remDept;
    }

    public double getUnits() {
        return units;
    }

    public void setUnits(double units) {
        this.units = units;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getMeterID() {
        return meterID;
    }

    public void setMeterID(int meterID) {
        this.meterID = meterID;
    }
    
    public int getSubID(){
        return subID;
    }
    
    public void setSubID(int subID){
        this.subID = subID;
    }
}
