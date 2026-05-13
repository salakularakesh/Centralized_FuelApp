package com.ghs.fueltopup.response;



import com.ghs.fueltopup.model.Otp;

import java.io.Serializable;

public class RegisterResponse implements Serializable {

    private String success;
    public Otp data;
    private String message;


    public String getSuccess() {
        return success;
    }

    public void setSuccess(String success) {
        this.success = success;
    }


    public Otp getData() {
        return data;
    }

    public void setData(Otp data) {
        this.data = data;
    }
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }



}

