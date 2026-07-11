/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controller;

import database.DatabaseConnection;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javax.swing.JOptionPane;
import pos.POS;
import security.AuthSession;
import security.AuthSession.Role;
import security.PasswordHasher;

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
    
    private static final int MAX_USERNAME_LENGTH = 128;
    private static final int MAX_PASSWORD_LENGTH = 1024;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_MILLISECONDS = 30_000;
    private static final String DUMMY_PASSWORD_HASH = PasswordHasher.hash(new char[32]);

    private Connection con;
    private int failedAttempts;
    private long lockedUntil;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        DatabaseConnection db = new DatabaseConnection();
        try {
            con = db.getConnection();
        } catch (ClassNotFoundException | SQLException exception) {
            con = null;
        }
    }

    @FXML
    private void handleLoginAction(ActionEvent event) throws IOException {
        if (con == null) {
            JOptionPane.showMessageDialog(null, "Login is unavailable. Contact an administrator.");
            return;
        }
        if (System.currentTimeMillis() < lockedUntil) {
            JOptionPane.showMessageDialog(null, "Too many failed attempts. Try again shortly.");
            return;
        }

        String uname = txtuser.getText().trim();
        char[] password = txtpsw.getText().toCharArray();
        try {
            if (uname.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please Enter username");
            } else if (password.length == 0) {
                JOptionPane.showMessageDialog(null, "Please enter password");
            } else if (uname.length() > MAX_USERNAME_LENGTH || password.length > MAX_PASSWORD_LENGTH) {
                JOptionPane.showMessageDialog(null, "Invalid username or password");
            } else if (!rdAdmin.isSelected() && !rdStaff.isSelected()) {
                JOptionPane.showMessageDialog(null, "Please enter userType");
            } else {
                try {
                    authenticate(uname, password, rdAdmin.isSelected() ? Role.ADMIN : Role.STAFF);
                } catch (SQLException exception) {
                    JOptionPane.showMessageDialog(null, "Login is unavailable. Contact an administrator.");
                }
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void authenticate(String uname, char[] password, Role requestedRole)
            throws SQLException, IOException {
        String sql = "select user_id, username, password "
                + "from users where username=? and usertype=?";
        int userId;
        String authenticatedUsername;
        String storedPassword;
        Role authenticatedRole;
        try (PreparedStatement statement = con.prepareStatement(sql)) {
            statement.setString(1, uname);
            statement.setString(2, requestedRole.databaseValue());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    PasswordHasher.verify(password, DUMMY_PASSWORD_HASH);
                    rejectLogin();
                    return;
                }
                userId = result.getInt("user_id");
                authenticatedUsername = result.getString("username");
                storedPassword = result.getString("password");
                authenticatedRole = requestedRole;
            }
        }

        boolean legacyPassword = !PasswordHasher.isHash(storedPassword);
        boolean passwordMatches = legacyPassword
                ? PasswordHasher.verifyLegacy(password, storedPassword)
                : PasswordHasher.verify(password, storedPassword);
        if (!passwordMatches) {
            rejectLogin();
            return;
        }
        if (legacyPassword) {
            upgradePassword(userId, storedPassword, password);
        }

        AuthSession.start(userId, authenticatedUsername, authenticatedRole);
        failedAttempts = 0;
        try {
            Parent root = FXMLLoader.load(getClass().getResource(
                    authenticatedRole == Role.STAFF ? "/view/Sale.fxml" : "/view/Admin.fxml"));
            POS.stage.setScene(new Scene(root));
            POS.stage.show();
        } catch (IOException exception) {
            AuthSession.clear();
            throw exception;
        }
    }

    private void upgradePassword(int userId, String legacyPassword, char[] password) throws SQLException {
        String sql = "update users set password=? where user_id=? and password=?";
        try (PreparedStatement statement = con.prepareStatement(sql)) {
            statement.setString(1, PasswordHasher.hash(password));
            statement.setInt(2, userId);
            statement.setString(3, legacyPassword);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Password migration failed");
            }
        }
    }

    private void rejectLogin() {
        failedAttempts++;
        txtpsw.clear();
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            lockedUntil = System.currentTimeMillis() + LOCKOUT_MILLISECONDS;
            failedAttempts = 0;
        }
        JOptionPane.showMessageDialog(null, "Invalid username or password");
    }

    @FXML
    private void handleCloseAction(ActionEvent event) {
        Platform.exit();
    }
}
