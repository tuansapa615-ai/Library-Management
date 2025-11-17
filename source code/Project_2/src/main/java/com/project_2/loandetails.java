/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.project_2;

/**
 *
 * @author acer
 */
public class loandetails {
    private int loanDetailId;
    private int loanId;
    private int bookId;
    private String bookTitle;

    public loandetails(int loanDetailId, int loanId, int bookId, String bookTitle) {
        this.loanDetailId = loanDetailId;
        this.loanId = loanId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }
    
    

    public loandetails(int loanDetailId, int loanId, int bookId) {
        this.loanDetailId = loanDetailId;
        this.loanId = loanId;
        this.bookId = bookId;
    }

    public int getLoanDetailId() {
        return loanDetailId;
    }

    public void setLoanDetailId(int loanDetailId) {
        this.loanDetailId = loanDetailId;
    }

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }
    
    
}
