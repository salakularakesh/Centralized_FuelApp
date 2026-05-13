package com.ghs.fueltopup.response;



public class CardswipedResponse
{
    private String status;
    private String Img_Status;
    private int IOCL_Trnx_Status;
    private String Txn_unique_id;
    private String Vehicle_no;

    // Getters and Setters
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImg_Status() {
        return Img_Status;
    }

    public void setImg_Status(String Img_Status) {
        this.Img_Status = Img_Status;
    }

    public int getIOCL_Trnx_Status() {
        return IOCL_Trnx_Status;
    }

    public void setIOCL_Trnx_Status(int IOCL_Trnx_Status) {
        this.IOCL_Trnx_Status = IOCL_Trnx_Status;
    }

    public String getTxn_unique_id() {
        return Txn_unique_id;
    }

    public void setTxn_unique_id(String Txn_unique_id) {
        this.Txn_unique_id = Txn_unique_id;
    }

    public String getVehicle_no() {
        return Vehicle_no;
    }

    public void setVehicle_no(String Vehicle_no) {
        this.Vehicle_no = Vehicle_no;
    }
}
