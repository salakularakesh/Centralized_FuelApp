package com.ghs.fueltopup.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.media.ExifInterface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.ghs.fueltopup.R;
import com.ghs.fueltopup.adapters.PendingTransactionAdapter;
import com.ghs.fueltopup.model.Backup;
import com.ghs.fueltopup.model.PendingTransaction;
import com.ghs.fueltopup.model.Transaction;
import com.ghs.fueltopup.response.MasterCardswipedResponse;
import com.ghs.fueltopup.response.MasterTankStatusResponse;
import com.ghs.fueltopup.response.PendingTransactionResponse;
import com.ghs.fueltopup.response.PushResponse;
import com.ghs.fueltopup.response.RequestResponse;
import com.ghs.fueltopup.response.TransactionResponse;
import com.ghs.fueltopup.retrofit_interface.GetDataService;
import com.ghs.fueltopup.retrofit_interface.RetrofitClientInstance;
import com.ghs.fueltopup.util.GPSTracker;
import com.ghs.fueltopup.util.SharedPref;
import com.ghs.fueltopup.util.Utils;
import com.google.gson.Gson;
//import com.google.firebase.FirebaseApp;
//import com.google.firebase.crashlytics.FirebaseCrashlytics;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;


public class TransactionActivity extends AppCompatActivity implements View.OnClickListener {

    EditText et_iftid, et_specialid,et_codo;
    TextView tv_rtime, tv_lgtime, elg_amount, tv_dtkms,network,tv_podo,tv_earlyreqstatus,
            tv_lastdate, tv_vno1, tv_vno2, tv_ltid, tv_aswiped, tv_swiped,tv_s1,tv_s2,
            tv_kmpl, tv_efc, tv_elamount, tv_efl, tv_ctid, fuelValue, tv_version,tv_qty,
            tv_apramount,tv_rv, tv_bv,tv_eimage,tv_felamount,tv_pushamount;
    private static final String TAG = "TransactionActivity";


    Button refreshButton, fueltopupButton, btn_earlyreqsubmit, btn_vfueltopup;
    SharedPref sharedPref;
    AlertDialog.Builder alertDialog;
    LinearLayout ll_reason,ll_earlyfuelstatus, ll_vno1, ll_vno2, ll_chk_gps, ll_chk_ift, ll_chk_special,
            ll_efl, ll_arf, ll_cardswiped,ll_earlyfuel;
    ListView lv_plist;
    List<PendingTransaction> ptl;
    List<PendingTransactionResponse> pts;
    PendingTransactionAdapter pa;
    Context ctx;
    GetDataService service,imageservice;
    private ImageView img_menu,remove_image;
    private String backupVehicle,vehNumber,accountID;
    private CheckBox chkGps, chkIft, chkSpecial;
    private boolean isClustermeterCaptured = false;
    private static final int REQUEST_CAMERA_PERMISSION = 100;
    private View lastClickedView;
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private static final int REQUEST_IMAGE_CAPTURE = 102;
    private static final int PERMISSION_REQUEST_CODE = 123;
    private ImageView picture1;
    private Bitmap bp1;
    private boolean isCapturingImage = false;
    private boolean isRefreshing = false;
    private Uri imageUri;
    private String currentPhotoPath;
    private File imageFile;
    private static final int CAMERA_REQUEST_CODE = 100;






