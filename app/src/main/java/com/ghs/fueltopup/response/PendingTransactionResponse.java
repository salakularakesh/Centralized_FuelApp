package com.ghs.fueltopup.response;

import com.ghs.fueltopup.model.PendingTransaction;


import java.io.Serializable;
import java.util.ArrayList;

public class PendingTransactionResponse implements Serializable {

    private String status;
    private ArrayList<PendingTransaction> data;
    private String message;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public ArrayList<PendingTransaction> getData() {
        return data;
    }

    public void setData(ArrayList<PendingTransaction> data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
