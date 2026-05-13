package com.ghs.fueltopup.Activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.ghs.fueltopup.R;
import com.ghs.fueltopup.model.AttendanceData;
import com.ghs.fueltopup.response.MasterCardswipedResponse;
import com.ghs.fueltopup.response.MasterTankStatusResponse;
import com.ghs.fueltopup.retrofit_interface.GetDataService;
import com.ghs.fueltopup.retrofit_interface.RetrofitClientInstance;
import com.ghs.fueltopup.util.SharedPref;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AttendanceActivity extends AppCompatActivity {
    private static final int PERMISSION_REQUEST_CODE = 123;
    EditText et_pgid, et_pgname;
    TextView tv_vno, tv_state, tv_version;
    Button btn_continue;
    SharedPref sharedPref;
    Context ctx;
    GetDataService service;
    Spinner spinner_language;

    public static void startActivity(Context ctx) {
        Intent intent = new Intent(ctx, AttendanceActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        service = RetrofitClientInstance.getRetrofitInstance().create(GetDataService.class);
        ctx = this;
        sharedPref = new SharedPref(ctx);

        et_pgid = findViewById(R.id.et_pgid);
        et_pgname = findViewById(R.id.et_pgname);
        tv_vno = findViewById(R.id.tv_vno);
        tv_state = findViewById(R.id.tv_state);
        btn_continue = findViewById(R.id.btn_continue);
        tv_version = findViewById(R.id.tv_version);
        String appVersion = sharedPref.getVersion(); // Retrieve version from Shared Preferences
        if (appVersion != null && !appVersion.isEmpty()) {
            tv_version.setText("Version : " + appVersion);
        } else {
            tv_version.setText("Version : N/A");
        }
       // tv_version = findViewById(R.id.tv_version);
       // tv_version.setText("Version : " + currentVersionCode());
        //tv_vno.setText(sharedPref.getVehicle_number());
        tv_state.setText(SharedPref.getState_account_id());
        spinner_language = findViewById(R.id.spinner_language);
        String vehicleNumber = SharedPref.getVehicle_number();
        Log.d("AttendanceActivity", "Retrieved Vehicle Number: " + vehicleNumber);
        if (vehicleNumber != null && !vehicleNumber.isEmpty()) {
            tv_vno.setText(vehicleNumber);
        } else {
            tv_vno.setText("No vehicle number available");
        }
        if (!sharedPref.getPermissionsGranted()) {
            requestPermissions();
        } else {
            proceedWithFunctionality();
        }


        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, getResources().getStringArray(R.array.languages_array)) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text = (TextView) view.findViewById(android.R.id.text1);
                text.setTextColor(Color.BLACK); // Set text color to white
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView text = (TextView) view.findViewById(android.R.id.text1);
                text.setTextColor(Color.BLACK); // Set text color to white
                return view;
            }
        };


        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner_language.setAdapter(adapter);


        spinner_language.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String[] languageCodes = getResources().getStringArray(R.array.languages_codes);
                String selectedLanguageCode = languageCodes[position];
                setLocale(selectedLanguageCode);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });

       btn_continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (TextUtils.isEmpty(et_pgid.getText())) {
                    Toast.makeText(AttendanceActivity.this, "Please enter Pilot Gid", Toast.LENGTH_LONG).show();
                } else if (TextUtils.isEmpty(et_pgname.getText())) {
                    Toast.makeText(AttendanceActivity.this, "Please enter Pilot Name", Toast.LENGTH_LONG).show();
                } else {
                    SharedPref.setPLoginId(et_pgid.getText().toString());
                    SharedPref.setPLoginName(et_pgname.getText().toString());
                    fetchAndSaveTankReasons();
                    fetchAndSaveCardSwipeReasons();
                    Intent intent = new Intent(AttendanceActivity.this, TransactionActivity.class);
                   // intent.putExtra("backup_vehicle", SharedPref.getBackup_vehicle());
                   // intent.putExtra("highlight_ll_vno2", true);
                    startActivity(intent);
                    finish();
                }
            }


        });
    }


    private void fetchAndSaveTankReasons() {
        Call<MasterTankStatusResponse> call = service.getMasterTankStatus();
        call.enqueue(new Callback<MasterTankStatusResponse>() {
            @Override
            public void onResponse(Call<MasterTankStatusResponse> call, Response<MasterTankStatusResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MasterTankStatusResponse.Reason> reasons = response.body().getData();

                    // Save reasons to SharedPreferences
                    Gson gson = new Gson();
                    String json = gson.toJson(reasons);
                    sharedPref.setReasons(json);

                    // Continue to FueltopupActivity
                   // Intent intent = new Intent(AttendanceActivity.this, FueltopupActivity.class);
                   //startActivity(intent);
                  //  finish();
                } else {
                    Toast.makeText(AttendanceActivity.this, "Failed to fetch reasons", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MasterTankStatusResponse> call, Throwable t) {
                Toast.makeText(AttendanceActivity.this, "Failed to fetch reasons: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void fetchAndSaveCardSwipeReasons() {
        Call<MasterCardswipedResponse> call = service.getMasterCardswipedResponse();
        call.enqueue(new Callback<MasterCardswipedResponse>() {
            @Override
            public void onResponse(Call<MasterCardswipedResponse> call, Response<MasterCardswipedResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MasterCardswipedResponse.Reason> reasons = response.body().getData();

                    // Save reasons to SharedPreferences
                    Gson gson = new Gson();
                    String json = gson.toJson(reasons);
                    sharedPref.setCardSwipeReasons(json);

                    // You can use the saved data later in your app as needed
                } else {
                    Toast.makeText(AttendanceActivity.this, "Failed to fetch card swipe reasons", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MasterCardswipedResponse> call, Throwable t) {
                Toast.makeText(AttendanceActivity.this, "Failed to fetch card swipe reasons: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }








    private void setLocale(String langCode) {
        sharedPref.setLanguage(langCode); // Save selected language preference
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        getResources().updateConfiguration(config, getBaseContext().getResources().getDisplayMetrics());

        // Update UI elements with new locale
        updateUIWithNewLocale();
    }

    private void updateUIWithNewLocale() {
        // Update text for all UI elements that need to be localized
        et_pgid.setHint(getString(R.string.pgid_hint));
        et_pgname.setHint(getString(R.string.pgname_hint));
        tv_vno.setText(SharedPref.getVehicle_number());
        tv_state.setText(SharedPref.getState_account_id());
        btn_continue.setText(getString(R.string.continue_button_text));
       // tv_version.setText(getString(R.string.version) + " " + currentVersionCode());
        // Update any other UI elements accordingly
    }


    public String currentVersionCode() {
        String cVersion = "";
        PackageManager manager = getApplicationContext().getPackageManager();
        PackageInfo info;
        try {
            info = manager.getPackageInfo(getApplicationContext().getPackageName(), 0);
            cVersion = info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return cVersion;
    }

    @Override
    public void onBackPressed() {
        // Close the app when back button is pressed
        finishAffinity();
    }


    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.CAMERA,
                        Manifest.permission.ACCESS_FINE_LOCATION
                }, PERMISSION_REQUEST_CODE);
            } else {
                proceedWithFunctionality();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this, new String[]{
                        Manifest.permission.CAMERA,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.RECEIVE_SMS
                }, PERMISSION_REQUEST_CODE);
            } else {
                proceedWithFunctionality();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                proceedWithFunctionality();
            } else {
                new AlertDialog.Builder(this)
                        .setTitle("Permissions Required")
                        .setMessage("This app requires Camera, Location, and SMS permissions to function properly. Please grant these permissions.")
                        .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Request permissions again
                                requestPermissions();
                            }
                        })
                        .setNegativeButton("Exit", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                finish();
                            }
                        })
                        .show();
            }
        }
    }


    private void proceedWithFunctionality() {
        // Add your functionality here
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences preferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("last_opened_activity", this.getClass().getName());
        editor.apply();
    }

}
