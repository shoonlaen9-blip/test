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
import javafx.scene.layout.AnchorPane;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Product;
import pos.POS;

/**
 * FXML Controller class
 *
 * @author MITUSER-1
 */
public class VoucherController implements Initializable {

    @FXML
    private AnchorPane voucherPane;
    @FXML
    private Label lblSlip;
    @FXML
    private Label lblCname;
    @FXML
    private Label lblDate;
    @FXML
    private TableView<Product> tbView;
    @FXML
    private TableColumn<?, ?> colName;
    @FXML
    private TableColumn<?, ?> colSize;
    @FXML
    private TableColumn<?, ?> colPrice;
    @FXML
    private TableColumn<?, ?> colQty;
    @FXML
    private TableColumn<?, ?> colAmount;
    @FXML
    private Label lblTotal;
    @FXML
    private Label lblReceive;
    @FXML
    private Label lblTax;
    @FXML
    private Label lblChange;
    @FXML
    private Label lblPayment;
    @FXML
    private Button btnBack;
    @FXML
    private Button btnPrint;
    
   
    ObservableList<Product> vList;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
      
            LocalDate today = LocalDate.now();
            lblDate.setText(lblDate.getText()+today.toString());
            lblSlip.setText(lblSlip.getText()+SaleController.slipno);
            lblCname.setText(lblCname.getText()+LoginController.username);
            lblTotal.setText(lblTotal.getText()+String.valueOf(SaleController.total));
            lblReceive.setText(lblReceive.getText()+String.valueOf(SaleController.receive));
            lblChange.setText(lblChange.getText()+String.valueOf(SaleController.change));
            lblPayment.setText(lblPayment.getText()+SaleController.payment);
            voucherColumnInit();
            
           
       
    }    

    @FXML
    private void handleBackAction(ActionEvent event) throws IOException {
        
          Parent root = FXMLLoader.load(getClass().getResource("/view/Sale.fxml"));    
                Scene scene = new Scene(root);
                Stage stage= POS.stage;
                stage.setScene(scene);
                stage.show();
    }

    @FXML
    private void handlePrintAction(ActionEvent event) {
        Printer printer = Printer.getDefaultPrinter();
        if (printer == null){
            System.out.println("No printers installed.");
            return;
        }
        PrinterJob job = PrinterJob.createPrinterJob(printer);
        if(job == null){
            System.out.println("Unable to create a printer job.");
            return;
        }
        if(!job.showPrintDialog(voucherPane.getScene().getWindow()))
            return;
        boolean success = job.printPage(voucherPane);
        if(success){
            job.endJob();
            System.out.println("Voucher Printed successfully");
        }
        else
            System.out.println("Printing failed");
    }
    private void voucherColumnInit(){
          colName.setCellValueFactory(new PropertyValueFactory("name"));
          colSize.setCellValueFactory(new PropertyValueFactory("size"));
          colPrice.setCellValueFactory(new PropertyValueFactory("price"));
          colQty.setCellValueFactory(new PropertyValueFactory("qty"));
          colAmount.setCellValueFactory(new PropertyValueFactory("amount"));
          tbView.setItems(SaleController.cartList);

  
      }
     
}
