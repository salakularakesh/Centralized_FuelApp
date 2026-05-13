package com.ghs.fueltopup.response;

import com.ghs.fueltopup.model.Image;

import java.io.Serializable;


public class ImageResponse implements Serializable {
    private String status;
    private Image data;
    private String message;


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Image getData() {
        return data;
    }

    public void setData(Image data) {
        this.data = data;
    }

}