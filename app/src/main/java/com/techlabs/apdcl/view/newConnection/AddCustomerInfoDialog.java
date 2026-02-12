package com.techlabs.apdcl.view.newConnection;

import static com.google.firebase.remoteconfig.FirebaseRemoteConfig.TAG;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.snackbar.Snackbar;
import com.google.gson.JsonObject;
import com.techlabs.apdcl.DataBase.Room.AppDatabase;
import com.techlabs.apdcl.DataBase.Room.CustomerData;
import com.techlabs.apdcl.R;
import com.techlabs.apdcl.Utils.ListDataManager;
import com.techlabs.apdcl.databinding.AddCustomerLayoutBinding;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddCustomerInfoDialog extends Dialog {

    private AddCustomerLayoutBinding binding;
    private String phase;
    private String phaseType;
    private LayoutInflater layoutInflater;
    private List<View> viewList = new ArrayList<>();
    private int a = 1;
    private String applicationID;
    private AppDatabase database;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Set<String> existingCustomerNumbers = new HashSet<>();



    public AddCustomerInfoDialog(@NonNull Context context, String phaseType, String phase, String applicationID) {
        super(context);
        this.phaseType = phaseType;
        this.phase = phase;
        this.applicationID = applicationID;
        this.database = AppDatabase.getInstance(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = AddCustomerLayoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        layoutInflater = getLayoutInflater();

        View child = layoutInflater.inflate(R.layout.add_header_title_layout, null);
        binding.dynamicLayout.addView(child);

        final int random = new Random().nextInt(61) + 20;

        if (phaseType.equals("ThreePhase")) {
            View child1 = layoutInflater.inflate(R.layout.three_phase_layout, null);
            child1.setTag("7");
            binding.dynamicLayout.addView(child1);
            viewList.add(child1);
            EditText custNo = child1.findViewById(R.id.customerNumber);
            String combinedData = random + "-" + a;
            custNo.setText(combinedData);
        } else {
            if (phase.equals("1")) {
                View byPhaseALayout = layoutInflater.inflate(R.layout.by_phase_a_layout, null);
                byPhaseALayout.setTag("1");
                binding.dynamicLayout.addView(byPhaseALayout);
                viewList.add(byPhaseALayout);

                EditText editText = byPhaseALayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
            } else if (phase.equals("2")) {
                View byPhaseBLayout = layoutInflater.inflate(R.layout.by_phase_b_layout, null);
                byPhaseBLayout.setTag("2");
                binding.dynamicLayout.addView(byPhaseBLayout);
                viewList.add(byPhaseBLayout);

                EditText editText = byPhaseBLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
            } else if (phase.equals("3")) {
                View byPhaseCLayout = layoutInflater.inflate(R.layout.by_phase_c_layout, null);
                byPhaseCLayout.setTag("3");
                binding.dynamicLayout.addView(byPhaseCLayout);
                viewList.add(byPhaseCLayout);

                EditText editText = byPhaseCLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
            } else if (phase.equals("4")) {
                View byPhaseABLayout = layoutInflater.inflate(R.layout.by_phase_ab_layout, null);
                byPhaseABLayout.setTag("4");
                binding.dynamicLayout.addView(byPhaseABLayout);
                viewList.add(byPhaseABLayout);

                EditText editText = byPhaseABLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
            } else if (phase.equals("5")) {
                View byPhaseACLayout = layoutInflater.inflate(R.layout.by_phase_ac_layout, null);
                byPhaseACLayout.setTag("5");
                binding.dynamicLayout.addView(byPhaseACLayout);
                viewList.add(byPhaseACLayout);

                EditText editText = byPhaseACLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
            } else if (phase.equals("6")) {
                View byPhaseBCLayout = layoutInflater.inflate(R.layout.by_phase_bc_layout, null);
                byPhaseBCLayout.setTag("6");
                binding.dynamicLayout.addView(byPhaseBCLayout);
                viewList.add(byPhaseBCLayout);

                EditText editText = byPhaseBCLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
            } else {
                View byPhaseABCLayout = layoutInflater.inflate(R.layout.by_phase_abc_layout, null);
                binding.dynamicLayout.addView(byPhaseABCLayout);
                byPhaseABCLayout.setTag("7");
                viewList.add(byPhaseABCLayout);

                EditText editText = byPhaseABCLayout.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + a;
                editText.setText(combinedData);
            }
        }

        binding.okbtn.setOnClickListener(v -> {
            checkDetails();
        });

        binding.add.setOnClickListener(v -> {
            addDynamicViews(random, a++);
        });

        binding.remove.setOnClickListener(v -> {
            removeDynamicViews();
        });

        binding.canclebtn.setOnClickListener(v -> {
            dismiss();
        });

        loadSavedData();
    }
    private void loadSavedData() {
        new Thread(() -> {
            try {
                List<CustomerData> customerDataList = database.customerDataDao().getCustomerDataByApplicationID(applicationID);
                Log.d(TAG, "Found " + (customerDataList != null ? customerDataList.size() : 0) + " saved entries for applicationID: " + applicationID);
                if (customerDataList != null && !customerDataList.isEmpty()) {
                    Set<String> seenCustomerNumbers = new HashSet<>();
                    List<CustomerData> deduplicatedList = new ArrayList<>();
                    for (CustomerData data : customerDataList) {
                        JSONObject json = new JSONObject(data.getJsonString());
                        String customerNumber = json.optString("CustomerNumber", "");
                        if (!seenCustomerNumbers.contains(customerNumber)) {
                            seenCustomerNumbers.add(customerNumber);
                            deduplicatedList.add(data);
                            existingCustomerNumbers.add(customerNumber);
                        } else {
                            Log.d(TAG, "Skipping duplicate CustomerNumber: " + customerNumber);
                        }
                    }

                    new Handler(Looper.getMainLooper()).post(() -> {
                        try {
                            viewList.clear();
                            binding.dynamicLayout.removeAllViews();
                            binding.dynamicLayout.addView(layoutInflater.inflate(R.layout.add_header_title_layout, null));

                            for (int i = 0; i < deduplicatedList.size(); i++) {
                                CustomerData data = deduplicatedList.get(i);
                                String jsonString = data.getJsonString();

                                int layoutId = phaseType.equals("ThreePhase") ? R.layout.by_phase_abc_layout :
                                        phase.equals("1") ? R.layout.by_phase_a_layout :
                                        phase.equals("2") ? R.layout.by_phase_b_layout :
                                        phase.equals("3") ? R.layout.by_phase_c_layout :
                                        phase.equals("4") ? R.layout.by_phase_ab_layout :
                                        phase.equals("5") ? R.layout.by_phase_ac_layout :
                                        phase.equals("6") ? R.layout.by_phase_bc_layout :
                                        R.layout.by_phase_abc_layout;
                                View view = layoutInflater.inflate(layoutId, null);
                                String phaseIndex = phaseType.equals("ThreePhase") ? "7" : phase;
                                view.setTag(phaseIndex);

                                binding.dynamicLayout.addView(view);
                                viewList.add(view);

                                JSONObject json = new JSONObject(jsonString);
                                TextView phaseView = view.findViewById(getPhaseTextViewId(phaseIndex));
                                EditText custNumber = view.findViewById(R.id.customerNumber);
                                Spinner custSpinner = view.findViewById(R.id.cust_type_spinnerBar);
                                Spinner statusSpinner = view.findViewById(R.id.statusSpinnerBar);
                                JSONObject phaseData = json.optJSONObject("Phase");
                                JSONObject actualKW = json.optJSONObject("ActualKW");
                                JSONObject connectedKVA = json.optJSONObject("ConnectedKVA");
                                JSONObject customerCount = json.optJSONObject("CustomerCount");

                                if (custNumber != null) {
                                    custNumber.setText(json.optString("CustomerNumber", ""));
                                }
                                if (custSpinner != null) {
                                    setSpinnerSelection(custSpinner, json.optString("CustomerType", ""));
                                }
                                if (statusSpinner != null) {
                                    setSpinnerSelection(statusSpinner, json.optString("Status", "").equals("0") ? "Connected" : "Disconnected");
                                }
                                if (phaseView != null && phaseData != null) {
                                    phaseView.setText(phaseData.optString(phaseIndex, phase));
                                }

                                if (phaseIndex.equals("7")) {
                                    EditText actualAKva = view.findViewById(R.id.actualAKva);
                                    EditText connectedAKva = view.findViewById(R.id.connectedAKva);
                                    EditText custACount = view.findViewById(R.id.customerACount);
                                    if (actualAKva != null && actualKW != null) {
                                        actualAKva.setText(actualKW.optString("1", ""));
                                    }
                                    if (connectedAKva != null && connectedKVA != null) {
                                        connectedAKva.setText(connectedKVA.optString("1", ""));
                                    }
                                    if (custACount != null && customerCount != null) {
                                        custACount.setText(customerCount.optString("1", ""));
                                    }

                                    EditText actualBKva = view.findViewById(R.id.actualBKva);
                                    EditText connectedBKva = view.findViewById(R.id.connectedBKva);
                                    EditText custBCount = view.findViewById(R.id.customerBCount);
                                    if (actualBKva != null && actualKW != null) {
                                        actualBKva.setText(actualKW.optString("2", ""));
                                    }
                                    if (connectedBKva != null && connectedKVA != null) {
                                        connectedBKva.setText(connectedKVA.optString("2", ""));
                                    }
                                    if (custBCount != null && customerCount != null) {
                                        custBCount.setText(customerCount.optString("2", ""));
                                    }

                                    EditText actualCKva = view.findViewById(R.id.actualCKva);
                                    EditText connectedCKva = view.findViewById(R.id.connectedCKva);
                                    EditText custCCount = view.findViewById(R.id.customerCCount);
                                    if (actualCKva != null && actualKW != null) {
                                        actualCKva.setText(actualKW.optString("3", ""));
                                    }
                                    if (connectedCKva != null && connectedKVA != null) {
                                        connectedCKva.setText(connectedKVA.optString("3", ""));
                                    }
                                    if (custCCount != null && customerCount != null) {
                                        custCCount.setText(customerCount.optString("3", ""));
                                    }
                                } else {
                                    EditText actualKw = view.findViewById(getActualKvaId(phaseIndex));
                                    EditText connectedKva = view.findViewById(getConnectedKvaId(phaseIndex));
                                    EditText custCount = view.findViewById(getCustCountId(phaseIndex));
                                    if (actualKw != null && actualKW != null) {
                                        actualKw.setText(actualKW.optString(phaseIndex, ""));
                                    }
                                    if (connectedKva != null && connectedKVA != null) {
                                        connectedKva.setText(connectedKVA.optString(phaseIndex, ""));
                                    }
                                    if (custCount != null && customerCount != null) {
                                        custCount.setText(customerCount.optString(phaseIndex, ""));
                                    }
                                }
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing JSON: " + e.getMessage(), e);
                        }
                    });
                } else {
                    Log.d(TAG, "No saved data found for applicationID: " + applicationID);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error querying database: " + e.getMessage(), e);
            }
        }).start();
    }
    private int getPhaseTextViewId(String phase) {
        switch (phase) {
            case "1": return R.id.aPhase;
            case "2": return R.id.bPhase;
            case "3": return R.id.cPhase;
            case "4": return R.id.aPhase; // Adjust for AB
            case "5": return R.id.aPhase; // Adjust for AC
            case "6": return R.id.bPhase; // Adjust for BC
            case "7": return R.id.Phase;
            default: return R.id.aPhase; // Fallback
        }
    }
    private int getActualKvaId(String phase) {
        switch (phase) {
            case "1": return R.id.actualAKva;
            case "2": return R.id.actualBKva;
            case "3": return R.id.actualCKva;
            case "7": return R.id.actualKva;
            default: return R.id.actualAKva;
        }
    }
    private int getConnectedKvaId(String phase) {
        switch (phase) {
            case "1": return R.id.connectedAKva;
            case "2": return R.id.connectedBKva;
            case "3": return R.id.connectedCKva;
            case "7": return R.id.connectedKva;
            default: return R.id.connectedAKva;
        }
    }
    private int getCustCountId(String phase) {
        switch (phase) {
            case "1": return R.id.customerACount;
            case "2": return R.id.customerBCount;
            case "3": return R.id.customerCCount;
            case "7": return R.id.custCount;
            default: return R.id.customerACount;
        }
    }
    private void setSpinnerSelection(Spinner spinner, String value) {
        try {
            ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
            if (adapter == null || value == null) {
                return;
            }
            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                    spinner.setSelection(i);
                    return;
                }
            }
        } catch (Exception e) {
            Log.e("", "Error setting spinner selection: " + e.getMessage());
        }
    }

    private void checkDetails() {
        if (phaseType.equals("ThreePhase")) {
            try {
                int viewSize = binding.dynamicLayout.getChildCount();
                for (int i = 0; i < viewSize - 1; i++) {
                    JsonObject jsonObject = new JsonObject();
                    EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                    String customerNumber = "";
                    if (!custNumber.getText().toString().isEmpty()) {
                        customerNumber = custNumber.getText().toString().trim();
                        jsonObject.addProperty("CustomerNumber", customerNumber);
                    }

                    Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                    if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                        jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                    }

                    Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                    if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                        jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                    }

                    TextView phase = viewList.get(i).findViewById(R.id.Phase);
                    if (!phase.getText().toString().isEmpty()) {
                        JsonObject phaseObject = new JsonObject();
                        phaseObject.addProperty("1", "0");
                        phaseObject.addProperty("2", "0");
                        phaseObject.addProperty("3", "0");
                        phaseObject.addProperty("7", "7");
                        jsonObject.add("Phase", phaseObject);
                    }

                    EditText actualKw = viewList.get(i).findViewById(R.id.actualKva);
                    JsonObject actualKvaObject = new JsonObject();
                    actualKvaObject.addProperty("1", "0");
                    actualKvaObject.addProperty("2", "0");
                    actualKvaObject.addProperty("3", "0");
                    actualKvaObject.addProperty("7", !actualKw.getText().toString().isEmpty() ? actualKw.getText().toString().trim() : "0.0");
                    jsonObject.add("ActualKW", actualKvaObject);

                    EditText connectedKva = viewList.get(i).findViewById(R.id.connectedKva);
                    JsonObject connectedKvaObject = new JsonObject();
                    connectedKvaObject.addProperty("1", "0");
                    connectedKvaObject.addProperty("2", "0");
                    connectedKvaObject.addProperty("3", "0");
                    connectedKvaObject.addProperty("7", !connectedKva.getText().toString().isEmpty() ? connectedKva.getText().toString().trim() : "0.0");
                    jsonObject.add("ConnectedKVA", connectedKvaObject);

                    EditText custCount = viewList.get(i).findViewById(R.id.custCount);
                    JsonObject customerCountObject = new JsonObject();
                    customerCountObject.addProperty("1", "0");
                    customerCountObject.addProperty("2", "0");
                    customerCountObject.addProperty("3", "0");
                    customerCountObject.addProperty("7", !custCount.getText().toString().isEmpty() ? custCount.getText().toString().trim() : "0.0");
                    jsonObject.add("CustomerCount", customerCountObject);

                    String jsonString = jsonObject.toString();
                    CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                    String finalCustomerNumber = customerNumber;
                    executor.execute(() -> {
                        CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                        if (existingData != null) {
                            database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                        } else {
                            database.customerDataDao().insert(customerData);
                        }
                    });
                    ListDataManager.sendData(jsonObject);
                }
                dismiss();
            } catch (Exception e) {
                Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                dismiss();
            }
        } else {
            if (phase.equals("1")) {
                try {
                    int viewSize = binding.dynamicLayout.getChildCount();
                    for (int i = 0; i < viewSize - 1; i++) {
                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        String customerNumber = "";
                        if (!custNumber.getText().toString().isEmpty()) {
                            customerNumber = custNumber.getText().toString().trim();
                            jsonObject.addProperty("CustomerNumber", customerNumber);
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                        }

                        TextView phase = viewList.get(i).findViewById(R.id.aPhase);
                        if (!phase.getText().toString().isEmpty()) {
                            JsonObject phaseObject = new JsonObject();
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "0");
                            phaseObject.addProperty("3", "0");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualKw = viewList.get(i).findViewById(R.id.actualAKva);
                        JsonObject actualKvaObject = new JsonObject();
                        actualKvaObject.addProperty("1", !actualKw.getText().toString().isEmpty() ? actualKw.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("2", "0");
                        actualKvaObject.addProperty("3", "0");
                        actualKvaObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", actualKvaObject);

                        EditText connectedKva = viewList.get(i).findViewById(R.id.connectedAKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        connectedKvaObject.addProperty("1", !connectedKva.getText().toString().isEmpty() ? connectedKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("2", "0");
                        connectedKvaObject.addProperty("3", "0");
                        connectedKvaObject.addProperty("7", "0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);

                        EditText custCount = viewList.get(i).findViewById(R.id.customerACount);
                        JsonObject customerCountObject = new JsonObject();
                        customerCountObject.addProperty("1", !custCount.getText().toString().isEmpty() ? custCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("2", "0");
                        customerCountObject.addProperty("3", "0");
                        customerCountObject.addProperty("7", "0");
                        jsonObject.add("CustomerCount", customerCountObject);

                        String jsonString = jsonObject.toString();
                        CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                        String finalCustomerNumber = customerNumber;
                        executor.execute(() -> {
                            CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                            if (existingData != null) {
                                database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                            } else {
                                database.customerDataDao().insert(customerData);
                            }
                        });
                        ListDataManager.sendData(jsonObject);
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                    dismiss();
                }
            } else if (phase.equals("2")) {
                try {
                    int viewSize = binding.dynamicLayout.getChildCount();
                    for (int i = 0; i < viewSize - 1; i++) {
                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        String customerNumber = "";
                        if (!custNumber.getText().toString().isEmpty()) {
                            customerNumber = custNumber.getText().toString().trim();
                            jsonObject.addProperty("CustomerNumber", customerNumber);
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                        }

                        TextView phase = viewList.get(i).findViewById(R.id.bPhase);
                        if (!phase.getText().toString().isEmpty()) {
                            JsonObject phaseObject = new JsonObject();
                            phaseObject.addProperty("1", "0");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "0");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualKva = viewList.get(i).findViewById(R.id.actualBKva);
                        JsonObject actualKvaObject = new JsonObject();
                        actualKvaObject.addProperty("1", "0");
                        actualKvaObject.addProperty("2", !actualKva.getText().toString().isEmpty() ? actualKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("3", "0");
                        actualKvaObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", actualKvaObject);

                        EditText connectedKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        connectedKvaObject.addProperty("1", "0");
                        connectedKvaObject.addProperty("2", !connectedKva.getText().toString().isEmpty() ? connectedKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("3", "0");
                        connectedKvaObject.addProperty("7", "0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);

                        EditText custCount = viewList.get(i).findViewById(R.id.customerBCount);
                        JsonObject customerCountObject = new JsonObject();
                        customerCountObject.addProperty("1", "0");
                        customerCountObject.addProperty("2", !custCount.getText().toString().isEmpty() ? custCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("3", "0");
                        customerCountObject.addProperty("7", "0");
                        jsonObject.add("CustomerCount", customerCountObject);

                        String jsonString = jsonObject.toString();
                        CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                        String finalCustomerNumber = customerNumber;
                        executor.execute(() -> {
                            CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                            if (existingData != null) {
                                database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                            } else {
                                database.customerDataDao().insert(customerData);
                            }
                        });
                        ListDataManager.sendData(jsonObject);
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                    dismiss();
                }
            } else if (phase.equals("3")) {
                try {
                    int viewSize = binding.dynamicLayout.getChildCount();
                    for (int i = 0; i < viewSize - 1; i++) {
                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        String customerNumber = "";
                        if (!custNumber.getText().toString().isEmpty()) {
                            customerNumber = custNumber.getText().toString().trim();
                            jsonObject.addProperty("CustomerNumber", customerNumber);
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                        }

                        TextView phase = viewList.get(i).findViewById(R.id.cPhase);
                        if (!phase.getText().toString().isEmpty()) {
                            JsonObject phaseObject = new JsonObject();
                            phaseObject.addProperty("1", "0");
                            phaseObject.addProperty("2", "0");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualKva = viewList.get(i).findViewById(R.id.actualCKva);
                        JsonObject actualKvaObject = new JsonObject();
                        actualKvaObject.addProperty("1", "0");
                        actualKvaObject.addProperty("2", "0");
                        actualKvaObject.addProperty("3", !actualKva.getText().toString().isEmpty() ? actualKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", actualKvaObject);

                        EditText connectedKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        connectedKvaObject.addProperty("1", "0");
                        connectedKvaObject.addProperty("2", "0");
                        connectedKvaObject.addProperty("3", !connectedKva.getText().toString().isEmpty() ? connectedKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("7", "0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);

                        EditText custCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject customerCountObject = new JsonObject();
                        customerCountObject.addProperty("1", "0");
                        customerCountObject.addProperty("2", "0");
                        customerCountObject.addProperty("3", !custCount.getText().toString().isEmpty() ? custCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("7", "0");
                        jsonObject.add("CustomerCount", customerCountObject);

                        String jsonString = jsonObject.toString();
                        CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                        String finalCustomerNumber = customerNumber;
                        executor.execute(() -> {
                            CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                            if (existingData != null) {
                                database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                            } else {
                                database.customerDataDao().insert(customerData);
                            }
                        });
                        ListDataManager.sendData(jsonObject);
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                    dismiss();
                }
            } else if (phase.equals("4")) {
                try {
                    int viewSize = binding.dynamicLayout.getChildCount();
                    for (int i = 0; i < viewSize - 1; i++) {
                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        String customerNumber = "";
                        if (!custNumber.getText().toString().isEmpty()) {
                            customerNumber = custNumber.getText().toString().trim();
                            jsonObject.addProperty("CustomerNumber", customerNumber);
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                        }

                        TextView aPhase = viewList.get(i).findViewById(R.id.aPhase);
                        TextView bPhase = viewList.get(i).findViewById(R.id.bPhase);
                        if (!aPhase.getText().toString().isEmpty() && !bPhase.getText().toString().isEmpty()) {
                            JsonObject phaseObject = new JsonObject();
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "0");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualAKva = viewList.get(i).findViewById(R.id.actualAKva);
                        EditText actualBKva = viewList.get(i).findViewById(R.id.actualBKva);
                        JsonObject actualKvaObject = new JsonObject();
                        actualKvaObject.addProperty("1", !actualAKva.getText().toString().isEmpty() ? actualAKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("2", !actualBKva.getText().toString().isEmpty() ? actualBKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("3", "0");
                        actualKvaObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", actualKvaObject);

                        EditText connectedAKva = viewList.get(i).findViewById(R.id.connectedAKva);
                        EditText connectedBKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        connectedKvaObject.addProperty("1", !connectedAKva.getText().toString().isEmpty() ? connectedAKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("2", !connectedBKva.getText().toString().isEmpty() ? connectedBKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("3", "0");
                        connectedKvaObject.addProperty("7", "0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);

                        EditText custACount = viewList.get(i).findViewById(R.id.customerACount);
                        EditText custBCount = viewList.get(i).findViewById(R.id.customerBCount);
                        JsonObject customerCountObject = new JsonObject();
                        customerCountObject.addProperty("1", !custACount.getText().toString().isEmpty() ? custACount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("2", !custBCount.getText().toString().isEmpty() ? custBCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("3", "0");
                        customerCountObject.addProperty("7", "0");
                        jsonObject.add("CustomerCount", customerCountObject);

                        String jsonString = jsonObject.toString();
                        CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                        String finalCustomerNumber = customerNumber;
                        executor.execute(() -> {
                            CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                            if (existingData != null) {
                                database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                            } else {
                                database.customerDataDao().insert(customerData);
                            }
                        });
                        ListDataManager.sendData(jsonObject);
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                    dismiss();
                }
            } else if (phase.equals("5")) {
                try {
                    int viewSize = binding.dynamicLayout.getChildCount();
                    for (int i = 0; i < viewSize - 1; i++) {
                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        String customerNumber = "";
                        if (!custNumber.getText().toString().isEmpty()) {
                            customerNumber = custNumber.getText().toString().trim();
                            jsonObject.addProperty("CustomerNumber", customerNumber);
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                        }

                        TextView aPhase = viewList.get(i).findViewById(R.id.aPhase);
                        TextView cPhase = viewList.get(i).findViewById(R.id.cPhase);
                        if (!aPhase.getText().toString().isEmpty() && !cPhase.getText().toString().isEmpty()) {
                            JsonObject phaseObject = new JsonObject();
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "0");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualAKva = viewList.get(i).findViewById(R.id.actualAKva);
                        EditText actualCKva = viewList.get(i).findViewById(R.id.actualCKva);
                        JsonObject actualKvaObject = new JsonObject();
                        actualKvaObject.addProperty("1", !actualAKva.getText().toString().isEmpty() ? actualAKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("2", "0");
                        actualKvaObject.addProperty("3", !actualCKva.getText().toString().isEmpty() ? actualCKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", actualKvaObject);

                        EditText connectedAKva = viewList.get(i).findViewById(R.id.connectedAKva);
                        EditText connectedCKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        connectedKvaObject.addProperty("1", !connectedAKva.getText().toString().isEmpty() ? connectedAKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("2", "0");
                        connectedKvaObject.addProperty("3", !connectedCKva.getText().toString().isEmpty() ? connectedCKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("7", "0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);

                        EditText custACount = viewList.get(i).findViewById(R.id.customerACount);
                        EditText custCCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject customerCountObject = new JsonObject();
                        customerCountObject.addProperty("1", !custACount.getText().toString().isEmpty() ? custACount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("2", "0");
                        customerCountObject.addProperty("3", !custCCount.getText().toString().isEmpty() ? custCCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("7", "0");
                        jsonObject.add("CustomerCount", customerCountObject);

                        String jsonString = jsonObject.toString();
                        CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                        String finalCustomerNumber = customerNumber;
                        executor.execute(() -> {
                            CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                            if (existingData != null) {
                                database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                            } else {
                                database.customerDataDao().insert(customerData);
                            }
                        });
                        ListDataManager.sendData(jsonObject);
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                    dismiss();
                }
            } else if (phase.equals("6")) {
                try {
                    int viewSize = binding.dynamicLayout.getChildCount();
                    for (int i = 0; i < viewSize - 1; i++) {
                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        String customerNumber = "";
                        if (!custNumber.getText().toString().isEmpty()) {
                            customerNumber = custNumber.getText().toString().trim();
                            jsonObject.addProperty("CustomerNumber", customerNumber);
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                        }

                        TextView bPhase = viewList.get(i).findViewById(R.id.bPhase);
                        TextView cPhase = viewList.get(i).findViewById(R.id.cPhase);
                        if (!bPhase.getText().toString().isEmpty() && !cPhase.getText().toString().isEmpty()) {
                            JsonObject phaseObject = new JsonObject();
                            phaseObject.addProperty("1", "0");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualBKva = viewList.get(i).findViewById(R.id.actualBKva);
                        EditText actualCKva = viewList.get(i).findViewById(R.id.actualCKva);
                        JsonObject actualKvaObject = new JsonObject();
                        actualKvaObject.addProperty("1", "0");
                        actualKvaObject.addProperty("2", !actualBKva.getText().toString().isEmpty() ? actualBKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("3", !actualCKva.getText().toString().isEmpty() ? actualCKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", actualKvaObject);

                        EditText connectedBKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        EditText connectedCKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        connectedKvaObject.addProperty("1", "0");
                        connectedKvaObject.addProperty("2", !connectedBKva.getText().toString().isEmpty() ? connectedBKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("3", !connectedCKva.getText().toString().isEmpty() ? connectedCKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("7", "0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);

                        EditText custBCount = viewList.get(i).findViewById(R.id.customerBCount);
                        EditText custCCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject customerCountObject = new JsonObject();
                        customerCountObject.addProperty("1", "0");
                        customerCountObject.addProperty("2", !custBCount.getText().toString().isEmpty() ? custBCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("3", !custCCount.getText().toString().isEmpty() ? custCCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("7", "0");
                        jsonObject.add("CustomerCount", customerCountObject);

                        String jsonString = jsonObject.toString();
                        CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                        String finalCustomerNumber = customerNumber;
                        executor.execute(() -> {
                            CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                            if (existingData != null) {
                                database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                            } else {
                                database.customerDataDao().insert(customerData);
                            }
                        });
                        ListDataManager.sendData(jsonObject);
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                    dismiss();
                }
            } else {
                try {
                    int viewSize = binding.dynamicLayout.getChildCount();
                    for (int i = 0; i < viewSize - 1; i++) {
                        JsonObject jsonObject = new JsonObject();
                        EditText custNumber = viewList.get(i).findViewById(R.id.customerNumber);
                        String customerNumber = "";
                        if (!custNumber.getText().toString().isEmpty()) {
                            customerNumber = custNumber.getText().toString().trim();
                            jsonObject.addProperty("CustomerNumber", customerNumber);
                        }

                        Spinner custSpinner = viewList.get(i).findViewById(R.id.cust_type_spinnerBar);
                        if (!custSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("CustomerType", custSpinner.getSelectedItem().toString().trim());
                        }

                        Spinner statusSpinner = viewList.get(i).findViewById(R.id.statusSpinnerBar);
                        if (!statusSpinner.getSelectedItem().toString().isEmpty()) {
                            jsonObject.addProperty("Status", statusSpinner.getSelectedItem().equals("Connected") ? "0" : "1");
                        }

                        TextView aPhase = viewList.get(i).findViewById(R.id.aPhase);
                        TextView bPhase = viewList.get(i).findViewById(R.id.bPhase);
                        TextView cPhase = viewList.get(i).findViewById(R.id.cPhase);
                        if (!aPhase.getText().toString().isEmpty() && !bPhase.getText().toString().isEmpty() && !cPhase.getText().toString().isEmpty()) {
                            JsonObject phaseObject = new JsonObject();
                            phaseObject.addProperty("1", "1");
                            phaseObject.addProperty("2", "1");
                            phaseObject.addProperty("3", "1");
                            phaseObject.addProperty("7", "0");
                            jsonObject.add("Phase", phaseObject);
                        }

                        EditText actualAKva = viewList.get(i).findViewById(R.id.actualAKva);
                        EditText actualBKva = viewList.get(i).findViewById(R.id.actualBKva);
                        EditText actualCKva = viewList.get(i).findViewById(R.id.actualCKva);
                        JsonObject actualKvaObject = new JsonObject();
                        actualKvaObject.addProperty("1", !actualAKva.getText().toString().isEmpty() ? actualAKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("2", !actualBKva.getText().toString().isEmpty() ? actualBKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("3", !actualCKva.getText().toString().isEmpty() ? actualCKva.getText().toString().trim() : "0.0");
                        actualKvaObject.addProperty("7", "0");
                        jsonObject.add("ActualKW", actualKvaObject);

                        EditText connectedAKva = viewList.get(i).findViewById(R.id.connectedAKva);
                        EditText connectedBKva = viewList.get(i).findViewById(R.id.connectedBKva);
                        EditText connectedCKva = viewList.get(i).findViewById(R.id.connectedCKva);
                        JsonObject connectedKvaObject = new JsonObject();
                        connectedKvaObject.addProperty("1", !connectedAKva.getText().toString().isEmpty() ? connectedAKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("2", !connectedBKva.getText().toString().isEmpty() ? connectedBKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("3", !connectedCKva.getText().toString().isEmpty() ? connectedCKva.getText().toString().trim() : "0.0");
                        connectedKvaObject.addProperty("7", "0");
                        jsonObject.add("ConnectedKVA", connectedKvaObject);

                        EditText custACount = viewList.get(i).findViewById(R.id.customerACount);
                        EditText custBCount = viewList.get(i).findViewById(R.id.customerBCount);
                        EditText custCCount = viewList.get(i).findViewById(R.id.customerCCount);
                        JsonObject customerCountObject = new JsonObject();
                        customerCountObject.addProperty("1", !custACount.getText().toString().isEmpty() ? custACount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("2", !custBCount.getText().toString().isEmpty() ? custBCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("3", !custCCount.getText().toString().isEmpty() ? custCCount.getText().toString().trim() : "0.0");
                        customerCountObject.addProperty("7", "0");
                        jsonObject.add("CustomerCount", customerCountObject);

                        String jsonString = jsonObject.toString();
                        CustomerData customerData = new CustomerData(jsonString, phaseType, this.phase, applicationID);
                        String finalCustomerNumber = customerNumber;
                        executor.execute(() -> {
                            CustomerData existingData = database.customerDataDao().getCustomerDataByCustomerNumber(finalCustomerNumber, applicationID);
                            if (existingData != null) {
                                database.customerDataDao().updateCustomerData(finalCustomerNumber, applicationID, jsonString);
                            } else {
                                database.customerDataDao().insert(customerData);
                            }
                        });
                        ListDataManager.sendData(jsonObject);
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error in checkDetails: " + e.getMessage(), e);
                    dismiss();
                }
            }
        }
    }
    private void removeDynamicViews() {
        try {
            if (viewList.size() > 1) {
                View viewToRemove = viewList.get(viewList.size() - 1);
                EditText custNumber = viewToRemove.findViewById(R.id.customerNumber);
                String customerNumber = custNumber != null ? custNumber.getText().toString().trim() : "";

                binding.dynamicLayout.removeViewAt(viewList.size() - 1);
                viewList.remove(viewList.size() - 1);

                if (!customerNumber.isEmpty()) {
                    executor.execute(() -> {
                        database.customerDataDao().deleteByCustomerNumber(customerNumber, applicationID);
                        new Handler(Looper.getMainLooper()).post(this::loadSavedData);
                    });
                }
            } else {
                Snackbar.make(binding.getRoot(), "The load must have at least one customer.", Snackbar.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error removing view: " + e.getMessage(), e);
        }
    }

    private void addDynamicViews(int random, int a) {
        try {
            if (phaseType.equals("ThreePhase")) {
                View child1 = layoutInflater.inflate(R.layout.three_phase_layout, null);
                binding.dynamicLayout.addView(child1);
                viewList.add(child1);
                EditText custNo = child1.findViewById(R.id.customerNumber);
                String combinedData = random + "-" + ++a;
                custNo.setText(combinedData);
            } else {
                if (phase.equals("1")) {
                    View byPhaseALayout = layoutInflater.inflate(R.layout.by_phase_a_layout, null);
                    binding.dynamicLayout.addView(byPhaseALayout);
                    viewList.add(byPhaseALayout);

                    EditText editText = byPhaseALayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                } else if (phase.equals("2")) {
                    View byPhaseBLayout = layoutInflater.inflate(R.layout.by_phase_b_layout, null);
                    binding.dynamicLayout.addView(byPhaseBLayout);
                    viewList.add(byPhaseBLayout);

                    EditText editText = byPhaseBLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                } else if (phase.equals("3")) {
                    View byPhaseCLayout = layoutInflater.inflate(R.layout.by_phase_c_layout, null);
                    binding.dynamicLayout.addView(byPhaseCLayout);
                    viewList.add(byPhaseCLayout);

                    EditText editText = byPhaseCLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                } else if (phase.equals("4")) {
                    View byPhaseABLayout = layoutInflater.inflate(R.layout.by_phase_ab_layout, null);
                    binding.dynamicLayout.addView(byPhaseABLayout);
                    viewList.add(byPhaseABLayout);

                    EditText editText = byPhaseABLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                } else if (phase.equals("5")) {
                    View byPhaseACLayout = layoutInflater.inflate(R.layout.by_phase_ac_layout, null);
                    binding.dynamicLayout.addView(byPhaseACLayout);
                    viewList.add(byPhaseACLayout);

                    EditText editText = byPhaseACLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                } else if (phase.equals("6")) {
                    View byPhaseBCLayout = layoutInflater.inflate(R.layout.by_phase_bc_layout, null);
                    binding.dynamicLayout.addView(byPhaseBCLayout);
                    viewList.add(byPhaseBCLayout);

                    EditText editText = byPhaseBCLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);

                } else {
                    @SuppressLint("InflateParams")
                    View byPhaseABCLayout = layoutInflater.inflate(R.layout.by_phase_abc_layout, null);
                    binding.dynamicLayout.addView(byPhaseABCLayout);
                    viewList.add(byPhaseABCLayout);

                    EditText editText = byPhaseABCLayout.findViewById(R.id.customerNumber);
                    String combinedData = random + "-" + ++a;
                    editText.setText(combinedData);
                }
            }
        } catch (Exception e) {
            e.getLocalizedMessage();
        }
    }

    @Override
    public void dismiss() {
        super.dismiss();
        binding = null;
    }
}
