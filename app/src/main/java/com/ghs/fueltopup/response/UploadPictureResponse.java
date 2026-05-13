package com.ghs.fueltopup.response;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

public class UploadPictureResponse implements Serializable {
    @SerializedName("status")
    private String status;

    @SerializedName("message")
    private String message;

    @SerializedName("error")
    private String error;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
