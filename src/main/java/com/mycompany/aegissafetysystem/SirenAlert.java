/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

/**
 *
 * @author Aqsa Fazlani
 */


import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class SirenAlert implements Alertable {
    @Override
    public String getChannelName() {
        return "SIREN";
    }

    @Override
    public boolean sendAlert(String username, String location, String message) {
        System.out.println("[SIREN ACTIVE] Local alarm triggered for " + username + " near " + location + ".");
        new Thread(this::playSirenTone).start();
        return true;
    }

    private void playSirenTone() {
        float sampleRate = 44100f;
        try {
            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();

                int[] frequencies = {950, 650, 950, 650, 950, 650}; // alternating alarm
                byte[] buffer = new byte[1];

                for (int freq : frequencies) {
                    int samples = (int) (sampleRate * 0.25); // 0.25 sec per tone
                    for (int i = 0; i < samples; i++) {
                        double angle = i / (sampleRate / freq) * 2.0 * Math.PI;
                        buffer[0] = (byte) (Math.sin(angle) * 100);
                        line.write(buffer, 0, 1);
                    }
                }
                line.drain();
            }
        } catch (Exception e) {
            java.awt.Toolkit.getDefaultToolkit().beep();
            System.err.println("Audio siren fallback used: " + e.getMessage());
        }
    }
}
