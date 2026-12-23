/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.aegissafetysystem;

/**
 *
 * @author Aqsa Fazlani
 */
public interface Alertable {
    String getChannelName();
    boolean sendAlert(String username, String location, String message);
}
    

