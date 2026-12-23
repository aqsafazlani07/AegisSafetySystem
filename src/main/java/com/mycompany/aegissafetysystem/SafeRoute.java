/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

/**
 *
 * @author Aqsa Fazlani
 */

public class SafeRoute {
    private int routeId;
    private String origin;
    private String destination;
    private int safetyRating;
    private String lightingStatus;
    private String checkpoints;

    public SafeRoute(int routeId, String origin, String destination,
                     int safetyRating, String lightingStatus, String checkpoints) {
        this.routeId = routeId;
        this.origin = origin;
        this.destination = destination;
        this.safetyRating = safetyRating;
        this.lightingStatus = lightingStatus;
        this.checkpoints = checkpoints;
    }

    public int getRouteId() {
        return routeId;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public int getSafetyRating() {
        return safetyRating;
    }

    public String getLightingStatus() {
        return lightingStatus;
    }

    public String getCheckpoints() {
        return checkpoints;
    }

    public String getRiskLevel() {
        if (safetyRating >= 8) {
            return "LOW RISK";
        } else if (safetyRating >= 5) {
            return "MODERATE RISK";
        }
        return "HIGH RISK";
    }

    @Override
    public String toString() {
        return origin + " -> " + destination + " | Score: " + safetyRating
                + "/10 (" + getRiskLevel() + ") | " + lightingStatus
                + " | Checkpoints: " + checkpoints;
    }
}
