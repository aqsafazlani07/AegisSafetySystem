/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Aqsa Fazlani
 */
package com.mycompany.aegissafetysystem;

public class Helpline {
    private final int id;
    private final String serviceName;
    private final String number;
    private final String category;
    private final String coverage;

    public Helpline(int id, String serviceName, String number, String category, String coverage) {
        this.id = id;
        this.serviceName = serviceName;
        this.number = number;
        this.category = category;
        this.coverage = coverage;
    }

    public int getId() { return id; }
    public String getServiceName() { return serviceName; }
    public String getNumber() { return number; }
    public String getCategory() { return category; }
    public String getCoverage() { return coverage; }
}
 

