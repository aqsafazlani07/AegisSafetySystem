/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

/**
 *
 * @author Aqsa Fazlani
 */

public class EmergencyResponder extends User {
    private String unitCode;
    private boolean onDuty;

    public EmergencyResponder(int userId, String username, String contact,
                              String unitCode, boolean onDuty) {
        super(userId, username, "EmergencyResponder", contact);
        this.unitCode = unitCode;
        this.onDuty = onDuty;
    }

    public String getUnitCode() {
        return unitCode;
    }

    public void setUnitCode(String unitCode) {
        this.unitCode = unitCode;
    }

    public boolean isOnDuty() {
        return onDuty;
    }

    public void setOnDuty(boolean onDuty) {
        this.onDuty = onDuty;
    }

    @Override
    public String getDashboardTitle() {
        return "Responder Console [" + unitCode + "] - " + getUsername();
    }
}

