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
import java.util.HashMap;
import java.util.Map;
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
import security.AuthSession;
import security.AuthSession.Role;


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
    private final Map<Integer, Integer> availableStock = new HashMap<>();
   //int total=0;
  
   
    @Override
    public void initialize(URL url, ResourceBundle rb) {
     AuthSession.requireRole(Role.STAFF);
     DatabaseConnection db = new DatabaseConnection();
        try{
          con = db.getConnection();
          String name = AuthSession.getUsername();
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
          
          
          
          
      }catch(ClassNotFoundException ex){
          System.out.println("connection error!");
      } catch (Exception ex) {
            System.out.println(ex.toString());
        }
    }    

    @FXML
    private void handleLogoutAction(ActionEvent event) throws IOException {
         Stage stage=POS.stage;
         Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
         AuthSession.clear();
         Scene scene = new Scene(root);
         stage.setScene(scene);
         stage.show();
    }

    @FXML
    private void handleSearchAction(ActionEvent event) throws SQLException {
        String searchName = txtsearch.getText().trim();
        if (searchName.isEmpty()) {
            JOptionPane.showMessageDialog(null,"Please enter search name");
        } else if (searchName.length() > 128) {
            JOptionPane.showMessageDialog(null, "Search name is too long");
        } else {
            productList.clear();
            String sql="select * from products where product_name like ? escape '!'";
            pst=con.prepareStatement(sql);
            pst.setString(1, escapeLike(searchName) + "%");
            rs=pst.executeQuery();
            while(rs.next()){
                ImageView imageView = createProductImageView(rs.getString("image"));
                productList.add(new Product(rs.getInt("product_id"),rs.getString("category"),rs.getString("product_name"),rs.getString("size"),rs.getInt("stock_qty"),rs.getInt("price"),imageView));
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
           if (p.getPrice() <= 0 || p.getQty() <= 0) {
               JOptionPane.showMessageDialog(null, "This product is not available for sale");
               return;
           }
           String input = JOptionPane.showInputDialog("enter quantity");
           if (input == null) {
               return;
           }
           int qty;
           try {
               qty = Integer.parseInt(input);
           } catch (NumberFormatException exception) {
               JOptionPane.showMessageDialog(null, "Quantity must be a whole number");
               return;
           }
           int quantityAlreadyInCart = quantityInCart(p.getProduct_id());
           if (qty <= 0 || qty > p.getQty() - quantityAlreadyInCart) {
               JOptionPane.showMessageDialog(null, "Quantity must be between 1 and available stock");
               return;
           }
           int amount;
           try {
               amount = Math.multiplyExact(p.getPrice(), qty);
           } catch (ArithmeticException exception) {
               JOptionPane.showMessageDialog(null, "Quantity is too large");
               return;
           }

           Product cartProduct = new Product(
                   p.getProduct_id(), p.getCategory(), p.getName(), p.getSize(),
                   qty, p.getPrice(), p.getImg());
           cartProduct.setAmount(amount);
           availableStock.put(p.getProduct_id(), p.getQty());
           cartList.add(cartProduct);
           btnPrint.setDisable(false);
           saleView.setItems(cartList);
           if(txtTotal.getText().isEmpty()) {
              txtTotal.setText(String.valueOf(amount));
           } else {
               try {
                   txtTotal.setText(String.valueOf(
                           Math.addExact(Integer.parseInt(txtTotal.getText()), amount)));
               } catch (ArithmeticException exception) {
                   cartList.remove(cartProduct);
                   JOptionPane.showMessageDialog(null, "Cart total is too large");
               }
           }
       }
           
           
        
    }

    @FXML
    private void handlePrintAction(ActionEvent event) {
        if (cartList.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please add an item to the cart");
        } else if(!rdCash.isSelected()&& !rdPay.isSelected()) {
            JOptionPane.showMessageDialog(null, "Please select payment type");
        } else {
            if(rdPay.isSelected()){
                payment = "pay";
                txtReceive.setEditable(false);
                txtReceive.setText(txtTotal.getText());
                txtChange.setText("0");
                btnClear.setDisable(false);
            } else {
                txtReceive.setEditable(true);
                payment="cash";
                if(txtReceive.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please enter received amount!");
                } else {
                    try {
                        int receivedAmount = Integer.parseInt(txtReceive.getText());
                        int totalAmount = Integer.parseInt(txtTotal.getText());
                        if (receivedAmount < totalAmount) {
                            JOptionPane.showMessageDialog(
                                    null, "Please enter received amount greater than total amount!");
                            return;
                        }
                        txtChange.setText(String.valueOf(receivedAmount - totalAmount));
                        btnClear.setDisable(false);
                    } catch (NumberFormatException exception) {
                        JOptionPane.showMessageDialog(null, "Received amount must be a whole number");
                    }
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
    private void handleClearAction(ActionEvent event) throws IOException {
        if (cartList.isEmpty() || payment == null || txtTotal.getText().isEmpty()
                || txtReceive.getText().isEmpty() || txtChange.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Complete the payment before saving the sale");
            return;
        }
        try {
            total = Integer.parseInt(txtTotal.getText());
            receive = Integer.parseInt(txtReceive.getText());
            change = Integer.parseInt(txtChange.getText());
            if (total <= 0 || receive < total || change != receive - total) {
                JOptionPane.showMessageDialog(null, "Payment amounts are invalid");
                return;
            }
            saveSale(AuthSession.getUserId(), LocalDate.now());
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(null, "Payment amounts must be whole numbers");
            return;
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(null, "The sale could not be saved");
            return;
        }

              int yesno = JOptionPane.showConfirmDialog(null,"Take voucher");
              if(yesno ==0){
                  
                Parent root = FXMLLoader.load(getClass().getResource("/view/Voucher.fxml"));    
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
            }
              else {
                  cartList.removeAll(cartList);
                  availableStock.clear();
                  txtTotal.setText("");
                  txtReceive.setText("");
                  txtChange.setText("");
                  txtReceive.setEditable(true);
                  btnPrint.setDisable(true);
                  btnClear.setDisable(true);
                  rdPay.setSelected(false);
                  rdCash.setSelected(false);
                  payment = null;
                  try {
                      initSlipCount();
                  } catch (Exception exception) {
                      JOptionPane.showMessageDialog(null, "The next slip number is unavailable");
                  }
              }
    }

    private void saveSale(int cashierId, LocalDate saleDate) throws SQLException {
        boolean originalAutoCommit = con.getAutoCommit();
        con.setAutoCommit(false);
        try {
            int orderId;
            String saleSql = "insert into sales (user_id,sale_date,payment,total_amount) "
                    + "values(?,?,?,?)";
            try (PreparedStatement saleStatement = con.prepareStatement(
                    saleSql, Statement.RETURN_GENERATED_KEYS)) {
                saleStatement.setInt(1, cashierId);
                saleStatement.setString(2, saleDate.toString());
                saleStatement.setString(3, payment);
                saleStatement.setInt(4, total);
                saleStatement.executeUpdate();
                try (ResultSet generatedKeys = saleStatement.getGeneratedKeys()) {
                    if (!generatedKeys.next()) {
                        throw new SQLException("Sale ID was not generated");
                    }
                    orderId = generatedKeys.getInt(1);
                }
            }

            String stockSql = "update products set stock_qty=stock_qty-? "
                    + "where product_id=? and stock_qty>=?";
            String detailSql = "insert into sale_detail(order_id,product_id,qty) values(?,?,?)";
            try (PreparedStatement stockStatement = con.prepareStatement(stockSql);
                    PreparedStatement detailStatement = con.prepareStatement(detailSql)) {
                for (Product product : cartList) {
                    stockStatement.setInt(1, product.getQty());
                    stockStatement.setInt(2, product.getProduct_id());
                    stockStatement.setInt(3, product.getQty());
                    if (stockStatement.executeUpdate() != 1) {
                        throw new SQLException("Insufficient product stock");
                    }

                    detailStatement.setInt(1, orderId);
                    detailStatement.setInt(2, product.getProduct_id());
                    detailStatement.setInt(3, product.getQty());
                    detailStatement.executeUpdate();
                }
            }
            con.commit();
        } catch (SQLException exception) {
            con.rollback();
            throw exception;
        } finally {
            con.setAutoCommit(originalAutoCommit);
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
            ImageView imageView = createProductImageView(rs.getString("image"));
            productList.add(new Product(rs.getInt("product_id"),rs.getString("category"),rs.getString("product_name"),rs.getString("size"),rs.getInt("stock_qty"),rs.getInt("price"),imageView));
        }
          setupPagination();
    }

    private static String escapeLike(String value) {
        return value.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private ImageView createProductImageView(String imageName) {
        ImageView imageView = new ImageView();
        if (imageName == null || imageName.isBlank() || imageName.contains("/")
                || imageName.contains("\\") || imageName.contains("..")) {
            return imageView;
        }
        URL imageResource = getClass().getResource("/images/" + imageName);
        if (imageResource != null) {
            imageView.setImage(new Image(imageResource.toExternalForm()));
        }
        imageView.setFitWidth(70);
        imageView.setFitHeight(70);
        imageView.setPreserveRatio(true);
        return imageView;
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
                     Integer stock = availableStock.get(p.getProduct_id());
                     if (stock == null || quantityInCart(p.getProduct_id()) >= stock) {
                         JOptionPane.showMessageDialog(null, "No more stock is available");
                         return;
                     }
                     p.setQty(p.getQty()+1);
                     try {
                         p.setAmount(Math.multiplyExact(p.getPrice(), p.getQty()));
                     } catch (ArithmeticException exception) {
                         p.setQty(p.getQty() - 1);
                         JOptionPane.showMessageDialog(null, "Cart total is too large");
                         return;
                     }
                     lblQty.setText(String.valueOf(p.getQty()));
                     int index = cartList.indexOf(p);
                     cartList.set(index,p );
                     try {
                         txtTotal.setText(String.valueOf(calculateCartTotal()));
                     } catch (ArithmeticException exception) {
                         p.setQty(p.getQty() - 1);
                         p.setAmount(p.getPrice() * p.getQty());
                         lblQty.setText(String.valueOf(p.getQty()));
                         cartList.set(index, p);
                         JOptionPane.showMessageDialog(null, "Cart total is too large");
                     }
                  });
                  
              
                     
                btnDec.setOnAction(e->{
                   Product p = getTableView().getItems().get(getIndex());
                   if(p.getQty()>1){
                     p.setQty(p.getQty()-1);
                     p.setAmount(p.getPrice()* p.getQty());
                     lblQty.setText(String.valueOf(p.getQty()));
                     int index = cartList.indexOf(p);
                     cartList.set(index,p );
                     txtTotal.setText(String.valueOf(calculateCartTotal()));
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

      private int quantityInCart(int productId) {
          int quantity = 0;
          for (Product product : cartList) {
              if (product.getProduct_id() == productId) {
                  quantity = Math.addExact(quantity, product.getQty());
              }
          }
          return quantity;
      }

      private int calculateCartTotal() {
          int cartTotal = 0;
          for (Product product : cartList) {
              cartTotal = Math.addExact(cartTotal, product.getAmount());
          }
          return cartTotal;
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
                
