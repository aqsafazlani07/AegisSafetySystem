/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthManager {
    
    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final long LOCKOUT_DURATION_MS = 30_000; // 30 seconds (demo ke liye)
    private final java.util.Map<String, Integer> failedAttempts = new java.util.HashMap<>();
    private final java.util.Map<String, Long> lockoutUntil = new java.util.HashMap<>();

    public User login(String username, String password) throws SQLException {
        String sql = "SELECT [UserID], [Username], [Role], [Contact] "
                   + "FROM Users WHERE [Username] = ? AND [Password] = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, username.trim());
            pst.setString(2, password);

            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                int userId = rs.getInt("UserID");
                String uname = rs.getString("Username");
                String role = rs.getString("Role");
                String contact = rs.getString("Contact");

                if ("EmergencyResponder".equalsIgnoreCase(role)) {
                    return new EmergencyResponder(userId, uname, contact, "KHI-UNIT-01", true);
                }

                String guardianPhone = "";
                String guardianEmail = "";
                String contactSql = "SELECT TOP 1 [Phone], [Email] FROM EmergencyContacts WHERE [UserID] = ? ORDER BY [ContactID] DESC";
                try (PreparedStatement cpst = con.prepareStatement(contactSql)) {
                    cpst.setInt(1, userId);
                    try (ResultSet crs = cpst.executeQuery()) {
                        if (crs.next()) {
                            guardianPhone = crs.getString("Phone");
                            guardianEmail = crs.getString("Email");
                        }
                    }
                }
                return new StandardUser(userId, uname, contact, guardianPhone, guardianEmail);
            }
        }
    }

    public boolean registerStandardUser(String username, String password, String contact,
                                         String guardianName, String guardianPhone, String guardianEmail)
            throws SQLException {
        String insertUser = "INSERT INTO Users ([Username], [Password], [Role], [Contact]) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(insertUser)) {
            pst.setString(1, username.trim());
            pst.setString(2, password);
            pst.setString(3, "StandardUser");
            pst.setString(4, contact.trim());
            pst.executeUpdate();
        }

        User created = login(username, password);
        if (created == null) {
            return false;
        }

        if ((guardianName != null && !guardianName.isBlank())
                || (guardianPhone != null && !guardianPhone.isBlank())
                || (guardianEmail != null && !guardianEmail.isBlank())) {
            String insertContact = "INSERT INTO EmergencyContacts ([UserID], [GuardianName], [Phone], [Email]) VALUES (?, ?, ?, ?)";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement pst = con.prepareStatement(insertContact)) {
                pst.setInt(1, created.getUserId());
                pst.setString(2, guardianName == null ? "" : guardianName.trim());
                pst.setString(3, guardianPhone == null ? "" : guardianPhone.trim());
                pst.setString(4, guardianEmail == null ? "" : guardianEmail.trim());
                pst.executeUpdate();
            }
        }
        return true;
    }
    public String validateRegistrationInput(String username, String password, String guardianEmail) {
    if (username == null || username.trim().length() < 3) {
        return "Username should atleast contain 3 letters";
    }
    if (password == null || password.length() < 5) {
        return "Password should atleast contain 5 characters";
    }
    if (guardianEmail == null || !guardianEmail.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
        return "Enter valid email (e.g. name@example.com).";
    }
    return null; // sab valid hai
}

// Login se pehle check karain ke account locked to nahi
    public long getRemainingLockoutSeconds(String username) 
    {
        String key = normalizeKey(username);
        Long until = lockoutUntil.get(key);
        if (until == null) return 0;
        
        long remainingMs = until - System.currentTimeMillis();
        if (remainingMs <= 0) 
        {
            lockoutUntil.remove(key);
            failedAttempts.remove(key);
            return 0;
        }
        return (remainingMs + 999) / 1000;
    }

// Jab login fail ho to yeh method call karain
    public String recordFailedAttempt(String username) 
    {
        String key = normalizeKey(username);
        int attempts = failedAttempts.getOrDefault(key, 0) + 1;
        failedAttempts.put(key, attempts);
        
        if (attempts >= MAX_FAILED_ATTEMPTS) 
        {
            lockoutUntil.put(key, System.currentTimeMillis() + LOCKOUT_DURATION_MS);
            return "3 failed attempts! Account has been locked for 30 seconds.";
        }
        int left = MAX_FAILED_ATTEMPTS - attempts;
        return "Wrong credentials. " + left + " attempt(s) are left.";
    }

// Jab login successful ho to counter reset karain
    public void resetFailedAttempts(String username) 
    {
        String key = normalizeKey(username);
        failedAttempts.remove(key);
        lockoutUntil.remove(key);
    }
    
    private String normalizeKey(String username) 
    {
        return username == null ? "" : username.trim().toLowerCase();
    }
}

