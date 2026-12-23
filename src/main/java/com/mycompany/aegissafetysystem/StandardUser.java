/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.aegissafetysystem;

/**
 *
 * @author Aqsa Fazlani
 */

public class StandardUser extends User {
    private String guardianPhone;
    private String guardianEmail;

    public StandardUser(int userId, String username, String contact,
                        String guardianPhone, String guardianEmail) {
        super(userId, username, "StandardUser", contact);
        this.guardianPhone = guardianPhone;
        this.guardianEmail = guardianEmail;
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public void setGuardianPhone(String guardianPhone) {
        this.guardianPhone = guardianPhone;
    }

    public String getGuardianEmail() {
        return guardianEmail;
    }

    public void setGuardianEmail(String guardianEmail) {
        this.guardianEmail = guardianEmail;
    }

    @Override
    public String getDashboardTitle() {
        return "Aegis Safety Dashboard - " + getUsername();
    }
}