    public static void startActivity(Context ctx) {
        Intent intent = new Intent(ctx, TransactionActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction);

        service = RetrofitClientInstance.getRetrofitInstance().create(GetDataService.class);
        imageservice = RetrofitClientInstance.getRetrofitInstanceimage().create(GetDataService.class);
        // Create service instance
        Retrofit retrofit = RetrofitClientInstance.getRetrofitInstance();
        GetDataService service = retrofit.create(GetDataService.class);

        sharedPref = new SharedPref(getApplicationContext());
        ctx = this;
        sharedPref = new SharedPref(ctx);
        // tv_no_record = findViewById(R.id.tv_no_record);
        tv_vno1 = findViewById(R.id.tv_vno1);
        tv_podo = findViewById(R.id.tv_podo);
        tv_rv = findViewById(R.id.tv_rv);
        tv_bv = findViewById(R.id.tv_bv);
       // ll_reason = findViewById(R.id.ll_reason);
        refreshButton = findViewById(R.id.btn_refresh);
        fueltopupButton = findViewById(R.id.btn_fueltopup);
        btn_vfueltopup = findViewById(R.id.btn_vfueltopup);
        tv_lastdate = findViewById(R.id.tv_ttime);
        ll_vno1 = findViewById(R.id.ll_vno1);
        tv_kmpl = findViewById(R.id.tv_kmpl);
        refreshButton.setOnClickListener(this);
        tv_version = findViewById(R.id.tv_version);
        String appVersion = sharedPref.getVersion(); // Retrieve version from Shared Preferences
        if (appVersion != null && !appVersion.isEmpty()) {
            tv_version.setText("Version : " + appVersion);
        } else {
            tv_version.setText("Version : N/A"); // Fallback if version is not available
        }

        // tv_version.setText("Version : " + currentVersionCode());
        //  lv_plist = (ListView) findViewById(R.id.lv_plist);
        img_menu = findViewById(R.id.img_menu);
        ptl = new ArrayList<>();
        fueltopupButton.setOnClickListener(this);
        tv_rtime = findViewById(R.id.tv_lrtime);
        tv_efc = findViewById(R.id.tv_efc);
        elg_amount = findViewById(R.id.tv_eamount);
        tv_ltid = findViewById(R.id.tv_ltid);
        tv_aswiped = findViewById(R.id.tv_aswiped);
        tv_efl = findViewById(R.id.tv_efl);
        tv_elamount = findViewById(R.id.tv_elamount);
        tv_swiped = findViewById(R.id.tv_swiped);
        tv_qty = findViewById(R.id.tv_qty);
        tv_lgtime = findViewById(R.id.tv_lgtime);
        tv_dtkms = findViewById(R.id.tv_dtkms);
        //  tv_vno1 = findViewById(R.id.tv_vno1);
        ll_efl = findViewById(R.id.ll_efl);
        chkGps = findViewById(R.id.chk_gps);
        chkIft = findViewById(R.id.chk_ift);
        chkSpecial = findViewById(R.id.chk_special);
        ll_chk_gps = findViewById(R.id.ll_chk_gps);
        ll_chk_ift = findViewById(R.id.ll_chk_ift);
        ll_chk_special = findViewById(R.id.ll_chk_special);
        btn_earlyreqsubmit = findViewById(R.id.btn_earlyreqsubmit);
        et_iftid = findViewById(R.id.et_iftid);
        et_specialid = findViewById(R.id.et_specialid);
        picture1 = findViewById(R.id.img_clustermeter);
        tv_ctid = findViewById(R.id.tv_ctid);
        ll_arf = findViewById(R.id.ll_arf);
        ll_earlyfuel = findViewById(R.id.ll_earlyfuel);
        ll_earlyfuelstatus = findViewById(R.id.ll_earlyfuelstatus);
        tv_earlyreqstatus = findViewById(R.id.tv_earlyreqstatus);
        tv_eimage = findViewById(R.id.tv_eimage);
        remove_image = findViewById(R.id.remove_image);
        //ll_rf = findViewById(R.id.ll_rf);
        fuelValue = findViewById(R.id.fuelValue);
        tv_apramount = findViewById(R.id.tv_apramount);
        tv_felamount = findViewById(R.id.tv_felamount);
        tv_pushamount = findViewById(R.id.tv_pushamount);
        ll_cardswiped = findViewById(R.id.ll_cardswiped);
        tv_s1 = findViewById(R.id.tv_s1);
        btn_earlyreqsubmit.setOnClickListener(this);
        et_codo = findViewById(R.id.et_codo);
        network = findViewById(R.id.network);
        // img_clustermeter.setOnClickListener(this);
        chkGps.setButtonTintList(ColorStateList.valueOf(getResources().getColor(R.color.black_color)));
        chkIft.setButtonTintList(ColorStateList.valueOf(getResources().getColor(R.color.black_color)));
        chkSpecial.setButtonTintList(ColorStateList.valueOf(getResources().getColor(R.color.black_color)));
        TextView textView = findViewById(R.id.textView);
        String text = "Request for early Fuelling:";
        SpannableString content = new SpannableString(text);
        content.setSpan(new UnderlineSpan(), 0, text.length(), 0);
        content.setSpan(new ForegroundColorSpan(Color.BLACK), 0, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        textView.setText(content);
        setRefreshData();
        vehNumber = SharedPref.getVehicle_number();
        accountID = SharedPref.getState_account_id();
        tv_vno1.setText(SharedPref.getVehicle_number());




        implementCheckboxFunctionality(chkGps, chkIft, chkSpecial);
        picture1.setClickable(true);
        picture1.setEnabled(true);
        picture1.setFocusable(true);
        picture1.setOnClickListener(this);
        remove_image.setOnClickListener(this);
        bp1 = null;

        // Initially hide the network error message
       // network.setVisibility(View.GONE);





        fueltopupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isInternetConnected()) {
                    showDialog("No internet connection. Please check your network and try again.");
                } else {
                    refresh_data(vehNumber, accountID);
                    fetchAndSaveTankReasons();
                    fetchAndSaveCardSwipeReasons();
                    Intent transactionActivity = new Intent(TransactionActivity.this, FueltopupActivity.class);
                    startActivity(transactionActivity);
                    //pushTransaction();
                }
            }
        });




        img_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AttendanceActivity.startActivity(TransactionActivity.this);
                onBackPressed();
            }
        });
        picture1.setOnClickListener(v -> {
            Log.e("ClickEvent", "ImageView clicked!");
            captureImage();
        });


        // Touch Listener to Debug Touch Events
        picture1.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                Log.e("TouchEvent", "ImageView touched!");
            }
            return false;
        });

        remove_image.setOnClickListener(v -> removeCapturedImage());

    }




    private void removeCapturedImage() {
        picture1.setImageResource(R.drawable.meter_read); // Reset to default image
        picture1.setClickable(true);
        picture1.setFocusable(true);
        picture1.setEnabled(true);
        picture1.bringToFront();
        remove_image.setVisibility(View.GONE);
        tv_eimage.setEnabled(true);
        bp1 = null;
        currentPhotoPath = null;
        SharedPref.setImagePath(""); // Clear saved path

        // Reassign the click listener to ensure it works
        picture1.setOnClickListener(v -> captureImage());

        // Add a small delay to reset clickability
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            picture1.setClickable(true);
            picture1.setFocusable(true);
            picture1.setEnabled(true);
        }, 300); // 300ms delay
    }










    // Implement new checkbox functionality method
    private void implementCheckboxFunctionality(CheckBox chkGps, CheckBox chkIft, CheckBox chkSpecial) {
        chkGps.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    chkIft.setChecked(false);
                    chkSpecial.setChecked(false);
                    chkIft.setEnabled(false);
                    chkSpecial.setEnabled(false);
                    ll_chk_ift.setVisibility(View.GONE);
                    ll_chk_special.setVisibility(View.GONE);
                } else {
                    chkIft.setEnabled(true);
                    chkSpecial.setEnabled(true);
                    ll_chk_ift.setVisibility(View.VISIBLE);
                    ll_chk_special.setVisibility(View.VISIBLE);
                }
            }
        });

        chkIft.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    chkGps.setChecked(false);
                    chkSpecial.setChecked(false);
                    chkGps.setEnabled(false);
                    chkSpecial.setEnabled(false);
                    ll_chk_gps.setVisibility(View.GONE);
                    ll_chk_special.setVisibility(View.GONE);
                } else {
                    chkGps.setEnabled(true);
                    chkSpecial.setEnabled(true);
                    ll_chk_gps.setVisibility(View.VISIBLE);
                    ll_chk_special.setVisibility(View.VISIBLE);

                }
            }
        });

        chkSpecial.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    chkGps.setChecked(false);
                    chkIft.setChecked(false);
                    chkGps.setEnabled(false);
                    chkIft.setEnabled(false);
                    ll_chk_ift.setVisibility(View.GONE);
                    ll_chk_gps.setVisibility(View.GONE);
                } else {
                    chkGps.setEnabled(true);
                    chkIft.setEnabled(true);
                    ll_chk_ift.setVisibility(View.VISIBLE);
                    ll_chk_gps.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private void checkAndRequestPermissions() {
        if (!SharedPref.getPermissionsGranted()) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE},
                        REQUEST_CAMERA_PERMISSION);
            } else {
                SharedPref.setPermissionsGranted(true);
            }
        }
    }


    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.btn_refresh:
                if (!isRefreshing) {
                    if (isInternetConnected()) {
                        refresh_data(vehNumber, accountID);
                        clearFormFields();
                    } else {
                        showDialog("No internet connection. Please check your network and try again.");
                    }
                }
                break;
            case R.id.btn_earlyreqsubmit:
                earlyrequest();
                break;
            default:
                break;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isCapturingImage) {

            SharedPreferences preferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("last_opened_activity", this.getClass().getName());
            editor.apply();
   
            if (isInternetConnected()) {
                refresh_data(vehNumber, accountID);

            } else {
                showDialog("No internet connection. Please check your network and try again.");
            }
        } else {
            // Reset the capturing flag after resuming the activity post image capture
            isCapturingImage = false;
        }
    }



    @Override
    protected void onPause() {
        super.onPause();
        // Reset the flag when the activity is paused
        isCapturingImage = false;
    }

    public boolean isInternetConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }



    public void refresh_data(String actualVehicle, String actualAccountId) {
        Utils.show_progressBar(ctx, "Refreshing data....");
        isRefreshing = true;

        Call<TransactionResponse> refresh_data = service.fetchdata(actualVehicle, actualAccountId);

        refresh_data.enqueue(new Callback<TransactionResponse>() {
            @Override
            public void onResponse(Call<TransactionResponse> call, Response<TransactionResponse> response) {
                isRefreshing = false; // Reset refreshing status
                Utils.hide_progress_bar(); // Hide progress bar

                if (response.isSuccessful() && response.body() != null) {
                    Transaction transaction = response.body().getData();
                    //String apiVersion = response.body().getData().getVersion();// Assuming API returns version
                   // String localVersion = currentVersionCode(); // Get local app version

                   /* if (!apiVersion.equals(localVersion)) {
                        showUpdateAppMessage(); // Show update message if versions don't match
                        return;
                    }*/
                    if (transaction != null) {
                        handle_transaction_data(response.body()); // Process valid response
                    } else {
                        showDialog("Error", "Invalid response from the server");
                        updateUIForFailure(); // Update UI for failure
                    }
                } else {
                    try {
                        Log.e("API Response", "Error Body: " + response.errorBody().string());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    showDialog("Error", "Refresh failed, please contact administrator");
                    updateUIForFailure(); // Update UI for failure
                }
            }

            @Override
            public void onFailure(Call<TransactionResponse> call, Throwable t) {
                isRefreshing = false; // Reset refreshing status
                Utils.hide_progress_bar(); // Hide progress bar
                Log.e("API Failure", t.getMessage(), t);
                showDialog("The request was aborted due to a poor internet connection. Please try again.");

            }
        });
    }

    private void updateUIForFailure() {
        ll_earlyfuel.setVisibility(View.GONE);
        fueltopupButton.setVisibility(View.GONE);
        btn_vfueltopup.setVisibility(View.VISIBLE);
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



    // Updated method to show an update app message
    private void showUpdateAppMessage() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        builder.setTitle("Update Required");
        builder.setMessage("Please update the app to the latest version.");

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                // Open the app store for updating
                openAppStoreForUpdate();
            }
        });

       /* builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                // Handle cancel button click if needed
            }
        });*/

        builder.show();
    }


    private void openAppStoreForUpdate() {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getApplicationContext().getPackageName())));
        } catch (ActivityNotFoundException e) {
            // Handle the case where the app store is not available
            e.printStackTrace();
        }
    }


    private void handle_transaction_data(TransactionResponse response) {
        if (response == null || response.getData() == null) {
            showDialog("Error: Invalid response from the server please contact adminstrator");
            return;
        }

        Transaction data = response.getData();

        // Check version_status before proceeding
        if ("0".equals(data.getVersion_status())) { // Corrected string comparison
            showUpdateDialog();
            return;
        }

        if ("true".equals(response.getSuccess())) {

            if (data != null) {
                // Update Shared Preferences with transaction data
                sharedPref.setIs_new_tnx(data.getIs_new_tnx());
                sharedPref.setCurrent_TxnID(data.getCurrentTxnID());
                sharedPref.setVehicle_no(data.getVehicle_no());
                sharedPref.setAmount_swiped(data.getAmount_swiped());
                sharedPref.setLast_Transaction_id(data.getLast_transaction_id());
                sharedPref.setLast_odoMeter(data.getLast_odoMeter());
                sharedPref.setLast_transaction_date(data.getLast_transaction_created_date());
                sharedPref.setTnx_Created_date(data.getTnx_Created_date());
                sharedPref.setEst_Gps_Kms(data.getEst_Gps_Kms());
                sharedPref.setEst_Elg_Amount(data.getEst_Elg_Amount());
                sharedPref.setEst_fuel_Consumed(data.getEst_fuel_Consumed());
                sharedPref.setLast_Tnx_Kmpl(data.getLast_Tnx_Kmpl());
                sharedPref.setLast_Fuel_Qty(data.getLast_Fuel_Qty());
                sharedPref.setEarly_fuel_req_status(data.getEarly_fuel_req_status());
                sharedPref.setEarly_fuel_status(data.getEarly_fuel_status());
                sharedPref.setEarly_fuel_appr_amount(data.getEarly_fuel_appr_amount());
                sharedPref.setEarly_fuel_odometer(data.getEarly_fuel_odometer());
                sharedPref.setGps_km_last_sync_on(data.getGps_km_last_sync_on());
                sharedPref.setEst_fuel_Level(data.getEst_fuel_Level());
                sharedPref.setAvl_fuel_Level(data.getAvl_fuel_Level());
                sharedPref.setIs_kmpl_calc(data.getIs_kmpl_calc());
                sharedPref.setVersion(data.getVersion());
                sharedPref.setAbove_limit(data.getAbove_limit());
                sharedPref.setBetween_limit(data.getBetween_limit());
                sharedPref.setLower_limit(data.getLower_limit());
                sharedPref.setState(data.getState());
                sharedPref.setCardlimit(data.getCardlimit());
                sharedPref.setIs_Ready_Nxt_Tnx(data.getIs_Ready_Nxt_Tnx());
                sharedPref.setAmount_Push_code(data.getAmount_Push_code());
                sharedPref.setFinal_Elg_Amount(data.getFinal_Elg_Amount());
                sharedPref.setPrev_Tnx_Amount(data.getPrev_Tnx_Amount());
                sharedPref.setPrev_Tnx_ID(data.get_Prev_Tnx_ID());
                sharedPref.setStatusCode(data.getStatusCode());
                sharedPref.setBreakdownId(data.getBreakdownId());
                sharedPref.setRegularVehicle(data.getRegularVehicle());
                sharedPref.setMaxODOLimit(data.getMaxODOLimit());
                // ✅ Set the updated odometer value to the TextView
                tv_podo.setText("Previous Odo meter reading: " + sharedPref.getLast_odoMeter());




                String currentDateTime = getCurrentDateTime();
                sharedPref.setRefreshtime(currentDateTime);


                String breakdownId = data.getBreakdownId();
                String vehicleNo = data.getVehicle_no();

                if (breakdownId == null || breakdownId.equals("0") || breakdownId.isEmpty()) {
                    // BreakdownId is null, 0, or empty: show Regular Vehicle
                    tv_rv.setVisibility(View.VISIBLE);
                    tv_bv.setVisibility(View.GONE);
                    tv_vno1.setText(vehicleNo);
                } else {
                    // BreakdownId has a value: show Backup Vehicle
                    tv_rv.setVisibility(View.GONE);
                    tv_bv.setVisibility(View.VISIBLE);
                    tv_vno1.setText(vehicleNo);
                }

                String earlyFuelReqStatus = data.getEarly_fuel_req_status();
                String early_fuel_appr_amount = data.getEarly_fuel_appr_amount();

                if (earlyFuelReqStatus == null)
                {
                    // showDialog(".");
                } else {
                    switch (earlyFuelReqStatus) {
                        case "0":
                            showDialog("Request for early fueling is pending, please contact fleet manager.");
                            ll_earlyfuel.setVisibility(View.GONE);
                            // fueltopupButton.setClickable(false);
                            // fueltopupButton.setBackgroundResource(android.R.color.darker_gray);
                            break;
                        case "1":
                            showDialog("Request for early fueling is Approved,please proceed for fuelling..");
                            ll_earlyfuel.setVisibility(View.GONE);
                            tv_elamount.setText(early_fuel_appr_amount);
                            break;
                        case "2":
                            showDialog("Request for early fueling is Rejected.");
                            ll_earlyfuel.setVisibility(View.VISIBLE);
                            break;
                        default:
                            break;
                    }
                }



                String statusCode = data.getStatusCode();
                switch (statusCode) {
                    case "201":
                    case "202":
                        tv_pushamount.setText("Previous Transaction Payment is Pending, Please Do the Payment!");
                        startBlinkingAnimation(tv_pushamount);
                        ll_earlyfuel.setVisibility(View.GONE);
                        fueltopupButton.setVisibility(View.GONE);
                        btn_vfueltopup.setVisibility(View.VISIBLE);
                        break;

                    case "203":
                        tv_pushamount.setText("Proceed For Next Transaction");
                        startBlinkingAnimation(tv_pushamount);
                        if ("0".equals(earlyFuelReqStatus) || "1".equals(earlyFuelReqStatus)) {
                            ll_earlyfuel.setVisibility(View.GONE);
                            ll_earlyfuelstatus.setVisibility(View.VISIBLE);

                            if ("0".equals(earlyFuelReqStatus)) {
                                tv_earlyreqstatus.setText("Early Fuel Request Pending");
                                tv_earlyreqstatus.setTextColor(Color.RED);
                                tv_earlyreqstatus.setTypeface(null, Typeface.BOLD); // Bold
                            } else if ("1".equals(earlyFuelReqStatus)) {
                                tv_earlyreqstatus.setText("Early Fuel Request Approved");
                                tv_earlyreqstatus.setTextColor(Color.parseColor("#008000"));
                                tv_earlyreqstatus.setTypeface(null, Typeface.BOLD); // Bold
                            }
                        } else {
                            ll_earlyfuel.setVisibility(View.VISIBLE);
                            ll_earlyfuelstatus.setVisibility(View.GONE);
                        }
                        break;

                    case "205":
                        tv_pushamount.setText("Ready for next transaction");
                        startBlinkingAnimation(tv_pushamount);
                        if ("0".equals(earlyFuelReqStatus) || "1".equals(earlyFuelReqStatus)) {
                            ll_earlyfuel.setVisibility(View.GONE);
                            ll_earlyfuelstatus.setVisibility(View.VISIBLE);

                            if ("0".equals(earlyFuelReqStatus)) {
                                tv_earlyreqstatus.setText("Early Fuel Request Pending");
                                tv_earlyreqstatus.setTextColor(Color.RED);
                                tv_earlyreqstatus.setTypeface(null, Typeface.BOLD); // Bold
                            } else if ("1".equals(earlyFuelReqStatus)) {
                                tv_earlyreqstatus.setText("Early Fuel Request Approved");
                                tv_earlyreqstatus.setTextColor(Color.parseColor("#008000"));
                                tv_earlyreqstatus.setTypeface(null, Typeface.BOLD); // Bold
                            }
                        } else {
                            ll_earlyfuel.setVisibility(View.VISIBLE);
                            ll_earlyfuelstatus.setVisibility(View.GONE);
                        }
                        break;

                    case "206":
                        tv_pushamount.setText("Ready for next transaction");
                        startBlinkingAnimation(tv_pushamount);
                        if ("0".equals(earlyFuelReqStatus) || "1".equals(earlyFuelReqStatus)) {
                            ll_earlyfuel.setVisibility(View.GONE);
                            ll_earlyfuelstatus.setVisibility(View.VISIBLE);

                            if ("0".equals(earlyFuelReqStatus)) {
                                tv_earlyreqstatus.setText("Early Fuel Request Pending");
                                tv_earlyreqstatus.setTextColor(Color.RED);
                                tv_earlyreqstatus.setTypeface(null, Typeface.BOLD); // Bold
                            } else if ("1".equals(earlyFuelReqStatus)) {
                                tv_earlyreqstatus.setText("Early Fuel Request Approved");
                                tv_earlyreqstatus.setTextColor(Color.parseColor("#008000"));
                                tv_earlyreqstatus.setTypeface(null, Typeface.BOLD); // Bold
                            }
                        } else {
                            ll_earlyfuel.setVisibility(View.VISIBLE);
                            ll_earlyfuelstatus.setVisibility(View.GONE);
                        }
                        break;

                    case "207":
                        tv_pushamount.setText("Previous Transaction Closure is Pending, Please Close it");
                        startBlinkingAnimation(tv_pushamount);
                        ll_earlyfuel.setVisibility(View.GONE);
                        fueltopupButton.setVisibility(View.GONE);
                        btn_vfueltopup.setVisibility(View.VISIBLE);
                        break;

                    case "208":
                        tv_pushamount.setText("Waiting for fuel MERIT approval");
                        startBlinkingAnimation(tv_pushamount);
                        ll_earlyfuel.setVisibility(View.GONE);
                        fueltopupButton.setVisibility(View.GONE);
                        btn_vfueltopup.setVisibility(View.VISIBLE);
                        break;

                    case "209":
                        tv_pushamount.setText("Your Previous Payment is Under Processing!");
                        startBlinkingAnimation(tv_pushamount);
                        ll_earlyfuel.setVisibility(View.GONE);
                        fueltopupButton.setVisibility(View.GONE);
                        btn_vfueltopup.setVisibility(View.VISIBLE);
                        break;

                    default:
                        break;
                }
            }
        }
        tv_elamount.setText("0.00");
        fueltopupButton.setClickable(false);
        fueltopupButton.setVisibility(View.GONE);
        btn_vfueltopup.setVisibility(View.VISIBLE);
        tv_apramount.setVisibility(View.GONE);
        fuelValue.setText("0.00");
        setRefreshData();
    }


    private void showUpdateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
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

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }




    private void setRefreshData() {
        try {
            // Retrieve and set refresh-related data
            String refreshTime = sharedPref.getRefreshtime();
            tv_rtime.setText(refreshTime);
            tv_ltid.setText(sharedPref.getLast_Transaction_id());
            tv_aswiped.setText(sharedPref.getAmount_swiped());
            tv_swiped.setText(sharedPref.getLast_transaction_date());
            tv_ctid.setText(sharedPref.getCurrent_TxnID());
            tv_dtkms.setText(sharedPref.getEst_Gps_Kms());

            String fuelConsumed = sharedPref.getEst_fuel_Consumed() + " lts";
            tv_efc.setText(fuelConsumed);
            tv_kmpl.setText(sharedPref.getLast_Tnx_Kmpl());
            tv_qty.setText(sharedPref.getLast_Fuel_Qty());

            // Handle estimated fuel level
            String estimatedFuelLevel = sharedPref.getEst_fuel_Level() + "%";
            if (estimatedFuelLevel == null || estimatedFuelLevel.isEmpty()) {
                estimatedFuelLevel = "0.00%";
            } else {
                String numericFuelLevel = estimatedFuelLevel.replaceAll("[^\\d.\\-]", "");
                try {
                    double fuelLevelValue = Double.parseDouble(numericFuelLevel);
                    if (fuelLevelValue < 0) {
                        estimatedFuelLevel = "0.00%";
                    }
                } catch (NumberFormatException e) {
                    Log.e("TransactionActivity", "Invalid estimated fuel level format", e);
                    estimatedFuelLevel = "0.00%";
                }
            }
            tv_efl.setText(estimatedFuelLevel);

            String avlFuelLevel = sharedPref.getAvl_fuel_Level();
            String formattedFuelLevel = formatToTwoDecimalPlacesWithParens(avlFuelLevel) + " lts)";
            fuelValue.setText(formattedFuelLevel);

            String early_fuel_req_status = sharedPref.getEarly_fuel_req_status();
            String early_fuel_appd_amount = sharedPref.getEarly_fuel_appr_amount();
            tv_lgtime.setText(sharedPref.getGps_km_last_sync_on());
            String statusCode = sharedPref.getStatusCode();
            tv_s1.setText("StatusCode :" + statusCode);

            Log.d("TransactionActivity", "Estimated Fuel Level: " + estimatedFuelLevel);

            double aboveLimit = Double.parseDouble(sharedPref.getAbove_limit());
            double betweenLimit = Double.parseDouble(sharedPref.getBetween_limit());
            double lowerLimit = Double.parseDouble(sharedPref.getLower_limit());

            String creditLimit = sharedPref.getCardlimit();
            String tempElgAmount = sharedPref.getEst_Elg_Amount().replace(",", "");
            double estElgAmountValue = Double.parseDouble(tempElgAmount);
            double creditValue = Double.parseDouble(creditLimit);

            String finalPushAmount = estElgAmountValue >= creditValue ? creditLimit : tempElgAmount;

            try {
                double fuelLevel = Double.parseDouble(estimatedFuelLevel.replaceAll("[^\\d.]", ""));
                int textColorResId = R.color.black_color;

                if ("1".equals(early_fuel_req_status)) {
                    tv_elamount.setText(early_fuel_appd_amount);
                    tv_apramount.setVisibility(View.VISIBLE);
                    fueltopupButton.setClickable(true);
                    fueltopupButton.setVisibility(View.VISIBLE);
                    btn_vfueltopup.setVisibility(View.GONE);
                    textColorResId = R.color.grren;
                } else {
                    if (fuelLevel > aboveLimit) {
                        textColorResId = R.color.grren;
                        tv_elamount.setText("0.00");
                        btn_vfueltopup.setVisibility(View.VISIBLE);
                        fueltopupButton.setVisibility(View.GONE);
                        tv_apramount.setVisibility(View.GONE);
                        btn_vfueltopup.setClickable(false);
                    } else if (fuelLevel <= aboveLimit && fuelLevel >= betweenLimit) {
                        textColorResId = R.color.orange;
                        tv_elamount.setText(finalPushAmount);
                        fueltopupButton.setClickable(true);
                        fueltopupButton.setVisibility(View.VISIBLE);
                        tv_apramount.setVisibility(View.GONE);
                        btn_vfueltopup.setVisibility(View.GONE);
                    } else if (fuelLevel < betweenLimit && fuelLevel >= lowerLimit) {
                        textColorResId = R.color.orange;
                        tv_elamount.setText(finalPushAmount);
                        fueltopupButton.setClickable(true);
                        fueltopupButton.setVisibility(View.VISIBLE);
                        tv_apramount.setVisibility(View.GONE);
                        btn_vfueltopup.setVisibility(View.GONE);
                    } else if (fuelLevel <= lowerLimit && fuelLevel >= 1) {
                        textColorResId = R.color.red;
                        tv_elamount.setText(finalPushAmount);
                        fueltopupButton.setClickable(true);
                        fueltopupButton.setVisibility(View.VISIBLE);
                        tv_apramount.setVisibility(View.GONE);
                        btn_vfueltopup.setVisibility(View.GONE);
                    } else if (fuelLevel < 1) {
                        textColorResId = R.color.red;
                        btn_vfueltopup.setVisibility(View.VISIBLE);
                        fueltopupButton.setVisibility(View.GONE);
                        tv_apramount.setVisibility(View.GONE);
                        btn_vfueltopup.setClickable(false);
                    }
                }

                tv_efl.setTextColor(ContextCompat.getColor(this, textColorResId));
            } catch (NumberFormatException e) {
                Log.e("TransactionActivity", "Error parsing fuel level", e);
            }

            Log.d("TransactionActivity", "Last GPS Sync Time: " + sharedPref.getLast_gps_sync_time());
            Log.d("TransactionActivity", "Refresh Time: " + refreshTime);
        } catch (Exception e) {
            Log.e("TransactionActivity", "Exception in setRefreshData: " + e.getMessage(), e);
        }
    }



    private void startBlinkingAnimation(TextView textView) {
        AlphaAnimation blinkAnimation = new AlphaAnimation(0.0f, 1.0f);
        blinkAnimation.setDuration(500);
        blinkAnimation.setStartOffset(20);
        blinkAnimation.setRepeatMode(Animation.REVERSE);
        blinkAnimation.setRepeatCount(Animation.INFINITE);

        // Start the animation
        textView.startAnimation(blinkAnimation);
    }

    private void showDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        builder.setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
                });
        AlertDialog alert = builder.create();
        alert.show();
    }


    private String formatToTwoDecimalPlacesWithParens(String value) {

        String numericPart = value.replace("lts", "").trim();

        double valueDouble = Double.parseDouble(numericPart);

        DecimalFormat decimalFormat = new DecimalFormat("0.00");
        return "(" + decimalFormat.format(valueDouble);
    }



    private void showConfirmationDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(TransactionActivity.this);
        builder.setTitle("Confirmation");
        builder.setMessage(message);
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {

            }
        });
        builder.show();
    }

    private void earlyrequest() {

        String accountid = SharedPref.getState_account_id();
        String transactionId = SharedPref.getCurrent_TxnID();
        String vehicleNumber = SharedPref.getVehicle_no();
        String createdBy = SharedPref.getPLoginName();
        String pilotId = SharedPref.getPLoginId();
        String pilotName = SharedPref.getPLoginName();
        String captureTime = getCurrentDateTime();
        String location = getLatitudeLongitude();
        String codo = et_codo.getText().toString().trim();








        String[] parts = location.split(", ");
        double latitude = Double.parseDouble(parts[0].split(": ")[1].trim());
        double longitude = Double.parseDouble(parts[1].split(": ")[1].trim());

        String fuelReqDesc = "";
        String fuelReqId = getFuelReqIdBasedOnCheckBoxes();
        MultipartBody.Part fuelReqImage = null;

        // Validate odometer reading before proceeding
        if (!validateOdometer()) {
            return; // Stop further execution if validation fails
        }

        // Validation for mandatory fields
        if (chkIft.isChecked() && et_iftid.getText().toString().isEmpty()) {
            showDialog("Validation Error", "Please provide IFT case ID.");
            return;
        } else if (chkSpecial.isChecked() && et_specialid.getText().toString().isEmpty()) {
            showDialog("Validation Error", "Please provide Special operations case ID.");
            return;
        }

        //MultipartBody.Part imagePart = null;
      /*  if (chkGps.isChecked()) {
            if (bp1 != null) {
                fuelReqDesc = "Image uploaded";
            }*/


        if (chkGps.isChecked()) {
            Log.e("ImageCheck", "bp1 value: " + bp1);
            if (bp1 != null) {
                fuelReqDesc = "Image uploaded";
            } else {
                showDialog("Validation Error", "Please capture cluster meter.");
                return;
            }


    } else {
            if (chkIft.isChecked()) {
                fuelReqDesc = et_iftid.getText().toString();
            } else if (chkSpecial.isChecked()) {
                fuelReqDesc = et_specialid.getText().toString();
            }
        }

        // RequestBody fuelReqDescBody = RequestBody.create(MediaType.parse("text/plain"), fuelReqDesc);
        MultipartBody.Part imagePart = null;

        if (bp1 != null) {
            Bitmap resizedBitmap = resizeBitmap(bp1, 800, 800); // Resize to max 800x800
            File file1 = Utils.bitmapToFile(bp1, "image1.jpg", ctx, captureTime, latitude, longitude,transactionId);
           // File file1 = Utils.bitmapToFile(bp1, "image1.jpg", ctx);
            Log.e("API Request", "Transaction ID: " + file1);
            //imagePart = prepareImagePart("fuel_req_image", file1);
            // MultipartBody.Part imagePart = prepareImagePart("fuel_req_image", file1);

            RequestBody reqFile = RequestBody.create(file1, okhttp3.MediaType.parse("image/*"));
            imagePart = MultipartBody.Part.createFormData("fuel_req_image", "image" + ".jpeg", reqFile);
       }


        Log.d("Debug", "fuelReqImage is null: " + (fuelReqImage == null));


        if (fuelReqId.isEmpty()) {
            showDialog("Please select a valid Fuel Request option.");
            return;
        }

        Utils.show_progressBar(ctx, "Reqest submitting...");

        // Convert parameters to RequestBody
        RequestBody transactionIdBody = RequestBody.create(MediaType.parse("text/plain"), transactionId);
        RequestBody fuelReqIdBody = RequestBody.create(MediaType.parse("text/plain"), fuelReqId);
        RequestBody createdByBody = RequestBody.create(MediaType.parse("text/plain"), createdBy);
        RequestBody vehicleNumberIdBody = RequestBody.create(MediaType.parse("text/plain"), vehicleNumber);
        RequestBody fuelReqDescBody = RequestBody.create(MediaType.parse("text/plain"), fuelReqDesc);
        RequestBody pilotNameBody = RequestBody.create(MediaType.parse("text/plain"), pilotName);
        RequestBody pilotIdBody = RequestBody.create(MediaType.parse("text/plain"), pilotId);
        RequestBody codoBody = RequestBody.create(MediaType.parse("text/plain"), codo);
        RequestBody accountiIDBody = RequestBody.create(MediaType.parse("text/plain"), accountid);

        // Logging the request parameters
        Log.e("API Request", "Transaction ID: " + transactionId);
        Log.e("API Request", "Fuel Req ID: " + fuelReqId);
        Log.e("API Request", "Created By: " + createdBy);
        Log.e("API Request", "Transaction ID: " + vehicleNumber);
        Log.e("API Request", "Fuel Req Desc: " + fuelReqDesc);
        Log.e("API Request", "Pilot Name: " + pilotName);
        Log.e("API Request", "Pilot ID: " + pilotId);
        Log.e("API Request", "Current Odo: " + codo);
        Log.e("API Request", "Account ID: " + accountid);
        Call<RequestResponse> call = imageservice.requestEarlyFuel1(MultipartBody.Part.createFormData("transaction_id", transactionId),
                MultipartBody.Part.createFormData("fuel_req_id", fuelReqId), imagePart,
                MultipartBody.Part.createFormData("created_by", createdBy),
                MultipartBody.Part.createFormData("vehicle_no", vehicleNumber),
                MultipartBody.Part.createFormData("fuel_req_desc", fuelReqDesc),
                MultipartBody.Part.createFormData("pilot_name", pilotName),
                MultipartBody.Part.createFormData("pilot_id", pilotId),
                MultipartBody.Part.createFormData("current_odo", codo),
                MultipartBody.Part.createFormData("account_id", accountid));
//        Call<RequestResponse> call = service.requestEarlyFuel(transactionIdBody,fuelReqIdBody,
//                null,
//                createdByBody,
//                fuelReqDescBody,
//                pilotNameBody,
//                pilotIdBody);
        call.enqueue(new Callback<RequestResponse>() {
            @Override
            public void onResponse(Call<RequestResponse> call, Response<RequestResponse> response) {
                Utils.hide_progress_bar();
                Log.d("API Request", "Transaction ID: " + response.body());
                if (response.isSuccessful() && response.body() != null) {
                    RequestResponse saveResponse = response.body();
                    if ("success".equals(saveResponse.getStatus())) {
                        showDialog("Early Fuel request submitted successfully..");
                        clearFormFields();
                        goToAttendanceActivity();

                    }
                    if ("1000".equals(saveResponse.getStatus())) {
                        showDialog(saveResponse.getMessage());
                        clearFormFields();
                    }


                }

                else {

                    try {
                        Log.e("API Response", "Error Body: " + response.errorBody().string());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    showDialog("Failed to submit Early Fuel request, please try again ");
                    clearFormFields();
                }
            }

            @Override
            public void onFailure(Call<RequestResponse> call, Throwable t) {
                Utils.hide_progress_bar();
                Log.e("API Failure", t.getMessage(), t);
                showDialog("The request was aborted due to a poor internet connection. Please try again.");
                clearFormFields();
            }
        });
    }

    private Bitmap resizeBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float scaleWidth = ((float) maxWidth) / width;
        float scaleHeight = ((float) maxHeight) / height;
        float scale = Math.min(scaleWidth, scaleHeight);

        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, false);
    }



    private void clearFormFields() {
        et_iftid.setText("");
        et_specialid.setText("");
        et_codo.setText("");
        chkGps.setChecked(false);
        chkIft.setChecked(false);
        chkSpecial.setChecked(false);
        SharedPref.setImagePath("");
        bp1 = null;
        currentPhotoPath = null;
        remove_image.setVisibility(View.GONE);
        picture1.setImageResource(R.drawable.meter_read);
        picture1.setClickable(true);
        tv_eimage.setEnabled(true);
    }



    private String getFuelReqIdBasedOnCheckBoxes() {
        if (chkGps.isChecked()) {
            return "1";
        } else if (chkIft.isChecked()) {
            return "2";
        } else if (chkSpecial.isChecked()) {
            return "3";
        }
        return "";
    }




    private void goToAttendanceActivity() {
        // Start the attendance activity here
        Intent intent = new Intent(ctx, TransactionActivity.class);
        ctx.startActivity(intent);
    }

    private void captureImage() {
        if (checkPermissions()) {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                File imageFile = createImageFile();
                if (imageFile != null) {
                    imageUri = FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".provider", imageFile);
                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
                }
            }
        } else {
            requestPermissions();
        }
    }

    private File createImageFile() {
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        try {
            File image = File.createTempFile("captured_", ".jpg", storageDir);
            currentPhotoPath = image.getAbsolutePath();
            return image;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            new Thread(() -> {
                File imgFile = new File(currentPhotoPath);
                if (imgFile.exists()) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = 2; // Downsample for faster loading
                    Bitmap tempBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath(), options);

                    if (tempBitmap != null) {
                        Bitmap rotatedBitmap = fixImageRotation(tempBitmap, currentPhotoPath); // Fix rotation
                        Bitmap finalBitmap = imgFile.length() > 2 * 1024 * 1024 ? compressImage(rotatedBitmap) : rotatedBitmap;

                        runOnUiThread(() -> {
                            picture1.setImageBitmap(finalBitmap);
                            picture1.setClickable(false);
                            remove_image.setVisibility(View.VISIBLE);
                            // Save the bitmap to bp1
                            bp1 = finalBitmap;  // ✅ Ensure bp1 is updated

                            // Save image path in Shared Preferences
                            SharedPref.setImagePath(currentPhotoPath);
                        });
                    }
                }
            }).start();
        } else {
            Log.e("onActivityResult", "Image capture failed or canceled");
        }
    }

    /**
     * Fix image rotation based on EXIF metadata.
     */
    private Bitmap fixImageRotation(Bitmap bitmap, String photoPath) {
        try {
            ExifInterface exif = new ExifInterface(photoPath);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED);
            Matrix matrix = new Matrix();

            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matrix.postRotate(90);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matrix.postRotate(180);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matrix.postRotate(270);
                    break;
                default:
                    return bitmap;
            }
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    /**
     * Compress image to ensure size is within 2MB limit.
     */
    private Bitmap compressImage(Bitmap original) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int quality = 90;
        original.compress(Bitmap.CompressFormat.JPEG, quality, baos);

        while (baos.toByteArray().length > 2 * 1024 * 1024 && quality > 10) {
            baos.reset();
            quality -= 10;
            original.compress(Bitmap.CompressFormat.JPEG, quality, baos);
        }

        byte[] compressedData = baos.toByteArray();
        return BitmapFactory.decodeByteArray(compressedData, 0, compressedData.length);
    }




    private boolean checkPermissions() {
        boolean cameraPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
        boolean locationPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        return cameraPermission && locationPermission;
    }


    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_FINE_LOCATION
        }, CAMERA_PERMISSION_REQUEST_CODE);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.e("Permissions", "Camera permission granted, retrying captureImage()...");
                captureImage();
            } else {
                Log.e("Permissions", "Camera permission denied!");
                Toast.makeText(this, "Camera permission is required to take pictures.", Toast.LENGTH_SHORT).show();
            }
        }
    }




    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    private String getLatitudeLongitude() {
        GPSTracker gpsTracker = new GPSTracker(this);
        double latitude = gpsTracker.getLatitude();
        double longitude = gpsTracker.getLongitude();
        return "Latitude: " + latitude + ", Longitude: " + longitude;
    }


    @Override
    public void onBackPressed() {
        finishAffinity();
    }

    private void showSuccessDialog(String message) {
        new androidx.appcompat.app.AlertDialog.Builder(ctx)
                .setTitle("Success")
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
    }


    private void showDialog(String title, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ctx);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    // Method to show stable network error message
    private void showNetworkError() {
        network.setText("No internet connection");
        network.setTextColor(Color.RED);
        network.setVisibility(View.VISIBLE);
    }

    // Method to hide network error message
    private void hideNetworkError() {
        network.setVisibility(View.GONE);
    }

    // Call these methods based on the network state
    private void checkNetwork() {
        if (isInternetConnected()) {
            hideNetworkError();
        } else {
            showNetworkError();
        }
    }

    // BroadcastReceiver to listen for network changes
    private BroadcastReceiver networkReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            checkNetwork();
        }
    };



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
                    Toast.makeText(TransactionActivity.this, "Failed to fetch reasons", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MasterTankStatusResponse> call, Throwable t) {
                Toast.makeText(TransactionActivity.this, "Failed to fetch reasons: " + t.getMessage(), Toast.LENGTH_LONG).show();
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
                    Toast.makeText(TransactionActivity.this, "Failed to fetch card swipe reasons", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MasterCardswipedResponse> call, Throwable t) {
                Toast.makeText(TransactionActivity.this, "Failed to fetch card swipe reasons: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean validateOdometer() {
        String currentOdoStr = et_codo.getText().toString().trim();
        String previousOdoStr = tv_podo.getText().toString().trim();

        // Clean any non-numeric characters (except the dot)
        currentOdoStr = currentOdoStr.replaceAll("[^\\d.]", "");
        previousOdoStr = previousOdoStr.replaceAll("[^\\d.]", "");

        Log.d("OdometerValidation", "Sanitized Current Odo: [" + currentOdoStr + "], Previous Odo: [" + previousOdoStr + "]");

        if (TextUtils.isEmpty(currentOdoStr)) {
            showDialog("Please enter odometer reading.");
            return false;
        }

        if (TextUtils.isEmpty(previousOdoStr)) {
            showDialog("Previous odometer value is missing.");
            return false;
        }

        try {
            if (!isNumeric(currentOdoStr) || !isNumeric(previousOdoStr)) {
                showDialog("Please enter valid numeric values for the odometer readings.");
                return false;
            }


            double currentOdo = Double.parseDouble(currentOdoStr);
            double previousOdo = Double.parseDouble(previousOdoStr);

            // ✅ If previous odo is 0, skip the remaining validations
            if (previousOdo == 0) {
                return true;
            }
            double maxOdoLimit = Double.parseDouble(sharedPref.getMaxODOLimit());
            double allowedMaxOdo = previousOdo + maxOdoLimit;

            if (currentOdo < previousOdo) {
                showDialog("Current odometer should not be less than previous odometer (" + previousOdo + ").");
                return false;
            }

            if (currentOdo > allowedMaxOdo) {
                showDialog("Current odometer should not exceed the allowed limit of (" + allowedMaxOdo + ").");
                return false;
            }

            return true;
        } catch (NumberFormatException e) {
            Log.e("OdometerValidation", "NumberFormatException: " + e.getMessage());
            showDialog("Invalid number format. Please enter a valid odometer reading.");
            return false;
        }
    }

    private boolean isNumeric(String str) {
        return str.matches("\\d+(\\.\\d+)?");
    }





}












