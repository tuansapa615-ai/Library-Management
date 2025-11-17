/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.project_2;

import java.sql.Date;

/**
 *
 * @author acer
 */
public class returns {

    
    private int ReturnID;
    private Float FineAmount;
    private int LateDays;
    private Date ReturnDate;
    private int LoanDetailID;

    public returns(int ReturnID, Float FineAmount, int LateDays, Date ReturnDate, int LoanDetailID) {
        this.ReturnID = ReturnID;
        this.FineAmount = FineAmount;
        this.LateDays = LateDays;
        this.ReturnDate = ReturnDate;
        this.LoanDetailID = LoanDetailID;
    }

    public int getLateDays() {
        return LateDays;
    }

    public void setLateDays(int LateDays) {
        this.LateDays = LateDays;
    }

    public int getReturnID() {
        return ReturnID;
    }

    public void setReturnID(int ReturnID) {
        this.ReturnID = ReturnID;
    }

    public Float getFineAmount() {
        return FineAmount;
    }

    public void setFineAmount(Float FineAmount) {
        this.FineAmount = FineAmount;
    }

    public Date getReturnDate() {
        return ReturnDate;
    }

    public void setReturnDate(Date ReturnDate) {
        this.ReturnDate = ReturnDate;
    }

    public int getLoanDetailID() {
        return LoanDetailID;
    }

    public void setLoanDetailID(int LoanDetailID) {
        this.LoanDetailID = LoanDetailID;
    }
    
    
    
}
