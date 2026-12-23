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

public class HelplineManager {

    public List<Helpline> getHelplines(String query) {
        List<Helpline> list = new ArrayList<>();
        String filter = (query == null) ? "" : query.trim().toLowerCase();

        String sql = "SELECT [HelplineID], [ServiceName], [Number], [Category], [Coverage] "
                   + "FROM Helplines ORDER BY [ServiceName] ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Helpline h = new Helpline(
                        rs.getInt("HelplineID"),
                        rs.getString("ServiceName"),
                        rs.getString("Number"),
                        rs.getString("Category"),
                        rs.getString("Coverage")
                );
                if (matches(h, filter)) {
                    list.add(h);
                }
            }
            return list;
        } catch (SQLException ex) {
            // Fallback directory if Helplines table hasn't been added to a local .accdb yet
            for (Helpline h : defaultHelplines()) {
                if (matches(h, filter)) {
                    list.add(h);
                }
            }
            return list;
        }
    }

    private boolean matches(Helpline h, String filter) {
        if (filter.isEmpty()) return true;
        return safe(h.getServiceName()).contains(filter)
                || safe(h.getNumber()).contains(filter)
                || safe(h.getCategory()).contains(filter)
                || safe(h.getCoverage()).contains(filter);
    }

    private String safe(String s) {
        return s == null ? "" : s.toLowerCase();
    }

    private List<Helpline> defaultHelplines() {
        List<Helpline> defaults = new ArrayList<>();
        defaults.add(new Helpline(1, "Sindh Police Madadgar", "15", "Police", "Karachi & Sindh"));
        defaults.add(new Helpline(2, "Sindh Emergency Rescue", "1122", "Rescue / Medical", "Sindh"));
        defaults.add(new Helpline(3, "Edhi Ambulance", "115", "Medical / Welfare", "Nationwide"));
        defaults.add(new Helpline(4, "Chhipa Helpline", "1020", "Medical / Welfare", "Karachi"));
        defaults.add(new Helpline(5, "CPLC", "1102", "Crime / Safety", "Karachi"));
        defaults.add(new Helpline(6, "Women Help Line (Sindh)", "1094", "Women Protection", "Sindh"));
        defaults.add(new Helpline(7, "Women Protection Unit", "1098", "Women & Child", "Sindh"));
        defaults.add(new Helpline(8, "Cyber Harassment Helpline", "0800-39393", "Cyber Safety", "Pakistan"));
        return defaults;
    }
}


