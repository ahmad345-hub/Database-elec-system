/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Entities;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
/**
 *
 * @author Admin
 */
public class Meter {
    int id;
    String type;
    double prev;
    double curr;
    String status;
    int subID;
    ObservableList<Integer> bills=FXCollections.observableArrayList();
    
    public void addBill(int id){
        bills.add(id);
    }
    public Meter(int id, String type, double prev, double curr, String status, int subID) {
        this.id = id;
        this.type = type;
        this.prev = prev;
        this.curr = curr;
        this.status = status;
        this.subID = subID;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getPrev() {
        return prev;
    }

    public void setPrev(double prev) {
        this.prev = prev;
    }

    public double getCurr() {
        return curr;
    }

    public void setCurr(double curr) {
        this.curr = curr;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getSubID() {
        return subID;
    }

    public void setSubID(int subID) {
        this.subID = subID;
    }
    
    
}
