/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;

import database.DatabaseConnection;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javax.swing.JOptionPane;
import model.Sale;

/**
 * FXML Controller class
 *
 * @author MITUSER-1
 */
   
public class NewProductController implements Initializable {

    @FXML
    private Button btnDashbord;
    @FXML
    private Button btnViewProduct;
    @FXML
    private Button btnNewProduct;
    @FXML
    private Button btnViewSale;
    @FXML
    private Button btnCreateAccount;
    @FXML
    private Button btnAccountSetting;
    @FXML
    private Button btnLogout;
    @FXML
    private TextField txtPrice;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtQuantity;
    @FXML
    private ImageView product_image;
    @FXML
    private Button btnUpload;
    @FXML
    private Button btnSave;
    @FXML
    private ComboBox<String> cmbSize;
    @FXML
    private ComboBox<String> cmbCategory;

    /**
     * Initializes the controller class.
     */
    
    Statement st;
    ResultSet rs;
    Connection con;
    PreparedStatement pst;
     ObservableList<String>categoryList,sizeList;
     
    

    @Override
    public void initialize(URL url, ResourceBundle rb) {

          DatabaseConnection db= new DatabaseConnection();
          try{
          con = db.getConnection();
          fetchCategory();
         }catch(ClassNotFoundException | SQLException ex){
              Logger.getLogger(NewProductController.class.getName()).log(Level.SEVERE, null, ex);
              JOptionPane.showMessageDialog(null, "Failed to load product categories: " + ex.getMessage());
        }
    }    

    @FXML
    private void handleDashbordAction(ActionEvent event) {
    }

    @FXML
    private void handleViewProductAction(ActionEvent event) {
    }

    @FXML
    private void handleNewProductAction(ActionEvent event) {
    }

    @FXML
    private void handleViewSaleAction(ActionEvent event) {
    }

    @FXML
    private void handleCreateAccountAction(ActionEvent event) {
    }

    @FXML
    private void handleAccountSettingAction(ActionEvent event) {
    }

    @FXML
    private void handleLogoutAction(ActionEvent event) {
    }

    @FXML
    private void handleUploadAction(ActionEvent event) {
    }

    @FXML
    private void handleSaveAction(ActionEvent event) {
    }

    @FXML
    private void handleCategoryAction(ActionEvent event) throws SQLException {
        fetchSize();
    }
    
    private void fetchCategory() throws SQLException{
        categoryList =FXCollections.observableArrayList();
        String sql="select distinct category from products";
        st=con.createStatement();
        rs=st.executeQuery(sql);
        while(rs.next()){
            categoryList.add(rs.getString("category"));
           
        }
        cmbCategory.setItems(categoryList);
    }
    
    private void fetchSize() throws SQLException{
         sizeList =FXCollections.observableArrayList();
        String sql="select distinct size from products where category=?";
        pst=con.prepareStatement(sql);
        pst.setString(1, cmbCategory.getSelectionModel().getSelectedItem());
        rs=pst.executeQuery();
        while(rs.next()){
            sizeList.add(rs.getString("size"));
        }
        cmbSize.setItems(sizeList);
    }
}
