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
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javax.swing.JOptionPane;
import pos.POS;
import static pos.POS.stage;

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
        DatabaseConnection db = new DatabaseConnection();
        try{
            con = db.getConnection();
        }catch(ClassNotFoundException | SQLException ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Unable to connect to the database: " + ex.getMessage());
        }
            
    }    

    @FXML
    private void handleLoginAction(ActionEvent event) throws SQLException, IOException {
        if(txtuser.getText().isEmpty())
            JOptionPane.showMessageDialog(null, "Please Enter username");
        else if(txtpsw.getText().isEmpty())
            JOptionPane.showMessageDialog(null, "Please enter password");
        else if(!rdAdmin.isSelected() && !rdStaff.isSelected())
            JOptionPane.showMessageDialog(null, "Please enter userType");
        else if(con == null)
            JOptionPane.showMessageDialog(null, "No database connection available. Please restart the application.");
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
           Parent root = null;
           
           
           if(rs.next()){
               username=rs.getString("username");
               if(rdStaff.isSelected())
              
               root = FXMLLoader.load(getClass().getResource("/view/Sale.fxml"));
               else
                   root = FXMLLoader.load(getClass().getResource("/view/Admin.fxml"));
               Stage stage = POS.stage;
        
        Scene scene = new Scene(root);
        
        stage.setScene(scene);
        stage.show();
           }
           else 
               JOptionPane.showMessageDialog(null, "Invalid user");
        }
        
    }

    
    @FXML
     private void handleCloseAction(ActionEvent event) {
       Platform.exit();
    }
    
  
}
