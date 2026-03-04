/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import javafx.scene.image.ImageView;

/**
 *
 * @author MITUSER-1
 */
public class Product {
    private int product_id;
    private String category;
    private String name;
    private String size;
    private int qty;
    private int price;
    private ImageView img;
    private int amount;

    public Product(String name, String size, int product_id, int qty, int price) {
        this.product_id = product_id;
        this.name = name;
        this.size = size;
        this.qty = qty;
        this.price = price;
        this.amount = amount;
    }

    public Product(int product_id, String category, String name, String size, int qty, int price, ImageView img) {
        this.product_id = product_id;
        this.category = category;
        this.name = name;
        this.size = size;
        this.qty = qty;
        this.price = price;
        this.img = img;
    }

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

   

    public void setName(String name) {
        this.name = name;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public ImageView getImg() {
        return img;
    }

    public void setImg(ImageView img) {
        this.img = img;
    }
    
     public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
           
    
}
