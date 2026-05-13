package com.ghs.fueltopup.Activities;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.ghs.fueltopup.R;
import com.ghs.fueltopup.response.RegisterResponse;
import com.ghs.fueltopup.retrofit_interface.GetDataService;
import com.ghs.fueltopup.retrofit_interface.RetrofitClientInstance;
import com.ghs.fueltopup.util.SharedPref;
import com.ghs.fueltopup.util.Utils;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RegistrationActivity extends AppCompatActivity implements View.OnClickListener {
    private static final int PERMISSION_REQUEST_CODE = 123;
    Context ctx;
    GetDataService service;
    SharedPref sharedPref;
    EditText number, Otp;
    Button btn_register, btn_submit;
    TextView apptitle,tv_version;
    LinearLayout ll_number,ll_otp;
    public static void startActivity(Context ctx) {
        Intent intent = new Intent(ctx, RegistrationActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);
        ctx = this;
        sharedPref = new SharedPref(ctx);
        service = RetrofitClientInstance.getRetrofitInstance().create(GetDataService.class);
        // btn_otp = findViewById(R.id.btn_otp);
        btn_register = findViewById(R.id.btn_register);
        btn_submit = findViewById(R.id.btn_submit);
        ll_otp = findViewById(R.id.ll_otp);
        ll_number = findViewById(R.id.ll_number);
        number = findViewById(R.id.et_cnumber);
        Otp = findViewById(R.id.et_otp);
        apptitle = findViewById(R.id.tv_apptitle);
        // tv_version = findViewById(R.id.tv_version);
        // tv_version.setText("Version : " + currentVersionCode());
        String html = "<font color=#272526>VEHICLE </font><font color=#065a38> REGISTRATION </font>";
        apptitle.setText(Html.fromHtml(html));
        btn_register.setOnClickListener(this);
        requestPermissions();
       /* if(SharedPref.getRegister())
            AttendanceActivity.startActivity(ctx);*/


        // Set click listener for btn_submit
        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateOtpAndNavigate();
            }
        });

    }

    private void validateOtpAndNavigate() {
        String enteredOtp = Otp.getText().toString().trim();
        String savedOtp = SharedPref.getOtp_Service();

        if (enteredOtp.isEmpty()) {
            showDialog("Please enter the OTP.");
            return;
        }

        if (enteredOtp.equals(savedOtp)) {
            // Navigate to AttendanceActivity
            Toast.makeText(ctx, "OTP verified successfully!", Toast.LENGTH_SHORT).show();
            AttendanceActivity.startActivity(ctx);
            finish();
        } else {
            // Show error if OTP doesn't match
            showDialog("Invalid OTP. Please try again.");
        }
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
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

    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_register:
                validateFormnsendOtp();
                //registerVehicle();
                break;
        }
    }






    private void validateFormnsendOtp() {
        String cug_number = number.getText().toString().trim();
        if (Utils.CheckString(cug_number)) {
            showDialog("Please Enter Valid CUG Number");
            return;
        }
        if (!Utils.hasConnection(ctx)) {
            showDialog("Please Check Internet Connection");
            return;
        }
        registerVehicle();


    }







    private void registerVehicle(){

        String cug_number = number.getText().toString();//"9154918125";
        Call<RegisterResponse> call = service.RegisterVehicle(cug_number);
        Utils.show_progressBar(ctx,"Registering is in Progress...");
        call.enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                Utils.hide_progress_bar();
                final RegisterResponse body = response.body();
                if (body != null) {
                    handle_register_response(body);
                } else {
                    showDialog("Something went wrong. Please try after sometime.");
                }
            }


            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                Utils.hide_progress_bar();
                showDialog("The request was aborted due to a poor internet connection. Please try again.");

            }
        });


    }

    private void handle_register_response(final RegisterResponse body) {
        if (body.getSuccess().equals("true")) {
            // Check version status before proceeding
            if ("0".equals(body.getData().getVersion_status())) {
                showUpdateDialog();
                return; // Stop further execution
            }


            // Save required data to Shared Preferences
            SharedPref.setOtp_Service(body.getData().getOtp());
            SharedPref.setRegister(true);
            SharedPref.setVehicle_number(body.getData().getVehicle_number());
            SharedPref.setState_account_id(body.getData().getState_account_id());
            SharedPref.setVersion(body.getData().getVersion());
            SharedPref.setOtpSent(true);

            // Log the state account ID for verification
            Log.e("StateAccountID", SharedPref.getState_account_id());

            if (body.getData().getOtp_enabled() != null && body.getData().getOtp_enabled().trim().equalsIgnoreCase("No")) {
                checkOtpandRegisterVehicle(body);
            } else {
                btn_register.setVisibility(View.GONE);
                ll_number.setVisibility(View.GONE);
                btn_submit.setVisibility(View.VISIBLE);
                ll_otp.setVisibility(View.VISIBLE);
            }
        } else {
            // Show error message in case of failure
            Toast.makeText(RegistrationActivity.this, body.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private void showUpdateDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(ctx);
        builder.setTitle("Update Required");
        builder.setMessage("Please update the app. Contact IT administrator.");
        builder.setCancelable(false); // Prevent closing the dialog

        builder.setPositiveButton("Update", (dialog, which) -> {
            // Redirect user to Play Store
            final String appPackageName = ctx.getPackageName(); // Get the app package name
            try {
                ctx.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
            } catch (android.content.ActivityNotFoundException e) {
                ctx.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
            }
        });

        android.app.AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void checkOtpandRegisterVehicle(RegisterResponse body) {
        Log.e("OTP Check", "Inside checkOtpandRegisterVehicle()");

        final Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                String savedOtp = SharedPref.getOtp_Service();
                String receivedOtp = SharedPref.getOtp_SMS();

                Log.e("OTP Check", "Saved OTP: " + savedOtp);
                Log.e("OTP Check", "Received OTP: " + receivedOtp);

                if (!Utils.CheckString(savedOtp) && savedOtp.equals(receivedOtp)) {
                    Log.e("OTP Check", "OTP Matched, Navigating to AttendanceActivity");
                    startActivity(new Intent(RegistrationActivity.this, AttendanceActivity.class));
                    finish();
                } else {
                    Log.e("OTP Check", "OTP Mismatch or Not Received, Retrying...");
                    handler.postDelayed(this, 2000); // Retry after 2 seconds
                }
            }
        }, 5000);  // Initial delay increased to 5 seconds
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
    public void DisplayAlert(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(RegistrationActivity.this);
        builder.setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        startActivity(RegistrationActivity.this);
                    }
                });
        AlertDialog alert = builder.create();
        alert.show();
    }



    private void showDialog(String message) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(ctx);
        builder.setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
                });
        android.app.AlertDialog alert = builder.create();
        alert.show();
    }

}
