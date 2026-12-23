/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

/**
 *
 * @author Aqsa Fazlani
 */
  public class SmsAlert implements Alertable {
    private final String recipientPhone;

    public SmsAlert(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    @Override
    public String getChannelName() {
        return "SMS";
    }

    @Override
    public boolean sendAlert(String username, String location, String message) {
        if (recipientPhone == null || recipientPhone.isBlank()) {
            return false;
        }
        System.out.println("[SMS -> " + recipientPhone + "] " + username + " at " + location + ": " + message);
        return true;
    }
}  

