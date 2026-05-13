package com.ghs.fueltopup.model;

import java.io.Serializable;

public class Backup implements Serializable {
    private String actual_vehicle;
    private String actual_account_id;
    private String backup_vehicle;

    public String getActual_account_id() {
        return actual_account_id;
    }

    public void setActual_account_id(String actual_account_id) {
        this.actual_account_id = actual_account_id;
    }

    public String getActual_vehicle() {
        return actual_vehicle;
    }

    public void setActual_vehicle(String actual_vehicle) {
        this.actual_vehicle = actual_vehicle;
    }

    public String getBackup_vehicle() {
        return backup_vehicle;
    }

    public void setBackup_vehicle(String backup_vehicle) {
        this.backup_vehicle = backup_vehicle;
    }
}
