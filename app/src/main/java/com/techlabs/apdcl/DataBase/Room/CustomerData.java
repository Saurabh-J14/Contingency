package com.techlabs.apdcl.DataBase.Room;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import org.json.JSONObject;

@Entity(tableName = "customer_data")
public class CustomerData {
    @PrimaryKey(autoGenerate = true)
    public int id;

    private String jsonString;
    public String phaseType;
    public String customerNumber;

    public String phase;
    public String applicationID;

    public CustomerData(String jsonString, String phaseType, String phase, String applicationID) {
        this.jsonString = jsonString;
        this.phaseType = phaseType;
        this.phase = phase;
        this.applicationID = applicationID;
        try {
            org.json.JSONObject json = new org.json.JSONObject(jsonString);
            this.customerNumber = json.optString("CustomerNumber", "");
        } catch (Exception e) {
            this.customerNumber = "";
        }
    }
    public int getId() {
        return id;
    }

    public String getJsonString() {
        return jsonString;
    }

    public String getPhaseType() {
        return phaseType;
    }

    public String getPhase() {
        return phase;
    }

    public String getApplicationID() {
        return applicationID;
    }


    public void setId(int id) {
        this.id = id;
    }

    public void setJsonString(String jsonString) {
        this.jsonString = jsonString;
    }

    public void setPhaseType(String phaseType) {
        this.phaseType = phaseType;
    }

    public void setPhase(String phase) {
        this.phase = phase;
    }

    public void setApplicationID(String applicationID) {
        this.applicationID = applicationID;
    }

}
