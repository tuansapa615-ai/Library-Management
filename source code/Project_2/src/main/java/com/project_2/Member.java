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
public class Member {
    private int memberID;
    private String fullName;
    private String address;
    private String email;
    private Date registrationDate;

    public Member() {
    }
    
    public Member(int memberID, String fullName, String address, String email, Date registrationDate) {
        this.memberID = memberID;
        this.fullName = fullName;
        this.address = address;
        this.email = email;
        this.registrationDate = registrationDate;
    }

    public int getMemberID() {
        return memberID;
    }

    public void setMemberID(int memberID) {
        this.memberID = memberID;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }
}
