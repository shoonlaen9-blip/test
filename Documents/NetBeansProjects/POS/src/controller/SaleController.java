/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;
import database.DatabaseConnection;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Pagination;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Callback;
import javax.swing.JOptionPane;
import model.Product;
import pos.POS;


/**
 * FXML Controller class
 *
 * @author shoon lae nay chi
 */
public class SaleController implements Initializable {

    @FXML
    private Button btnLogout;
    @FXML
    private TextField txtsearch;
    @FXML
    private Button btnRefresh;
    @FXML
    private Label lblName;
    @FXML
    private Label lblDate;
    @FXML
    private Label lblSlipno;
    @FXML
    private TableView<Product> productview;
    @FXML
    private TableColumn<?, ?> colpid;
    @FXML
    private TableColumn<?, ?> colPcate;
    @FXML
    private TableColumn<?, ?> colPname;
    @FXML
    private TableColumn<?, ?> colPsize;
    @FXML
    private TableColumn<?, ?> colPprice;
    @FXML
    private TableColumn<?, ?> colPstock;
    @FXML
    private TableColumn<?, ?> colPimage;
    @FXML
    private TableView<Product> saleView;
    @FXML
    private TableColumn<?, ?> colSname;
    @FXML
    private TableColumn<?, ?> colSsize;
    @FXML
    private TableColumn<?, ?> colSprice;
    @FXML
    private TableColumn<Product,Integer> colSqty;
    @FXML
    private TableColumn<?, ?> colAmount;
    @FXML
    private Label rdPayment;
    @FXML
    private Button btnCart;
    @FXML
    private Button btnPrint;
    @FXML
    private Button btnClear;
    @FXML
    private TextField txtTotal;
    @FXML
    private TextField txtReceive;
    @FXML
    private TextField txtChange;
    @FXML
    private Pagination pagination;
    @FXML
    private RadioButton rdCash;
    @FXML
    private RadioButton rdPay;
    
    private static final int perpage=20;

    
   Connection con;
   ResultSet rs;
   PreparedStatement pst;
     public static String username="";
    Statement st;
    public static ObservableList<Product> productList,cartList;
    public static String payment;
    public static int total;
    public static int receive;
    public static int change;
    public static String slipno;
   //int total=0;
  
   
    @Override
    public void initialize(URL url, ResourceBundle rb) {
     DatabaseConnection db = new DatabaseConnection();
        try{
          con = db.getConnection();
          String name=LoginController.username;
          lblName.setText(name);
          LocalDate today=LocalDate.now();
          lblDate.setText(today.toString());
          initSlipCount();
          initcolumn();
          initProductList();
          saleColumnInit();
          qtyUpdate();
          remove();
          slipno = lblSlipno.getText();
          
          
          
          
      }catch(Exception ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Failed to initialize the sale screen: " + ex.getMessage());
        }
    }    

    @FXML
    private void handleLogoutAction(ActionEvent event) throws IOException {
         Stage stage=POS.stage;
         Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
         Scene scene = new Scene(root);
         stage.setScene(scene);
         stage.show();
    }

    @FXML
    private void handleSearchAction(ActionEvent event) throws SQLException {
        if(txtsearch.getText().isEmpty())
        JOptionPane.showMessageDialog(null,"Please enter search name");
        else{
            productList.clear();
            String sname=txtsearch.getText();
            String sql="select * from products where product_name like ?";
            pst=con.prepareStatement(sql);
            pst.setString(1,txtsearch.getText()+"%");
            rs=pst.executeQuery();
       while(rs.next()){
            String img_name=rs.getString("image");
            File file=new File("C:\\Users\\MITUSER-1\\Documents\\NetBeansProjects\\POS\\src\\images\\"+img_name);
            Image img=new Image(file.toURI().toString());
            ImageView img_view=new ImageView(img);
            img_view.setFitWidth(70);
            img_view.setFitHeight(70);
            img_view.setPreserveRatio(true);
                    
            
            
            productList.add(new Product(rs.getInt("product_id"),rs.getString("category"),rs.getString("product_name"),rs.getString("size"),rs.getInt("stock_qty"),rs.getInt("price"),img_view));
            
        } 
            setupPagination();
            
            
        }
        
    }

    @FXML
    private void handleReceiveAction(KeyEvent event) {
    }

    @FXML
    private void handleCartAction(ActionEvent event) {
       Product p= productview.getSelectionModel().getSelectedItem();
       if(p==null)
           JOptionPane.showMessageDialog(null," Please select item from product view!");
       else{
           String input = JOptionPane.showInputDialog("enter quantity");
           if(input == null)
               return;
           int qty;
           try{
               qty = Integer.parseInt(input.trim());
           }catch(NumberFormatException ex){
               JOptionPane.showMessageDialog(null, "Please enter a valid whole number for quantity.");
               return;
           }
           if(qty <= 0){
               JOptionPane.showMessageDialog(null, "Quantity must be greater than zero.");
               return;
           }
           btnPrint.setDisable(false);
           int amount = p.getPrice() * qty;
      
           cartList.add(new Product(p.getName(),p.getSize(),qty,p.getPrice(),amount));
           saleView.setItems(cartList);
           if(txtTotal.getText().isEmpty())
              txtTotal.setText(String.valueOf(amount));
           else{
              txtTotal.setText(String.valueOf(Integer.parseInt(txtTotal.getText())+ amount));
               
           }
       }
           
           
        
    }

