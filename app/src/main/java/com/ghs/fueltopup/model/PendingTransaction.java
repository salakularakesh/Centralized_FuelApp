package com.ghs.fueltopup.model;


import java.io.Serializable;

public class PendingTransaction implements Serializable {

    private String transactionId ;
    private String accountId;
    private String vehicleId;
    private String current_odoMeter;
    private String amountswiped;
    private String swipeddate;
    private String gpskm;
    private String eligible_amount;
    private String previous_odoMeter;


    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(String vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getCurrent_odoMeter() {
        return current_odoMeter;
    }

    public void setCurrent_odoMeter(String current_odoMeter) {
        this.current_odoMeter = current_odoMeter;
    }

    public String getAmountswiped() {
        return amountswiped;
    }

    public void setAmountswiped(String amountswiped) {
        this.amountswiped = amountswiped;
    }

    public String getSwipeddate() {
        return swipeddate;
    }

    public void setSwipeddate(String swipeddate) {
        this.swipeddate = swipeddate;
    }

    public String getGpskm() {
        return gpskm;
    }

    public void setGpskm(String gpskm) {
        this.gpskm = gpskm;
    }

    public String getEligible_amount() {
        return eligible_amount;
    }

    public void setEligible_amount(String eligible_amount) {
        this.eligible_amount = eligible_amount;
    }

    public String getPrevious_odoMeter() {
        return previous_odoMeter;
    }

    public void setPrevious_odoMeter(String previous_odoMeter) {
        this.previous_odoMeter = previous_odoMeter;
    }


}

