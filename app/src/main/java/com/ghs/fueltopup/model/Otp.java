package com.ghs.fueltopup.model;

import java.io.Serializable;

public class Otp implements Serializable {
    private String otp;
    private String state_account_id;
    private String vehicle_number;
    private String otp_enabled;
    private String version;
    private String version_status;


    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getVersion_status() {
        return version_status;
    }

    public void setVersion_status(String version_status) {
        this.version_status = version_status;
    }


    public String getOtp_enabled() {
        return otp_enabled;
    }

    public void setOtp_enabled(String otp_enabled) {
        this.otp_enabled = otp_enabled;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public String getState_account_id() {
        return state_account_id;
    }

    public void setState_account_id(String state_account_id) {
        this.state_account_id = state_account_id;
    }

    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }
}
