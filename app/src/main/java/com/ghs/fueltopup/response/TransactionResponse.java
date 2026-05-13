package com.ghs.fueltopup.response;

import com.ghs.fueltopup.model.Transaction;

import java.io.Serializable;

public class TransactionResponse implements Serializable {

    private String success;
    private Transaction data;
    private String message;


    public String getSuccess() {
        return success;
    }

    public void setSuccess(String success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Transaction getData() {
        return data;
    }

    public void setData(Transaction data) {
        this.data = data;
    }
}