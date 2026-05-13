package com.ghs.fueltopup.model;

import java.io.Serializable;

public class Transaction implements Serializable {


   // private String emri_transaction_id;
    private String is_new_tnx;
    private String currentTxnID;
    private String Vehicle_no;
    private String amount_swiped;
    private String last_transaction_id;
    private String last_odoMeter;
    private String last_transaction_created_date;
    private String Est_Gps_Kms;
    private String Est_Elg_Amount;
    private String Est_fuel_Consumed;
    private String Last_Tnx_Kmpl;
    private String Last_Fuel_Qty;
    private String early_fuel_req_status;
    private String early_fuel_status;
    private String early_fuel_appr_amount;
    private String early_fuel_odometer;
    private String gps_km_last_sync_on;
    private String Est_fuel_Level;
    private String Avl_fuel_Level;
    private String is_kmpl_calc;
    private String version;
    private String version_status;
    private String above_limit;
    private String between_limit;
    private String lower_limit;
    private String state;
    private String cardlimit;
    private String Is_Ready_Nxt_Tnx;
    private String backup_vehicleId;
    private String backup_status;
    private String tnx_Created_date;
    private String Amount_Push_code;
    private String Final_Elg_Amount;
    private String Prev_Tnx_Amount;
    private String _Prev_Tnx_ID;
    private String StatusCode;
    private String breakdownId;
    private String regularVehicle;
    private String maxODOLimit;

    public String getMaxODOLimit() {
        return maxODOLimit;
    }

    public void setMaxODOLimit(String maxODOLimit) {
        this.maxODOLimit = maxODOLimit;
    }

    public String getVersion_status() {
        return version_status;
    }

    public void setVersion_status(String version_status) {
        this.version_status = version_status;
    }

    public String getCurrentTxnID() {
        return currentTxnID;
    }

    public void setCurrentTxnID(String currentTxnID) {
        this.currentTxnID = currentTxnID;
    }

    public String getVehicle_no() {
        return Vehicle_no;
    }

    public void setVehicle_no(String vehicle_no) {
        Vehicle_no = vehicle_no;
    }

    public String getEst_Gps_Kms() {
        return Est_Gps_Kms;
    }

    public void setEst_Gps_Kms(String est_Gps_Kms) {
        Est_Gps_Kms = est_Gps_Kms;
    }

    public String getEst_Elg_Amount() {
        return Est_Elg_Amount;
    }

    public void setEst_Elg_Amount(String est_Elg_Amount) {
        Est_Elg_Amount = est_Elg_Amount;
    }

    public String getEst_fuel_Consumed() {
        return Est_fuel_Consumed;
    }

    public void setEst_fuel_Consumed(String est_fuel_Consumed) {
        Est_fuel_Consumed = est_fuel_Consumed;
    }

    public String getEst_fuel_Level() {
        return Est_fuel_Level;
    }

    public void setEst_fuel_Level(String est_fuel_Level) {
        Est_fuel_Level = est_fuel_Level;
    }

    public String getAvl_fuel_Level() {
        return Avl_fuel_Level;
    }

