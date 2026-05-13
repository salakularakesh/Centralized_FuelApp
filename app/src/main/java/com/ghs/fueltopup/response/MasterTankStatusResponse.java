package com.ghs.fueltopup.response;

import java.util.List;

public class MasterTankStatusResponse {
    public static class Reason {
        private String reasons;
        private int id;

        public String getReasons() {
            return reasons;
        }

        public void setReasons(String reasons) {
            this.reasons = reasons;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return reasons;
        }
    }

    private String status;
    private String message;
    private List<Reason> data;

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

    public List<Reason> getData() {
        return data;
    }

    public void setData(List<Reason> data) {
        this.data = data;
    }
}
