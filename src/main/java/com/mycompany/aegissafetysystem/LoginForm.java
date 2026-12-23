/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginForm extends JFrame {
    private final AuthManager authManager = new AuthManager();

    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final JTextField txtContact = new JTextField(16);
    private final JTextField txtGuardianName = new JTextField(16);
    private final JTextField txtGuardianPhone = new JTextField(16);
    private final JTextField txtGuardianEmail = new JTextField(16);

    public LoginForm() {
        setTitle("Aegis - Login / Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 320);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        panel.add(new JLabel("Username:"));
        panel.add(txtUsername);
        panel.add(new JLabel("Password:"));
        panel.add(txtPassword);
        panel.add(new JLabel("Your Phone (Register):"));
        panel.add(txtContact);
        panel.add(new JLabel("Guardian Name:"));
        panel.add(txtGuardianName);
        panel.add(new JLabel("Guardian Phone:"));
        panel.add(txtGuardianPhone);
        panel.add(new JLabel("Guardian Email:"));
        panel.add(txtGuardianEmail);

        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register User");
        panel.add(btnLogin);
        panel.add(btnRegister);

        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> handleRegister());

        add(panel);
    }

    private void handleLogin() {
    String user = txtUsername.getText().trim();
    String pass = new String(txtPassword.getPassword());

    if (user.isBlank() || pass.isBlank()) {
        JOptionPane.showMessageDialog(this, "Enter both username and password.");
        return;
    }

    // Lockout check: agar account temporarily locked hai
    long lockedSec = authManager.getRemainingLockoutSeconds(user);
    if (lockedSec > 0) {
        JOptionPane.showMessageDialog(
            this,
            "Account locked!Try after " + lockedSec + " seconds",
            "Locked",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    try {
        User loggedIn = authManager.login(user, pass);
        if (loggedIn == null) {
            // Galat attempt record karein aur message dikhayein
            String msg = authManager.recordFailedAttempt(user);
            JOptionPane.showMessageDialog(this, msg, "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Successful login par counter reset karein
        authManager.resetFailedAttempts(user);
        new DashboardFrame(loggedIn).setVisible(true);
        dispose();
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
    }
}

    private void handleRegister() 
    {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        String guardianEmail = txtGuardianEmail.getText().trim();
        
        if (user.isBlank() || pass.isBlank()) 
        {
            JOptionPane.showMessageDialog(this, "Username and password are required to register.");
            return;
        }

    // Validation check: username length, password length, email format
    String validationError = authManager.validateRegistrationInput(user, pass, guardianEmail);
    if (validationError != null) 
    {
        JOptionPane.showMessageDialog(this, validationError, "Validation Error", JOptionPane.WARNING_MESSAGE);
        return;
    }

    try 
    {
        boolean ok = authManager.registerStandardUser(
            user, pass, txtContact.getText(),
            txtGuardianName.getText(), txtGuardianPhone.getText(), guardianEmail
        );
        if (ok) {
            JOptionPane.showMessageDialog(this, "Account created! Click Login now.");
        }
    }
    catch (SQLException ex) 
    {
        JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage());
    }
    }
}

