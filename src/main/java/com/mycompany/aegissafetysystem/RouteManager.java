/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RouteManager {

    public List<SafeRoute> getAllRoutes() throws SQLException {
        List<SafeRoute> routes = new ArrayList<>();
        String sql = "SELECT [RouteID], [Origin], [Destination], [SafetyRating], "
                   + "[LightingStatus], [Checkpoints] FROM SafeRoutes "
                   + "ORDER BY [SafetyRating] DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                routes.add(new SafeRoute(
                        rs.getInt("RouteID"),
                        rs.getString("Origin"),
                        rs.getString("Destination"),
                        rs.getInt("SafetyRating"),
                        rs.getString("LightingStatus"),
                        rs.getString("Checkpoints")
                ));
            }
        }
        return routes;
    }

    public List<SafeRoute> searchRoutes(String originKeyword, String destinationKeyword)
            throws SQLException {
        List<SafeRoute> routes = new ArrayList<>();
        String sql = "SELECT [RouteID], [Origin], [Destination], [SafetyRating], "
                   + "[LightingStatus], [Checkpoints] FROM SafeRoutes "
                   + "WHERE [Origin] LIKE ? AND [Destination] LIKE ? "
                   + "ORDER BY [SafetyRating] DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, "%" + originKeyword.trim() + "%");
            pst.setString(2, "%" + destinationKeyword.trim() + "%");
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    routes.add(new SafeRoute(
                            rs.getInt("RouteID"),
                            rs.getString("Origin"),
                            rs.getString("Destination"),
                            rs.getInt("SafetyRating"),
                            rs.getString("LightingStatus"),
                            rs.getString("Checkpoints")
                    ));
                }
            }
        }
        return routes;
    }

    public List<String> getAllSosLogs() throws SQLException {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT [LogID], [Username], [RouteUsed], [ChannelsTriggered], "
                   + "[Timestamp], [Status] FROM SosLogs ORDER BY [LogID] DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                logs.add("#" + rs.getInt("LogID")
                        + " | " + rs.getString("Username")
                        + " | " + rs.getString("RouteUsed")
                        + " | Channels: " + rs.getString("ChannelsTriggered")
                        + " | " + rs.getString("Timestamp")
                        + " | [" + rs.getString("Status") + "]");
            }
        }
        return logs;
    }
    public void addRoute(String origin, String destination, int safetyRating,
                     String lightingStatus, String checkpoints) throws SQLException {
    String sql = "INSERT INTO SafeRoutes ([Origin], [Destination], [SafetyRating], "
               + "[LightingStatus], [Checkpoints]) VALUES (?, ?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement pst = con.prepareStatement(sql)) {
        pst.setString(1, origin.trim());
        pst.setString(2, destination.trim());
        pst.setInt(3, safetyRating);
        pst.setString(4, lightingStatus.trim());
        pst.setString(5, checkpoints.trim());
        pst.executeUpdate();
    }
}

}
   

