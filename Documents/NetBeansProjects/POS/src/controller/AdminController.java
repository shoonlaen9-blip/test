/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;

import database.DatabaseConnection;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Sale;
import pos.POS;
import security.AuthSession;
import security.AuthSession.Role;
        /*
 * FXML Controller class
 *
 * @author MITUSER-1
 */
public class AdminController implements Initializable {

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
    private BarChart<?, ?> barchart;
    @FXML
    private Label lbTotalProduct;
    @FXML
    private Label lblAdminName;
    @FXML
    private Label lblAmonut;
    @FXML
    private Label lblTrendProduct;
    
    Statement st;
    ResultSet rs;
    Connection con;
    ObservableList<Sale>saleList;
    PreparedStatement pst;
     Parent root;
    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        AuthSession.requireRole(Role.ADMIN);
        DatabaseConnection db= new DatabaseConnection();
          try{
          con = db.getConnection();
          lblAdminName.setText("Admin:" + AuthSession.getUsername());
          lblAmonut.setText(String.valueOf(fetchSaleAmount()));
          lbTotalProduct.setText(String.valueOf(fetchTotalProduct()));
          lblTrendProduct.setText(String.valueOf(fetchTrendProduct()));
          fetchSaleRecord();
          barchart.setTitle("Sale Information");
          XYChart.Series series = new XYChart.Series<>();
          series.setName("January 2026");
          for(Sale s :saleList){
          series.getData().add(new XYChart.Data<>(s.getSdate(),s.getTotal()));
          }
          barchart.getData().add(series);
          
      }catch(ClassNotFoundException ex){
        System.out.println(ex.toString());
    }   catch (SQLException ex) { 
            Logger.getLogger(AdminController.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }

    @FXML
    private void handleDashbordAction(ActionEvent event) throws IOException {
         root = FXMLLoader.load(getClass().getResource(""));
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }

    @FXML
    private void handleViewProductAction(ActionEvent event) throws IOException {
         root = FXMLLoader.load(getClass().getResource("/view/ViewProduct.fxml"));
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }

    @FXML
    private void handleNewProductAction(ActionEvent event) throws IOException {
         root = FXMLLoader.load(getClass().getResource("/view/NewProduct.fxml"));
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }

    @FXML
    private void handleViewSaleAction(ActionEvent event) throws IOException {
         root = FXMLLoader.load(getClass().getResource("/view/ViewSale.fxml"));
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }

    @FXML
    private void handleCreateAccountAction(ActionEvent event) throws IOException {
         root = FXMLLoader.load(getClass().getResource("/view/CreateAccount.fxml"));
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }

    @FXML
    private void handleAccountSettingAction(ActionEvent event) throws IOException {
         root = FXMLLoader.load(getClass().getResource("/view/AccountSetting.fxml"));
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }

    @FXML
    private void handleLogoutAction(ActionEvent event) throws IOException {
         root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
                AuthSession.clear();
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }
    
    private int fetchSaleAmount() throws SQLException{
       LocalDate today= LocalDate.now();
       String sql ="select sum(total_amount) as total_amount from sales where sale_date =?";
       pst = con.prepareStatement(sql);
       pst.setString(1,today.toString());
       rs = pst.executeQuery();
       if(rs.next())
           return rs.getInt("total_amount");
       return 0;
    }
    
    private int fetchTotalProduct() throws SQLException{
        String sql = "select count(*)as total_product from products";
       st = con.createStatement();
       rs=st.executeQuery(sql);
       if(rs.next())
         return rs.getInt("total_product");
       return 0;
    }
    
    private String fetchTrendProduct() throws SQLException{
        String sql="SELECT product_name FROM products where product_id=(SELECT product_id from sale_detail GROUP BY product_id ORDER BY SUM(qty) DESC LIMIT 1)";
        st=con.createStatement();
        rs=st.executeQuery(sql);
        if(rs.next())
            return rs.getString("product_name");
        return null;
    }
     private void fetchSaleRecord() throws SQLException{
         saleList=FXCollections.observableArrayList();
         String sql="select sale_date,sum(total_amount)as total from sales group by sale_date";
         st=con.createStatement();
         rs=st.executeQuery(sql);
         while(rs.next()){
             saleList.add(new Sale(rs.getString("sale_date"),rs.getInt("total")));
             
         }
         
                 
     }
    
    
}
