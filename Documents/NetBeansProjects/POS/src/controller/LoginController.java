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
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.application.Platform;
import javafx.scene.layout.AnchorPane;
import javafx.stage.StageStyle;
import util.Dialogs;
import util.SceneNavigator;

/**
 * FXML Controller class
 *
 * @author shoon lae nay chi
 */
public class LoginController implements Initializable {

    @FXML
    private TextField txtuser;
    @FXML
    private PasswordField txtpsw;
    @FXML
    private Button btnLogin;
    @FXML
    private RadioButton rdAdmin;
    @FXML
    private ToggleGroup rduserType;
    @FXML
    private RadioButton rdStaff;
    @FXML
    private Button btnClose;

   

    /**
     * Initializes the controller class.
     */
    
  Connection con;
  ResultSet rs;
  PreparedStatement pst;
  public static String username="";
  public static int cashier_id;
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try{
            con = DatabaseConnection.connect();
        }catch(ClassNotFoundException ex){
            System.out.println("Connection error");
        }
            
    }    

    @FXML
    private void handleLoginAction(ActionEvent event) throws SQLException, IOException {
        if(txtuser.getText().isEmpty())
            Dialogs.message("Please Enter username");
        else if(txtpsw.getText().isEmpty())
            Dialogs.message("Please enter password");
        else if(!rdAdmin.isSelected() && !rdStaff.isSelected())
            Dialogs.message("Please enter userType");
        else{
            String uname = txtuser.getText();
            String psw = txtpsw.getText();
            String usertype ="";
            if(rdAdmin.isSelected())
                usertype = "admin";
            else
                usertype = "staff";
           String sql ="select* from users where username =? and password=? and usertype=?";
           
           pst = con.prepareStatement(sql);
           pst.setString(1, uname);
           pst.setString(2, psw);
           pst.setString(3, usertype);
           rs = pst.executeQuery();

           if(rs.next()){
               username=rs.getString("username");
               if(rdStaff.isSelected())
                   SceneNavigator.navigate("/view/Sale.fxml");
               else
                   SceneNavigator.navigate("/view/Admin.fxml");
           }
           else 
               Dialogs.message("Invalid user");
        }
        
    }

    
    @FXML
     private void handleCloseAction(ActionEvent event) {
       Platform.exit();
    }
    
  
}
