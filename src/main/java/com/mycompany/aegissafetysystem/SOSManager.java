/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SOSManager {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String dispatchSOS(int userId, String username, String routeUsed,
                              List<Alertable> channels, String customMessage) throws SOSException {
        if (channels == null || channels.isEmpty()) {
            throw new SOSException("At least one alert channel must be configured.");
        }

        List<String> triggered = new ArrayList<>();
        for (Alertable channel : channels) {
            try {
                boolean sent = channel.sendAlert(username, routeUsed, customMessage);
                if (sent) {
                    triggered.add(channel.getChannelName());
                }
            } catch (RuntimeException ex) {
                System.err.println("Channel failed (" + channel.getChannelName() + "): " + ex.getMessage());
            }
        }

        if (triggered.isEmpty()) {
            throw new SOSException("All SOS alert channels failed to dispatch.");
        }

        String channelsSummary = String.join(", ", triggered);
        String timestamp = LocalDateTime.now().format(FORMATTER);
        logSosToDatabase(userId, username, routeUsed, channelsSummary, timestamp, "ACTIVE");
        return channelsSummary;
    }

    private void logSosToDatabase(int userId, String username, String routeUsed,
                                  String channelsTriggered, String timestamp, String status) {
        String sql = "INSERT INTO SosLogs ([UserID], [Username], [RouteUsed], [ChannelsTriggered], [Timestamp], [Status]) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, userId);
            pst.setString(2, username);
            pst.setString(3, routeUsed);
            pst.setString(4, channelsTriggered);
            pst.setString(5, timestamp);
            pst.setString(6, status);
            pst.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to log SOS to Access DB: " + e.getMessage());
        }
    }
}
