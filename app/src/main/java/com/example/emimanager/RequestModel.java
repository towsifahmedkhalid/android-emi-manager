package com.example.emimanager;

import com.google.gson.annotations.SerializedName;

public class RequestModel {
    @SerializedName("imei")
    private String imei;
    @SerializedName("firebase_key")
    private String firebase_key;

    @SerializedName("location")
    private String location;

    @SerializedName("latitude")
    private String latitude;

    @SerializedName("longitude")
    private String longitude;

    public RequestModel(String imei, String firebase_key, String location, String latitude, String longitude) {
        this.imei = imei;
        this.firebase_key = firebase_key;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getFirebase_key() {
        return firebase_key;
    }

    public void setFirebase_key(String firebase_key) {
        this.firebase_key = firebase_key;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    //    public RequestModel(String imei, String firebase_key, String location, String latitude, String longitude) {
//        this.imei = imei;
//        this.firebase_key = firebase_key;
//        this.location = location;
//        this.latitude = latitude;
//        this.longitude = longitude;
//    }
//
//    public String getImei() {
//        return imei;
//    }
//
//    public void setImei(String imei) {
//        this.imei = imei;
//    }
//
//    public String getFirebase_key() {
//        return firebase_key;
//    }
//
//    public void setFirebase_key(String firebase_key) {
//        this.firebase_key = firebase_key;
//    }
}