    @FXML
    private void handlePrintAction(ActionEvent event) {
        if(!rdCash.isSelected()&& !rdPay.isSelected())
            JOptionPane.showMessageDialog(null, "Please select payment type");
        else{
            if(rdPay.isSelected()){
                txtReceive.setEditable(false);
                txtReceive.setText(txtTotal.getText());
                txtChange.setText("0");
                  btnClear.setDisable(false);
            }
            else{
                txtReceive.setEditable(true);
               
                payment="cash";
                if(txtReceive.getText().isEmpty()) 
                    JOptionPane.showMessageDialog(null, "Please enter received amount!");
                else if(Integer.parseInt(txtReceive.getText()) < Integer.parseInt(txtTotal.getText()))
                    JOptionPane.showMessageDialog(null, "Please enter received amount greater than total amount!");
                else{
                    int change_amount = Integer.parseInt(txtReceive.getText())-Integer.parseInt(txtTotal.getText());
                    txtChange.setText(String.valueOf(change_amount));
                    btnClear.setDisable(false);
                    
                }
                
            }
            
            
        }
    }

    @FXML
    private void handleRefreshAction(ActionEvent event) throws Exception {
        productList.clear();
        initProductList();
        initcolumn();
        txtsearch.setText("");
        productview.setItems(productList);
        
        
        
    }

    @FXML
    private void handleClearAction(ActionEvent event) throws SQLException, IOException, Exception {
        int cashier_id = LoginController.cashier_id;
        total=Integer.parseInt(txtTotal.getText());
        receive=Integer.parseInt(txtReceive.getText());
        change=Integer.parseInt(txtChange.getText());
        
        LocalDate today= LocalDate.now();
        String sql="insert into sales (user_id,sale_date,payment,total_amount) values(?,?,?,?)";
        pst = con.prepareStatement(sql);
        pst.setInt(1, cashier_id);
        pst.setString(2,String.valueOf(today));
         pst.setString(3,payment);
          pst.setInt(4,Integer.parseInt(txtTotal.getText()));
          pst.executeUpdate();
          
          String sql1= " select max(sale_id) as orderid from sales";
          st=con.createStatement();
          rs= st.executeQuery(sql1);
          int order_id =0;
          if(rs.next())
           order_id = rs.getInt("orderid");
          
          for(Product p: cartList){
              String sql2 = "insert into sale_detail(order_id,product_id,qty) values(?,?,?)";
              pst = con.prepareStatement(sql2);
              pst.setInt(1, order_id);
              pst.setInt(2, p.getProduct_id());
              pst.setInt(3, p.getQty());
              pst.executeUpdate();
          }
              int yesno = JOptionPane.showConfirmDialog(null,"Take voucher");
              if(yesno ==0){
                  
                Parent root = FXMLLoader.load(getClass().getResource("/view/Voucher.fxml"));    
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
            }
              else if(yesno==1){
                  cartList.removeAll(cartList);
                  txtTotal.setText("");
                  txtReceive.setText("");
                  txtChange.setText("");
                  btnPrint.setDisable(true);
                  btnClear.setDisable(true);
                  if(rdPay.isScaleShape())
                      rdPay.setSelected(false);
                  else
                      rdCash.setSelected(false);
                      initSlipCount();
              }
              
    }
    
    public void initSlipCount() throws Exception{
        
        String sql="select count(*) as total from sales";
        st=con.createStatement();
        rs= st.executeQuery(sql);
        if(rs.next()){
        int count=rs.getInt("total");
          count++;
          lblSlipno.setText("000"+count);
        }
              
        
    }
    private void initProductList()throws Exception{
        productList=FXCollections.observableArrayList();
        String sql="select * from products";
        st=con.createStatement();
        rs=st.executeQuery(sql);
        while(rs.next()){
            String img_name=rs.getString("image");
            File file=new File("C:\\Users\\shoon lae nay chi\\Documents\\NetBeansProjects\\POS\\src\\images\\"+img_name);
            Image img=new Image(file.toURI().toString());
            ImageView img_view=new ImageView(img);
            img_view.setFitWidth(70);
            img_view.setFitHeight(70);
            img_view.setPreserveRatio(true);
                    
            
            
            productList.add(new Product(rs.getInt("product_id"),rs.getString("category"),rs.getString("product_name"),rs.getString("size"),rs.getInt("stock_qty"),rs.getInt("price"),img_view));
            System.out.println(rs.getString("product_name"));
        } 
          setupPagination();
       
    }
      public void initcolumn(){
          colpid.setCellValueFactory(new PropertyValueFactory("product_id"));
          colPcate.setCellValueFactory(new PropertyValueFactory("category"));
          colPname.setCellValueFactory(new PropertyValueFactory("name"));
          colPsize.setCellValueFactory(new PropertyValueFactory("size"));
          colPstock.setCellValueFactory(new PropertyValueFactory("qty"));
          colPprice.setCellValueFactory(new PropertyValueFactory("price"));
          colPimage.setCellValueFactory(new PropertyValueFactory("img"));
       
    }
      
