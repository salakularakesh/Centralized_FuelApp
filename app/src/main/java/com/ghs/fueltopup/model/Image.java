package com.ghs.fueltopup.model;

import java.io.Serializable;

public class Image implements Serializable {
    private String transaction_id;
    private String vehicle_number;
    private String Is_TankFull_Dtm;
    private String created_at;
    private String PreImage;
    private String NozzleImage;
    private String PostImage;
    private String Is_TankFull_Status;
    private String Reason; // Corrected from 'Reasaon'
    private String AmountReferenceId;
    private String AmountReferenceDtm;

    // Getters and Setters
    public String getTransaction_id() {
        return transaction_id;
    }

    public void setTransaction_id(String transaction_id) {
        this.transaction_id = transaction_id;
    }

    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }

    public String getIs_TankFull_Dtm() {
        return Is_TankFull_Dtm;
    }

    public void setIs_TankFull_Dtm(String is_TankFull_Dtm) {
        Is_TankFull_Dtm = is_TankFull_Dtm;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getPreImage() {
        return PreImage;
    }

    public void setPreImage(String preImage) {
        PreImage = preImage;
    }

    public String getPostImage() {
        return PostImage;
    }

    public void setPostImage(String postImage) {
        PostImage = postImage;
    }

    public String getIs_TankFull_Status() {
        return Is_TankFull_Status;
    }

    public void setIs_TankFull_Status(String is_TankFull_Status) {
        Is_TankFull_Status = is_TankFull_Status;
    }

    public String getNozzleImage() {
        return NozzleImage;
    }

    public void setNozzleImage(String nozzleImage) {
        NozzleImage = nozzleImage;
    }

    public String getReason() {
        return Reason;
    }

    public void setReason(String reason) {
        Reason = reason;
    }

    public String getAmountReferenceId() {
        return AmountReferenceId;
    }

    public void setAmountReferenceId(String amountReferenceId) {
        AmountReferenceId = amountReferenceId;
    }

    public String getAmountReferenceDtm() {
        return AmountReferenceDtm;
    }

    public void setAmountReferenceDtm(String amountReferenceDtm) {
        AmountReferenceDtm = amountReferenceDtm;
    }
}


