package com.techlabs.apdcl.Utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class PrefManager {
    private Context context;
    private SharedPreferences.Editor editor;
    private SharedPreferences pref;
    private  final String ISFIRSTTIMEUSER = "isFirstTimeUser";
    private  final String IsUserLogin = "isUserLogin";
    private  final String UserName = "UserName";
    private  final String UserType = "userType";
    private  final String AccessToken = "accessToken";
    private  final String type = "type";
    private  final String editMode = "editMode";
    private final String PREF_DATABASE_NAME = "DatabaseName";
    private final String ProjectName = "ProjectName";
    private final String Report = "report_selection";
    private static final String Profile_Name = "Name";

    public PrefManager(Context context) {
        this.context = context;
        this.pref = PreferenceManager.getDefaultSharedPreferences(this.context);
        this.editor = this.pref.edit();
    }

    public void setIsFirstTimeUser(Boolean z) {
        this.editor.putBoolean(ISFIRSTTIMEUSER, z);
        this.editor.commit();
    }

    public Boolean getIsFirstTimeUser() {
        return this.pref.getBoolean(ISFIRSTTIMEUSER, false);
    }

    public void setIsUserLogin(Boolean b) {
        this.editor.putBoolean(IsUserLogin, b);
        this.editor.commit();
    }

    public Boolean getIsUserLogin() {
        return this.pref.getBoolean(IsUserLogin, false);
    }

    public void setUserName(String b) {
        this.editor.putString(UserName, b);
        this.editor.commit();
    }

    public String getUserName() {
        return this.pref.getString(UserName, "");
    }

    public void setUserType(String b) {
        this.editor.putString(UserType, b);
        this.editor.commit();
    }

    public String getUserType() {
        return this.pref.getString(UserType, "");
    }

    public void setAccessToken(String b) {
        this.editor.putString(AccessToken, b);
        this.editor.commit();
    }

    public String getAccessToken() {
        return this.pref.getString(AccessToken, "");
    }

    public void clearSharedPreferences(Context context){
                editor.clear();
                editor.apply();
    }

    public void setType(String b) {
        this.editor.putString(type, b);
        this.editor.commit();
    }

    public String getType() {
        return this.pref.getString(type, "");
    }

    public void setEditMode(String b) {
        this.editor.putString(editMode, b);
        this.editor.commit();
    }

    public String getEditMode() {
        return this.pref.getString(editMode, "");
    }

    public void setDBName(String databaseName) {
        editor.putString(PREF_DATABASE_NAME, databaseName);
        editor.apply();
    }

    public String getDBName() {
        return pref.getString(PREF_DATABASE_NAME, "");
    }



    public void setProjectName(String projectName) {
        editor.putString(ProjectName, projectName);
        editor.apply();
    }

    public String getProjectName() {
        return pref.getString(ProjectName, "");
    }

    public void setReportSelection(String value) {
        editor.putString(Report, value);
        editor.apply();
    }

    public String getReportSelection() {
        return pref.getString(Report, "");
    }

    public void setName(String name) {
        pref.edit().putString(Profile_Name, name).apply();
    }
    public String getName() {
        return pref.getString(Profile_Name, "");
    }



}