      private void setupPagination(){
          int pageCount = (int) Math.ceil((double) productList.size() / perpage);
          pagination.setPageCount(pageCount);
          pagination.setCurrentPageIndex(0);
          pagination.setPageFactory(this::createPage);
          
      }
      
      private Node createPage(int pageIndex){
          int fromIndex = pageIndex * perpage;
          int toIndex = Math.min(fromIndex+perpage,productList.size());
          productview.setItems(FXCollections.observableArrayList(productList.subList(fromIndex, toIndex)));
          return productview;
          
      }
      
      private void saleColumnInit(){
          colSname.setCellValueFactory(new PropertyValueFactory("name"));
          colSsize.setCellValueFactory(new PropertyValueFactory("size"));
          colSqty.setCellValueFactory(new PropertyValueFactory("qty"));
          colSprice.setCellValueFactory(new PropertyValueFactory("price"));
          colAmount.setCellValueFactory(new PropertyValueFactory("amount"));
          cartList=FXCollections.observableArrayList();
          
      }
      
      private void qtyUpdate(){
          colSqty.setCellFactory(column->new TableCell<Product,Integer>(){
              private final Button btnInc = new Button("+");
              private final Button btnDec = new Button("-");
              private final Label lblQty = new Label();
              private final Label lbl1 = new Label("");
              private final Label lbl2 = new Label("");
              private final HBox hbox= new HBox(6,btnDec,lbl1,lblQty,lbl2,btnInc);
              {
                  hbox.setAlignment(Pos.CENTER);
                  btnInc.setStyle("-fx-background-color: darkblue; -fx-text-fill: white;");
                  btnDec.setStyle("-fx-background-color: darkblue; -fx-text-fill: white;");
                  
                  btnInc.setOnAction(e->{
                     Product p = getTableView().getItems().get(getIndex());
                     p.setQty(p.getQty()+1);
                     p.setAmount(p.getPrice()* p.getQty());
                     lblQty.setText(String.valueOf(p.getQty()));
                     int index = cartList.indexOf(p);
                     cartList.set(index,p );
                     int total=0;
                     for(Product pc:cartList){
                         total+= pc.getAmount();
                         
                     }
                     txtTotal.setText(String.valueOf(total));
                     
                  });
                  
              
                     
                btnDec.setOnAction(e->{
                   Product p = getTableView().getItems().get(getIndex());
                   if(p.getQty()>1){
                     p.setQty(p.getQty()-1);
                     p.setAmount(p.getPrice()* p.getQty());
                     lblQty.setText(String.valueOf(p.getQty()));
                     int index = cartList.indexOf(p);
                     cartList.set(index,p );
                     int total=0;
                     for(Product pc:cartList){
                         total+= pc.getAmount();
                     }
                     txtTotal.setText(String.valueOf(total));
                   }
                   
                  });
         
              }
              
              @Override
              protected void updateItem(Integer qty,boolean empty){
                  super.updateItem(qty,empty);
                  if(empty || qty == null){
                      setGraphic(null);
                      
                  }
                  else{
                      Product product = getTableView().getItems().get(getIndex());
                      lblQty.setText(String.valueOf(product.getQty()));
                      setGraphic(hbox);
                  }
              }  
              
          });
          
      }
        private void remove(){
                TableColumn<Product, Void> colSection = new TableColumn<>("Action");

                Callback<TableColumn<Product, Void>, TableCell<Product, Void>> cellFactory = new Callback<>() {
                @Override
                public TableCell<Product, Void> call(final TableColumn<Product, Void> param) {
                final TableCell<Product, Void> cell = new TableCell<>() {
                    private Button btnremove = new Button("Remove");
                        {
                           btnremove.setStyle("-fx-background-color: darkblue; -fx-text-fill: white;");
                           btnremove.setOnAction(event->{
                           Product p = getTableView().getItems().get(getIndex());
                           getTableView().getItems().remove(p);
                           cartList.remove(p);//remove from UI
                           int total =0;
                           for(Product pd :cartList)
                               total+=pd.getAmount();
                           
                              txtTotal.setText(String.valueOf(total));
                              
                           });
                        }
                @Override        
                public void updateItem(Void item,boolean empty){
                super.updateItem(item,empty);
                if(empty)
                    setGraphic(null);
                else
                    setGraphic(btnremove);
                }
                };
                    return cell;
                }
             
                
      };
                colSection.setCellFactory(cellFactory);
                saleView.getColumns().add(colSection);  
      }
}
                

