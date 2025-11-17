/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.project_2;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 *
 * @author acer
 */
public class Book {
    private int BookID;
    private String Title;
    private String Author;
    private String Publisher;
    private int PublishYear;
    private int Quantity;
    private int CategoryID;
    private String CategoryName;
    private Category category;
    private BooleanProperty selected;
    
    public Category getCategory() {
    return this.category;
}
    public Book() {
    }

    public String getCategoryName() {
        return CategoryName;
    }

    public void setCategoryName(String CategoryName) {
        this.CategoryName = CategoryName;
    }

    public Book(int BookID, String Title, String Author, String Publisher, int PublishYear, int Quantity, int CategoryID, String CategoryName, Category category, BooleanProperty selected) {
        this.BookID = BookID;
        this.Title = Title;
        this.Author = Author;
        this.Publisher = Publisher;
        this.PublishYear = PublishYear;
        this.Quantity = Quantity;
        this.CategoryID = CategoryID;
        this.CategoryName = CategoryName;
        this.category = category;
        this.selected = selected;
    }
    public Book(int BookID, String Title, String Author, String Publisher, int PublishYear, int Quantity, String CategoryName, Category category) {
    this.BookID = BookID;
    this.Title = Title;
    this.Author = Author;
    this.Publisher = Publisher;
    this.PublishYear = PublishYear;
    this.Quantity = Quantity;
    this.CategoryName = CategoryName;
    this.category = category;
    this.selected = new SimpleBooleanProperty(false);
}

    public boolean isSelected() {
        return selected.get();
    }

    public BooleanProperty selectedProperty() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    public int getBookID() {
        return BookID;
    }

    public void setBookID(int BookID) {
        this.BookID = BookID;
    }

    public String getTitle() {
        return Title;
    }

    public void setTitle(String Title) {
        this.Title = Title;
    }

    public String getAuthor() {
        return Author;
    }

    public void setAuthor(String Author) {
        this.Author = Author;
    }

    public String getPublisher() {
        return Publisher;
    }

    public void setPublisher(String Publisher) {
        this.Publisher = Publisher;
    }

    public int getPublishYear() {
        return PublishYear;
    }

    public void setPublishYear(int PublishYear) {
        this.PublishYear = PublishYear;
    }

    public int getQuantity() {
        return Quantity;
    }

    public void setQuantity(int Quantity) {
        this.Quantity = Quantity;
    }

    public int getCategoryID() {
        return CategoryID;
    }

    public void setCategoryID(int CategoryID) {
        this.CategoryID = CategoryID;
    }

}
