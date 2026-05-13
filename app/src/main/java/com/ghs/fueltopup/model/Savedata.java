package com.ghs.fueltopup.model;

import java.io.Serializable;

public class Savedata implements Serializable {

    private String vehicle_number;
    private String submitted_time;
    private String state_account_id;


    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }

    public String getSubmitted_time() {
        return submitted_time;
    }

    public void setSubmitted_time(String submitted_time) {
        this.submitted_time = submitted_time;
    }

    public String getState_account_id() {
        return state_account_id;
    }

    public void setState_account_id(String state_account_id) {
        this.state_account_id = state_account_id;
    }
}