    public void setAvl_fuel_Level(String avl_fuel_Level) {
        Avl_fuel_Level = avl_fuel_Level;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getIs_new_tnx() {
        return is_new_tnx;
    }

    public void setIs_new_tnx(String is_new_tnx) {
        this.is_new_tnx = is_new_tnx;
    }

    public String getAmount_swiped() {
        return amount_swiped;
    }

    public void setAmount_swiped(String amount_swiped) {
        this.amount_swiped = amount_swiped;
    }

    public String getLast_transaction_id() {
        return last_transaction_id;
    }

    public void setLast_transaction_id(String last_transaction_id) {
        this.last_transaction_id = last_transaction_id;
    }

    public String getLast_transaction_created_date() {
        return last_transaction_created_date;
    }

    public void setLast_transaction_created_date(String last_transaction_created_date) {
        this.last_transaction_created_date = last_transaction_created_date;
    }

    public String getLast_Tnx_Kmpl() {
        return Last_Tnx_Kmpl;
    }

    public void setLast_Tnx_Kmpl(String last_Tnx_Kmpl) {
        Last_Tnx_Kmpl = last_Tnx_Kmpl;
    }

    public String getEarly_fuel_req_status() {
        return early_fuel_req_status;
    }

    public void setEarly_fuel_req_status(String early_fuel_req_status) {
        this.early_fuel_req_status = early_fuel_req_status;
    }

    public String getEarly_fuel_status() {
        return early_fuel_status;
    }

    public void setEarly_fuel_status(String early_fuel_status) {
        this.early_fuel_status = early_fuel_status;
    }

    public String getEarly_fuel_appr_amount() {
        return early_fuel_appr_amount;
    }

    public void setEarly_fuel_appr_amount(String early_fuel_appr_amount) {
        this.early_fuel_appr_amount = early_fuel_appr_amount;
    }

    public String getLast_odoMeter() {
        return last_odoMeter;
    }

    public void setLast_odoMeter(String last_odoMeter) {
        this.last_odoMeter = last_odoMeter;
    }

    public String getEarly_fuel_odometer() {
        return early_fuel_odometer;
    }

    public void setEarly_fuel_odometer(String early_fuel_odometer) {
        this.early_fuel_odometer = early_fuel_odometer;
    }

    public String getGps_km_last_sync_on() {
        return gps_km_last_sync_on;
    }

    public void setGps_km_last_sync_on(String gps_km_last_sync_on) {
        this.gps_km_last_sync_on = gps_km_last_sync_on;
    }

    public String getIs_kmpl_calc() {
        return is_kmpl_calc;
    }

    public void setIs_kmpl_calc(String is_kmpl_calc) {
        this.is_kmpl_calc = is_kmpl_calc;
    }

    public String getLast_Fuel_Qty() {
        return Last_Fuel_Qty;
    }

    public void setLast_Fuel_Qty(String last_Fuel_Qty) {
        Last_Fuel_Qty = last_Fuel_Qty;
    }

    public String getAbove_limit() {
        return above_limit;
    }

    public void setAbove_limit(String above_limit) {
        this.above_limit = above_limit;
    }

    public String getBetween_limit() {
        return between_limit;
    }

    public void setBetween_limit(String between_limit) {
        this.between_limit = between_limit;
    }

    public String getLower_limit() {
        return lower_limit;
    }

    public void setLower_limit(String lower_limit) {
        this.lower_limit = lower_limit;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCardlimit() {
        return cardlimit;
    }

    public void setCardlimit(String cardlimit) {
        this.cardlimit = cardlimit;
    }

    public String getBackup_vehicleId() {
        return backup_vehicleId;
    }

    public void setBackup_vehicleId(String backup_vehicleId) {
        this.backup_vehicleId = backup_vehicleId;
    }

    public String getBackup_status() {
        return backup_status;
    }

    public void setBackup_status(String backup_status) {
        this.backup_status = backup_status;
    }

    public String getTnx_Created_date() {
        return tnx_Created_date;
    }

    public void setTnx_Created_date(String tnx_Created_date) {
        this.tnx_Created_date = tnx_Created_date;
    }

    public String getIs_Ready_Nxt_Tnx() {
        return Is_Ready_Nxt_Tnx;
    }

    public void setIs_Ready_Nxt_Tnx(String is_Ready_Nxt_Tnx) {
        Is_Ready_Nxt_Tnx = is_Ready_Nxt_Tnx;
    }

    public String getAmount_Push_code() {
        return Amount_Push_code;
    }

    public void setAmount_Push_code(String amount_Push_code) {
        Amount_Push_code = amount_Push_code;
    }

    public String getFinal_Elg_Amount() {
        return Final_Elg_Amount;
    }

    public void setFinal_Elg_Amount(String final_Elg_Amount) {
        Final_Elg_Amount = final_Elg_Amount;
    }

    public String getPrev_Tnx_Amount() {
        return Prev_Tnx_Amount;
    }

    public void setPrev_Tnx_Amount(String prev_Tnx_Amount) {
        Prev_Tnx_Amount = prev_Tnx_Amount;
    }

    public String get_Prev_Tnx_ID() {
        return _Prev_Tnx_ID;
    }

    public void set_Prev_Tnx_ID(String _Prev_Tnx_ID) {
        this._Prev_Tnx_ID = _Prev_Tnx_ID;
    }

    public String getStatusCode() {
        return StatusCode;
    }

    public void setStatusCode(String statusCode) {
        StatusCode = statusCode;
    }

    public String getBreakdownId() {
        return breakdownId;
    }

    public void setBreakdownId(String breakdownId) {
        this.breakdownId = breakdownId;
    }

    public String getRegularVehicle() {
        return regularVehicle;
    }

    public void setRegularVehicle(String regularVehicle) {
        this.regularVehicle = regularVehicle;
    }
}

