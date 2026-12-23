/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

/**
 *
 * @author Aqsa Fazlani
 */
public class EmailAlert implements Alertable {
    private final String recipientEmail;

    public EmailAlert(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    @Override
    public String getChannelName() {
        return "EMAIL";
    }

    @Override
    public boolean sendAlert(String username, String location, String message) {
        if (recipientEmail == null || recipientEmail.isBlank()) {
            return false;
        }
        System.out.println("[EMAIL -> " + recipientEmail + "] " + username + " at " + location + ": " + message);
        return true;
    }
}
