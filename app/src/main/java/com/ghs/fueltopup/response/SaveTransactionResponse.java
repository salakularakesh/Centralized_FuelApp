package com.ghs.fueltopup.response;

import com.ghs.fueltopup.model.Savedata;
import com.ghs.fueltopup.model.Transaction;

public class SaveTransactionResponse
{

    private String success;
    private Savedata data;
    private String message;

    public String getSuccess() {
        return success;
    }

    public void setSuccess(String success) {
        this.success = success;
    }

    public Savedata getData() {
        return data;
    }

    public void setData(Savedata data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
