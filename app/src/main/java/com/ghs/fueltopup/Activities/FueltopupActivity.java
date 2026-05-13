package com.ghs.fueltopup.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.location.Location;
import android.location.LocationManager;
import android.media.ExifInterface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;


import com.ghs.fueltopup.R;
import com.ghs.fueltopup.model.Image;
import com.ghs.fueltopup.model.Transaction;
import com.ghs.fueltopup.response.CardswipedResponse;
import com.ghs.fueltopup.response.DeleteImagesResponse;
import com.ghs.fueltopup.response.ImageResponse;
import com.ghs.fueltopup.response.MasterCardswipedResponse;
import com.ghs.fueltopup.response.MasterTankStatusResponse;
import com.ghs.fueltopup.response.PushResponse;
import com.ghs.fueltopup.response.PushedAmountResponse;
import com.ghs.fueltopup.response.TransactionResponse;
import com.ghs.fueltopup.response.UploadImagesResponse;
import com.ghs.fueltopup.response.UploadPictureResponse;
import com.ghs.fueltopup.retrofit_interface.GetDataService;
import com.ghs.fueltopup.retrofit_interface.RetrofitClientInstance;
import com.ghs.fueltopup.util.GPSTracker;
import com.ghs.fueltopup.util.SharedPref;
import com.ghs.fueltopup.util.Utils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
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

public class FueltopupActivity extends AppCompatActivity implements View.OnClickListener {

    private EditText gps_odo, et_odo;
    private TextView tv_gps, tv_eamount, tv_podo, tv_vid, tv_efl, tv_petrostatus, tv_ptime, tv_version, tv_ctid,tv_cardstatus;

    private Button btn_submit, btnCancel, btn_refresh,btn_confirm,btn_nconfirm;

    private ImageView picture1, picture2, picture3, remove_pre_clustermeter, remove_post_clustermeter,remove_nozzle_slip,
            img_s_pre,img_f_pre,img_snozzle,img_fnozzle,img_s_post,img_f_post,img_s_confirm,img_f_confirm;
    private Bitmap bp1, bp2, bp3;
    private GetDataService service,imageservice;
    private Context ctx;
    private SharedPref sharedPref;
    private LinearLayout ll_petrocardstatus,ll_tankstatus;
    private static final String TAG = "FueltopupActivity";
    private RadioButton rd_tybutton, rd_tnbutton, rd_cybutton, rd_cnbutton;
    private Spinner tank_reason, card_reason;
    private View lastClickedView;
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    private static final int REQUEST_IMAGE_CAPTURE = 102;
    private static final String PREFS_NAME = "MyPrefs";
    private static final String PETROCARDSTATUS_VISIBLE_KEY = "PetrocardStatusVisible";
    private static final String TANKSTATUS_VISIBLE_KEY = "TankStatusVisible";
    private boolean isPreClusterMeterCaptured = false;
    private boolean isPostClusterMeterCaptured = false;
    private boolean isNozzleSlipCaptured = false;
    private boolean isImageCaptured = false;
    private boolean isBackNavigationAllowed = true;
    private String statuscode;

    private boolean isFirstVerificationDone = false;
    private boolean isSecondVerificationDone = false;
    private boolean isThirdVerificationDone = false;

    private boolean isConfirmButtonClicked = false;
    private boolean isPushAmountSuccessful = false;
    private boolean isPreImageCaptured = false;
    private boolean isNozzleImageCaptured = false;


    private static final String REMOVE_PRE_VISIBLE_KEY = "remove_pre_clustermeter_visible";






    private static final String STATUS_CODE_PRE = "107";
    private static final String STATUS_CODE_POST = "107";
    private static final String STATUS_CODE_NOZZLE = "107";
    private static final String STATUS_CODE_POST_TRY_AGAIN = "105";
    private static final String STATUS_CODE_NOZZLE_TRY_AGAIN = "105";
    private static final String STATUS_CODE_PRE_TRY_AGAIN = "106";

    private static final String STATUS_CODE_AMOUNT = "200";
    private static final String STATUS_CODE_TRY_AGAIN = "201";
    private Uri imageUri;
    private String currentPhotoPath;






    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fueltopup_transaction);

        ctx = this;
        service = RetrofitClientInstance.getRetrofitInstance().create(GetDataService.class);
        imageservice = RetrofitClientInstance.getRetrofitInstanceimage().create(GetDataService.class);
        sharedPref = new SharedPref(ctx);



        gps_odo = findViewById(R.id.gps_odo);
        et_odo = findViewById(R.id.et_odo);
        //et_other = findViewById(R.id.et_other);
        btn_submit = findViewById(R.id.btn_submit);
        btn_refresh = findViewById(R.id.btn_refresh);

        img_s_pre = findViewById(R.id.img_s_pre);
        img_f_pre = findViewById(R.id.img_f_pre);
        img_snozzle = findViewById(R.id.img_snozzle);
        img_fnozzle = findViewById(R.id.img_fnozzle);
        img_s_post = findViewById(R.id.img_s_post);
        img_f_post = findViewById(R.id.img_f_post);
        img_s_confirm = findViewById(R.id.img_s_confirm);
        img_f_confirm = findViewById(R.id.img_f_confirm);

        ll_tankstatus = findViewById(R.id.ll_tankstatus);
        btn_confirm = findViewById(R.id.btn_confirm);
        btn_nconfirm = findViewById(R.id.btn_nconfirm);




        // ll_notchk = findViewById(R.id.ll_notchk);
        btnCancel = findViewById(R.id.btn_cancel);
        //tankFullCheckBox = findViewById(R.id.tankfull_chk);
        picture1 = findViewById(R.id.pre_clustermeter);
        picture2 = findViewById(R.id.nozzle_slip);
        picture3 = findViewById(R.id.post_clustermeter);
        tv_podo = findViewById(R.id.tv_podo);
        tv_gps = findViewById(R.id.tv_gps);
        tv_vid = findViewById(R.id.tv_vid);
        tv_eamount = findViewById(R.id.tv_eamount);
        tv_petrostatus = findViewById(R.id.tv_petrostatus);
        ll_petrocardstatus = findViewById(R.id.ll_petrocardstatus);
        tv_ptime = findViewById(R.id.tv_ptime);
        tv_efl = findViewById(R.id.tv_efl);
        tv_version = findViewById(R.id.tv_version);
       // tv_version.setText("Version : " + currentVersionCode());
        String appVersion = sharedPref.getVersion(); // Retrieve version from Shared Preferences
        if (appVersion != null && !appVersion.isEmpty()) {
            tv_version.setText("Version : " + appVersion);
        } else {
            tv_version.setText("Version : N/A"); // Fallback if version is not available
        }

        tv_ctid = findViewById(R.id.tv_ctid);
        tv_ctid.setText(SharedPref.getCurrent_TxnID());

        rd_tybutton = findViewById(R.id.rd_tybutton);
        rd_tnbutton = findViewById(R.id.rd_tnbutton);
        rd_cybutton = findViewById(R.id.rd_cybutton);
        rd_cnbutton = findViewById(R.id.rd_cnbutton);
        tank_reason = findViewById(R.id.ssp_reason);
        card_reason = findViewById(R.id.ssp_cardreason);
        tank_reason.setVisibility(View.GONE);
        card_reason.setVisibility(View.GONE);


        ProgressBar progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.GONE);


        picture1.setOnClickListener(this);
        picture2.setOnClickListener(this);
        picture3.setOnClickListener(this);
        btn_submit.setOnClickListener(this);
        btn_refresh.setOnClickListener(this);
        btnCancel.setOnClickListener(this);
        btn_confirm.setOnClickListener(this);
        loadTankReasonsIntoDropdown();
        loadCardswipedIntoDropdown();
        //clearImagesIfTransactionIdMismatch();


        sharedPref = SharedPref.getInstance(this);
        // Initialize your buttons
        //rd_tybutton.setEnabled(false);
        //rd_tnbutton.setEnabled(false);

        // Load saved states
        // isPreImageCaptured = getSharedPrefBoolean("isPreImageCaptured", false);
        //  isNozzleImageCaptured = getSharedPrefBoolean("isNozzleImageCaptured", false);


        validateAndEnableButtons();



        // Load the confirm button clicked state
        isConfirmButtonClicked = sharedPref.isConfirmButtonClicked();


        // Restore the visibility state of the submit button
        // SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        //  boolean isSubmitButtonVisible = prefs.getBoolean("submitButtonVisible", false);
        // btn_submit.setVisibility(isSubmitButtonVisible ? View.VISIBLE : View.GONE);







        Intent intent = getIntent();
        if (intent != null) {
            String vehicle = SharedPref.getVehicle_no();
            String gpskm = SharedPref.getEst_Gps_Kms();
            String earlyFuelAmount = SharedPref.getEarly_fuel_appr_amount();
            String eamount;

            String creditlimit = SharedPref.getCardlimit();
            String tempelgamount = SharedPref.getEst_Elg_Amount();
            String covrtElgAmount = tempelgamount.replace(",", "");

            // Convert estElgAmount to double for comparison
            double estElgAmountValue = Double.parseDouble(covrtElgAmount);
            double creditvalue = Double.parseDouble(creditlimit);

            if (earlyFuelAmount != null && !earlyFuelAmount.isEmpty()) {
                eamount = earlyFuelAmount; // If early fuel amount is available, use it
            } else {
                // If earlyFuelAmount is not available, check estElgAmountValue against creditvalue
                if (estElgAmountValue >= creditvalue) {
                    eamount = creditlimit; // If eligible for credit, show credit limit
                } else {
                    eamount = tempelgamount; // If not eligible for credit, show temp eligible amount
                }
            }
            String earlyFuelOdometer = SharedPref.getEarly_fuel_odometer();
            String lastOdometer = SharedPref.getLast_odoMeter();

            // Debugging lines
            Log.e("OdometerDebug", "earlyFuelOdometer: " + earlyFuelOdometer);
            Log.e("OdometerDebug", "lastOdometer: " + lastOdometer);
            Log.e("AmountDebug", "earlyFuelAmount: " + earlyFuelAmount);
            Log.e("AmountDebug", "eamount: " + eamount);

            // Set data to TextViews
            if (vehicle != null) {
                tv_vid.setText(vehicle);
            }
            if (gpskm != null) {
                tv_gps.setText(gpskm);
            }
            if (eamount != null) {
                tv_eamount.setText(eamount);
            }
            if (lastOdometer != null) {
                tv_podo.setText(lastOdometer);
            }


            // Calculate and set odometer value
            if (gpskm != null && lastOdometer != null) {
                try {
                    double gpskmValue = Double.parseDouble(gpskm);
                    double podoValue = Double.parseDouble(lastOdometer);
                    double sum = gpskmValue + podoValue;
                    gps_odo.setText(String.valueOf(sum));
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                    gps_odo.setText("Error");
                }
            }
        }






        //loadSavedImages();





        remove_pre_clustermeter = findViewById(R.id.remove_pre_clustermeter);
        remove_post_clustermeter = findViewById(R.id.remove_post_clustermeter);
        remove_nozzle_slip = findViewById(R.id.remove_nozzle_slip);





        remove_pre_clustermeter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bp1 != null) {
                    if(isInternetConnected()){
                        updateimage(bp1, "pre", "106");
                        bp1 = null;
                        bp2 = null;
                        bp3 = null;
                        clearSavedImages();
                        resetUIForPreCapture();
                    } else {
                        showDialog("No internet connection. Please check your network and try again.");
                    }
                }
            }
        });




        remove_post_clustermeter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bp3 != null) {
                    if(isInternetConnected()){
                        updateimage(bp3, "post", "105");
                        bp3 = null;
                        picture3.setImageResource(R.drawable.cluster);
                        picture3.setClickable(true);
                        remove_post_clustermeter.setVisibility(View.GONE);
                        img_s_post.setVisibility(View.GONE);
                        img_f_post.setVisibility(View.GONE);
                        isPostClusterMeterCaptured = false;
                        picture3.setEnabled(true);
                    } else {
                        showDialog("No internet connection. Please check your network and try again.");
                    }
                }
            }
        });



        remove_nozzle_slip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (bp2 != null) {
                    if(isInternetConnected()){
                        updateimage(bp2, "nozzle", "105");
                        bp2 = null;
                        picture2.setImageResource(R.drawable.fnozile);
                        picture2.setClickable(true);
                        remove_nozzle_slip.setVisibility(View.GONE);
                        img_snozzle.setVisibility(View.GONE);
                        img_fnozzle.setVisibility(View.GONE);
                        isNozzleSlipCaptured = false;
                        rd_tybutton.setEnabled(false);
                        rd_tnbutton.setEnabled(false);
                       // setUITonotConfirmState();
                        picture3.setEnabled(false);
                    } else {
                        showDialog("No internet connection. Please check your network and try again.");
                    }

                }
            }
        });


        btn_refresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isInternetConnected()) {
                    showDialog("No internet connection. Please check your network and try again.");
                } else {

                }
            }
        });


        btn_confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Show confirmation dialog first
                new AlertDialog.Builder(FueltopupActivity.this)
                        .setTitle("Confirm")
                        .setMessage("Are you sure you want to confirm?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Check internet connection and validate
                                if (isInternetConnected()) {
                                    if (validate()) {
                                        pushamount(STATUS_CODE_AMOUNT);
                                    }
                                } else {
                                    showDialog("No internet connection. Please check your network and try again.");
                                }


                            }
                        })
                        .setNegativeButton("No", null) // User clicks "No" to cancel
                        .show();
            }
        });



        // "No" Tank Full Radio Button
        rd_tnbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (rd_tnbutton.isChecked()) {
                    // Validate required images
                    if (!validateImagesCaptured()) {
                        rd_tnbutton.setChecked(false); // Prevent selection if validation fails
                        return;
                    }
                    // Proceed if validation passes
                    rd_tybutton.setChecked(false); // Uncheck "Yes" option
                    tank_reason.setVisibility(View.VISIBLE); // Show dropdown for selecting reason
                    tank_reason.setSelection(0); // Reset dropdown to default position
                    btn_confirm.setVisibility(View.GONE); // Hide confirm button
                    btn_nconfirm.setVisibility(View.VISIBLE);
                    remove_nozzle_slip.setVisibility(View.GONE);// Show non-confirm button
                } else {
                    // Reset UI when "No" is deselected
                    resetTankFullUI();
                }
            }
        });

// "Yes" Tank Full Radio Button
        rd_tybutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (rd_tybutton.isChecked()) {
                    rd_tnbutton.setChecked(false); // Uncheck "No" option
                    resetTankFullUI(); // Reset UI for tank full state
                }
            }
        });


// Card Swipe Radio Buttons
        rd_cybutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (rd_cybutton.isChecked()) {
                    rd_cnbutton.setChecked(false);
                    // rd_cnbutton.setEnabled(false);
                    card_reason.setVisibility(View.GONE);
                    remove_post_clustermeter.setVisibility(View.GONE);
                }
            }
        });

        rd_cnbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (rd_cnbutton.isChecked()) {
                    rd_cybutton.setChecked(false);
                    // rd_cybutton.setEnabled(false);
                    card_reason.setVisibility(View.VISIBLE);
                    remove_post_clustermeter.setVisibility(View.GONE);
                }
            }
        });





        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (!isInternetConnected()) {
                    // Show dialog if no internet connection is detected
                    showDialog("No internet connection. Please check your network and try again.");
                    return;
                }
                if (validateInputs()) {
                    // Only proceed with the submission if pushamount was successful
                    if (isPushAmountSuccessful) {
                        submitTransaction();
                    } else {
                        showDialog("Transaction submission failed. Please select the confirm button...");
                    }
                }
            }
        });



        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // clearImagesIfTransactionIdMismatch();
                clearSavedImages();
                resetUIForPreCapture();
                navigateToTransactionActivity();
            }
        });


// Listener for the dropdown
        tank_reason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                // Check if rd_tnbutton is selected and a valid reason is selected
                if (rd_tnbutton.isChecked() && position >= 1) { // Assuming position 0 is the default/no selection
                    btn_confirm.setVisibility(View.VISIBLE);
                    btn_nconfirm.setVisibility(View.GONE);// Show the confirm button
                    btn_confirm.setEnabled(true); // Enable the button
                } else {
                    btn_confirm.setVisibility(View.GONE);
                    btn_nconfirm.setVisibility(View.VISIBLE);// Hide the confirm button if no valid reason is selected
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                btn_confirm.setVisibility(View.GONE);
                btn_nconfirm.setVisibility(View.VISIBLE);
            }
        });

    }


    // Helper Method: Reset Tank Full UI
    private void resetTankFullUI() {
        tank_reason.setVisibility(View.GONE); // Hide dropdown
        tank_reason.setSelection(0); // Reset dropdown to default position
        btn_confirm.setVisibility(View.VISIBLE); // Hide confirm button
        btn_nconfirm.setVisibility(View.GONE); // Hide non-confirm button
        remove_nozzle_slip.setVisibility(View.GONE);
    }


    private void clearSavedImages() {
        String transactionId = SharedPref.getCurrent_TxnID();
        File file1 = new File(getFilesDir(), "image1_" + transactionId + ".png");
        File file2 = new File(getFilesDir(), "image2_" + transactionId + ".png");
        File file3 = new File(getFilesDir(), "image3_" + transactionId + ".png");

        if (file1.exists()) {
            file1.delete();
        }
        if (file2.exists()) {
            file2.delete();
        }
        if (file3.exists()) {
            file3.delete();
        }
    }

    private void resetUIForPreCapture() {
        picture1.setImageResource(R.drawable.cluster);
        picture1.setClickable(true);
        remove_pre_clustermeter.setVisibility(View.GONE);
        img_s_pre.setVisibility(View.GONE);

        picture2.setImageResource(R.drawable.fnozile);
        picture2.setClickable(false);
        remove_nozzle_slip.setVisibility(View.GONE);
        img_snozzle.setVisibility(View.GONE);

        picture3.setImageResource(R.drawable.cluster);
        picture3.setClickable(false);
        remove_post_clustermeter.setVisibility(View.GONE);
        img_s_post.setVisibility(View.GONE);

        isPreClusterMeterCaptured = false;
        isNozzleSlipCaptured = false;
        isPostClusterMeterCaptured = false;

        btnCancel.setVisibility(View.VISIBLE);
    }


    private void loadTankReasonsIntoDropdown() {
        String json = sharedPref.getReasons();
        if (json != null && !json.isEmpty()) {
            Gson gson = new Gson();
            Type type = new TypeToken<List<MasterTankStatusResponse.Reason>>() {}.getType();
            List<MasterTankStatusResponse.Reason> reasons = gson.fromJson(json, type);


            ArrayAdapter<MasterTankStatusResponse.Reason> adapter = new ArrayAdapter<MasterTankStatusResponse.Reason>(
                    this,
                    android.R.layout.simple_spinner_item,
                    reasons
            ) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    if (convertView == null) {
                        LayoutInflater inflater = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                        convertView = inflater.inflate(android.R.layout.simple_spinner_item, parent, false);
                    }
                    TextView textView = convertView.findViewById(android.R.id.text1);
                    textView.setText(reasons.get(position).getReasons());
                    return convertView;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    return getView(position, convertView, parent);
                }
            };

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            tank_reason.setAdapter(adapter);
        } else {
            showDialog("Tank full reasons not available");
        }
    }


    private void loadCardswipedIntoDropdown() {
        String json = sharedPref.getCardSwipeReasons();
        if (json != null && !json.isEmpty()) {
            Gson gson = new Gson();
            Type type = new TypeToken<List<MasterCardswipedResponse.Reason>>() {}.getType();
            List<MasterCardswipedResponse.Reason> reasons = gson.fromJson(json, type);

            // Create custom ArrayAdapter
            ArrayAdapter<MasterCardswipedResponse.Reason> adapter = new ArrayAdapter<MasterCardswipedResponse.Reason>(
                    this,
                    android.R.layout.simple_spinner_item,
                    reasons
            ) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    if (convertView == null) {
                        LayoutInflater inflater = (LayoutInflater) getContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                        convertView = inflater.inflate(android.R.layout.simple_spinner_item, parent, false);
                    }
                    TextView textView = convertView.findViewById(android.R.id.text1);
                    textView.setText(reasons.get(position).getReasons());
                    return convertView;
                }

                @Override
                public View getDropDownView(int position, View convertView, ViewGroup parent) {
                    return getView(position, convertView, parent);
                }
            };

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            card_reason.setAdapter(adapter);
        } else {
            showDialog("Card not swiped reasons not available");
        }
    }







    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.pre_clustermeter:
                lastClickedView = view;
                captureImage();
                break;
            case R.id.nozzle_slip:
                if (isPreClusterMeterCaptured) {
                    lastClickedView = view;
                    captureImage();
                } else {
                    showDialog("Please capture pre_clustermeter first");
                }
                break;
            case R.id.post_clustermeter:

                // Ensure confirm button is clicked
                if (!sharedPref.isConfirmButtonClicked()) {
                    showDialog("Please click the confirm button");
                    return;
                }

                if (!isPushAmountSuccessful) {
                    showDialog("Push amount to card must be successful before capturing post_clustermeter");
                    return;
                }
                if (isPreClusterMeterCaptured && isNozzleSlipCaptured) {
                    lastClickedView = view;
                    captureImage();
                } else {
                    showDialog("Please capture pre_clustermeter and nozzle_slip first");
                }
                break;
          /*  case R.id.btn_cancel:
                cancelImageCapture();
                navigateToTransactionActivity();
                break;*/
            case R.id.remove_pre_clustermeter:
                removeCapturedImage(picture1);
                // Disable capturing picture2 until picture1 is recaptured
                picture2.setEnabled(false);
                break;
            case R.id.remove_nozzle_slip:
                removeCapturedImage(picture2);
                // Disable capturing picture3 until picture2 is recaptured
                picture3.setEnabled(false);
                //break;
            case R.id.remove_post_clustermeter:
                removeCapturedImage(picture3);
                break;
            // Handle other onClick cases...
        }
    }


    private void removeCapturedImage(ImageView imageView) {
        if (imageView == null) {
            return;
        }
        if (imageView == picture1) {
            bp1 = null;
            picture1.setImageResource(R.drawable.cluster);
            picture1.setClickable(true);
            remove_pre_clustermeter.setVisibility(View.GONE);
            isPreClusterMeterCaptured = false;
            picture2.setEnabled(false);
        } else if (imageView == picture3) {
            bp3 = null;
            picture3.setImageResource(R.drawable.cluster);
            picture3.setClickable(true);
            remove_post_clustermeter.setVisibility(View.GONE);
            isPostClusterMeterCaptured = false;
        } else if (imageView == picture2) {
            bp2 = null;
            picture2.setImageResource(R.drawable.fnozile);
            picture2.setClickable(true);
            //remove_nozzle_slip.setVisibility(View.GONE);
            isNozzleSlipCaptured = false;
        }

        // Check if any image is still captured
        // isImageCaptured = isPreClusterMeterCaptured || isPostClusterMeterCaptured || isNozzleSlipCaptured;
        updateCancelButtonState();

    }


    private void navigateToTransactionActivity() {
        Intent intent = new Intent(this, TransactionActivity.class);
        startActivity(intent);
        finish();
    }






    private void updateCancelButtonState() {
        boolean isAnyImageCaptured = isPreClusterMeterCaptured || isNozzleSlipCaptured || isPostClusterMeterCaptured;
        btnCancel.setVisibility(isAnyImageCaptured ? View.GONE : View.VISIBLE);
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
                captureImage(); // Call captureImage() directly after permission is granted
            } else {
                showDialog("Camera permission denied");
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            if (currentPhotoPath != null) {
                new Thread(() -> { // Run in a background thread
                    File imgFile = new File(currentPhotoPath);
                    if (imgFile.exists()) {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inSampleSize = 2; // Reduce size to speed up
                        Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath(), options);
                        if (bitmap != null) {
                            try {
                                ExifInterface exif = new ExifInterface(imgFile.getAbsolutePath());
                                int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED);
                                bitmap = rotateBitmap(bitmap, orientation);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }

                            Bitmap finalBitmap = bitmap;
                            runOnUiThread(() -> handleCapturedImage(finalBitmap)); // Update UI on main thread
                        }
                    }
                }).start();
            } else {
                Log.e("onActivityResult", "Image file path is null");
            }
        } else {
            Log.e("onActivityResult", "Image capture failed or canceled");
        }
    }
    private Bitmap rotateBitmap(Bitmap bitmap, int orientation) {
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
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                matrix.preScale(-1.0f, 1.0f);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                matrix.preScale(1.0f, -1.0f);
                break;
            default:
                return bitmap;
        }
        try {
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (OutOfMemoryError e) {
            e.printStackTrace();
            return bitmap;
        }
    }


    private void handleCapturedImage(Bitmap imageBitmap) {
        if (imageBitmap != null) {
            if (lastClickedView != null) {
                String captureDateTime = getCurrentDateTime();
                String latitudeLongitude = getLatitudeLongitude();
                String transactionId = SharedPref.getCurrent_TxnID();
                String overlayTextAbove = "Date & Time: " + captureDateTime;
                String overlayTextBelow = latitudeLongitude + "\n" +
                        "Transaction ID: " + transactionId;

                Bitmap mutableBitmap = imageBitmap.copy(Bitmap.Config.ARGB_8888, true);
                if (mutableBitmap == null) {
                    Log.e("handleCapturedImage", "Failed to create mutable bitmap");
                    return;
                }
                Canvas canvas = new Canvas(mutableBitmap);
                Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
                paint.setColor(Color.WHITE);
                paint.setTextSize(50);

                int xAbove = 20;
                int yAbove = 40;
                String[] linesAbove = overlayTextAbove.split("\n");
                for (String line : linesAbove) {
                    canvas.drawText(line, xAbove, yAbove, paint);
                    yAbove += paint.descent() - paint.ascent();
                }

                int xBelow = 20;
                int yBelow = mutableBitmap.getHeight() - 20;
                String[] linesBelow = overlayTextBelow.split("\n");
                for (String line : linesBelow) {
                    yBelow -= paint.descent() - paint.ascent();
                    canvas.drawText(line, xBelow, yBelow, paint);
                }



                String fileName = null;
                switch (lastClickedView.getId()) {
                    case R.id.pre_clustermeter:
                        bp1 = mutableBitmap;
                        fileName = "image1_" + transactionId + ".png";
                        saveBitmapToFile(bp1, fileName);
                        if(isInternetConnected()){
                            uploadImage(bp1, "pre", STATUS_CODE_PRE);
                        } else {
                            showDialog("No internet connection. Please check your network and try again.");
                        }
                        break;
                    case R.id.nozzle_slip:
                        bp2 = mutableBitmap;
                        fileName = "image2_" + transactionId + ".png";
                        saveBitmapToFile(bp2, fileName);
                        if(isInternetConnected()){
                            uploadImage(bp2, "nozzle", STATUS_CODE_NOZZLE);
                        } else {
                            showDialog("No internet connection. Please check your network and try again.");
                        }
                        //validateNozzleSlip(mutableBitmap);
                        break;
                    case R.id.post_clustermeter:

                        bp3 = mutableBitmap;
                        fileName = "image3_" + transactionId + ".png";
                        saveBitmapToFile(bp3, fileName);
                        if(isInternetConnected()){
                            uploadImage(bp3, "post", STATUS_CODE_POST);
                        } else {
                            showDialog("No internet connection. Please check your network and try again.");
                        }
                        break;
                }
                //isImageCaptured = true;
                // updateCancelButtonState();

            } else {
                Log.e("handleCapturedImage", "Bitmap or lastClickedView is null");
            }
        } else {
            Log.e("handleCapturedImage", "imageBitmap is null");
        }
    }


   /* private void validateNozzleSlip(Bitmap bitmap) {

        InputImage image = InputImage.fromBitmap(bitmap, 0);

        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(text -> {

                    String detectedText = text.getText()
                            .toLowerCase()
                            .replaceAll("[^a-z0-9 ]", "");

                    Log.d("OCR_TEXT", detectedText);

                    int matchCount = 0;

                    String[] keywords = {

                            // IOCL
                            "indian", "oil", "iocl",

                            // Bharat Petroleum
                            "bharat", "petroleum", "bpcl", "bharatpetroleum",

                            // Hindustan Petroleum
                            "hindustan", "hp", "hpcl",

                            // Reliance
                            "reliance", "reliancepetrol", "reliancefuel",

                            // Nayara (Essar)
                            "nayara", "essar", "essaroil",

                            // Shell
                            "shell",

                            // Generic fuel words
                            "petrol", "diesel", "fuel", "pump", "filling",

                            // Billing keywords
                            "invoice", "bill", "receipt",

                            // Transaction keywords
                            "txn", "transaction", "receiptno",

                            // Quantity & price
                            "amount", "amt", "total",
                            "volume", "vol", "litre", "ltr",
                            "rate", "price",

                            // Other
                            "density", "nozzle"
                    };
                    for (String word : keywords) {
                        if (detectedText.contains(word)) {
                            matchCount++;
                        }
                    }

                    Log.d("MATCH_COUNT", String.valueOf(matchCount));

                    // ✅ RELAXED CONDITION
                    if (matchCount >= 2) {

                        bp2 = bitmap;

                        String transactionId = SharedPref.getCurrent_TxnID();
                        String fileName = "image2_" + transactionId + ".png";

                        saveBitmapToFile(bp2, fileName);

                        if (isInternetConnected()) {
                            uploadImage(bp2, "nozzle", STATUS_CODE_NOZZLE);
                        }

                    } else {
                        showDialog("Please capture valid nozzle slip");
                    }

                })
                .addOnFailureListener(e -> {
                    showDialog("Unable to read slip. Please capture again.");
                });
    }*/



  private void uploadImage(Bitmap bitmap, String imageType, String statusCode) {


        if (bitmap == null) {
            Log.e("uploadImage", "Bitmap is null");
            return;
        }


        if (!isInternetConnected()) {
            showDialog("No internet connection. Please check your network and try again.");
            Log.e("uploadImage", "No internet connection.");
            return;
        }

        String transactionId = SharedPref.getCurrent_TxnID();
        String vehicleNo = SharedPref.getVehicle_no();
        String captureTime = getCurrentDateTime();
        String location = getLatitudeLongitude();
        String last_transaction_id = SharedPref.getLast_Transaction_id();

        if (transactionId == null || transactionId.isEmpty() || vehicleNo == null || vehicleNo.isEmpty()) {
            showDialog("Transaction ID or Vehicle Number is missing.");
            return;
        }

     /*   if (last_transaction_id == null || last_transaction_id.isEmpty()) {
            showDialog("Last Transaction is missing.");
            return;
        }*/

       String[] parts = location.split(", ");
        double latitude = 0.0;
        double longitude = 0.0;
        try {
            latitude = Double.parseDouble(parts[0].substring(parts[0].indexOf(":") + 2));
            longitude = Double.parseDouble(parts[1].substring(parts[1].indexOf(":") + 2));
        } catch (Exception e) {
            Log.e("uploadImage", "Failed to parse latitude and longitude", e);
            return;
        }

        File file = Utils.bitmapToFile(bitmap, "image.jpg", ctx, captureTime, latitude, longitude, transactionId);
        if (file == null) {
            Log.e("uploadImage", "File is null");
            return;
        }

        RequestBody reqFile = RequestBody.create(file, okhttp3.MediaType.parse("image/*"));
        MultipartBody.Part imageName = MultipartBody.Part.createFormData("image_name", file.getName(), reqFile);
        MultipartBody.Part transactionIdPart = MultipartBody.Part.createFormData("transaction_id", transactionId);
        MultipartBody.Part lasttransactionIdPart = MultipartBody.Part.createFormData("transaction_id", last_transaction_id);
        MultipartBody.Part vehicleNoPart = MultipartBody.Part.createFormData("vehicle_no", vehicleNo);
        MultipartBody.Part imageTypePart = MultipartBody.Part.createFormData("image_type", imageType);
        MultipartBody.Part latitudePart = MultipartBody.Part.createFormData("latitude", String.valueOf(latitude));
        MultipartBody.Part longitudePart = MultipartBody.Part.createFormData("longitude", String.valueOf(longitude));
        MultipartBody.Part captureTimePart = MultipartBody.Part.createFormData("capture_time", captureTime);
        MultipartBody.Part statusCodePart = MultipartBody.Part.createFormData("status_code", statusCode);

        Call<UploadImagesResponse> call = imageservice.uploadimages(
                transactionIdPart,
                vehicleNoPart,
                imageTypePart,
                imageName,
                latitudePart,
                longitudePart,
                captureTimePart,
                statusCodePart
                // lasttransactionIdPart
        );

        call.enqueue(new Callback<UploadImagesResponse>() {
            @Override
            public void onResponse(Call<UploadImagesResponse> call, Response<UploadImagesResponse> response) {

                if (response.isSuccessful()) {
                    UploadImagesResponse uploadImagesResponse = response.body();
                    if (uploadImagesResponse != null) {
                        handleImageUploadResponse(uploadImagesResponse, imageType);
                    } else {
                        Log.e("uploadImage", "Response body is null");
                    }
                } else {
                    Log.e("uploadImage", "Response not successful: " + response.message());
                    showDialog("Failed to upload image: " + response.message());


                }
            }

            @Override
            public void onFailure(Call<UploadImagesResponse> call, Throwable t) {
                Log.e("uploadImage", "Error: " + t.getMessage(), t);
                showDialog("The request was aborted due to a poor internet connection. Please try again.");

            }
        });
    }
    private void handleImageUploadResponse(UploadImagesResponse response, String imageType) {
        String statusCode = response.getStatusCode();
        String message = response.getMessage();


        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();


        switch (imageType) {
            case "pre":
                if ("1000".equals(statusCode)) {
                    // Successfully uploaded
                    runOnUiThread(() -> {

                        // Set the appropriate visibility for the images based on status code
                        saveImageLocally(bp1);
                        picture1.setImageBitmap(bp1); // Set captured image to picture1
                        picture1.setClickable(false); // Make picture1 non-clickable
                        isPreClusterMeterCaptured = true; // Set flag for pre-cluster meter capture
                        picture2.setEnabled(true); // Enable picture2 for the next action
                        picture2.setClickable(true); // Make picture2 clickable
                        //updatePicture2EnabledStatus(); // Update any further UI changes
                        img_s_pre.setVisibility(View.VISIBLE); // Show success image
                        img_f_pre.setVisibility(View.GONE); // Hide failure image
                        // isPreImageCaptured = true; // Flag that pre-image is captured
                        //saveSharedPrefBoolean("isPreImageCaptured", true); // Save in shared preferences
                        // validateAndEnableButtons(); // Enable further buttons if validation passes
                        remove_pre_clustermeter.setVisibility(View.VISIBLE); // Show remove button
                        btnCancel.setVisibility(View.GONE);
                        showDialog(message); // Show success dialog with the response message
                    });

                } else if ("107".equals(statusCode)) {
                    picture1.setImageResource(R.drawable.cluster); // Set captured image to picture1
                    picture1.setClickable(true); // Make picture1 non-clickable
                    isPreClusterMeterCaptured = false; // Set flag for pre-cluster meter capture
                    picture2.setEnabled(false); // Enable picture2 for the next action
                    picture2.setClickable(false);
                    img_f_pre.setVisibility(View.VISIBLE);
                    img_s_pre.setVisibility(View.GONE);
                    remove_pre_clustermeter.setVisibility(View.VISIBLE);
                    showDialog(message);
                    bp1=null;
                    btnCancel.setVisibility(View.VISIBLE);
                    //saveSharedPrefBoolean("isPreImageCaptured", false);
                    // resetPreClusterMeterUI();
                   // captureImage();
                } else {
                    showDialog("Unknown status code: " + statusCode);
                }
                break;

            case "nozzle":
                if ("1000".equals(statusCode)) {
                    runOnUiThread(() -> {
                        picture2.setImageBitmap(bp2);
                        picture2.setClickable(false);
                        remove_nozzle_slip.setVisibility(View.VISIBLE);
                        remove_pre_clustermeter.setVisibility(View.GONE);
                        isNozzleSlipCaptured = true;
                        //saveSharedPrefBoolean("isNozzleImageCaptured", true);
                        img_snozzle.setVisibility(View.VISIBLE);
                        img_fnozzle.setVisibility(View.GONE);
                        picture3.setEnabled(true);
                        picture3.setClickable(true);
                        validateAndEnableButtons();
                        showDialog(message);
                        btnCancel.setVisibility(View.GONE);
                        setUITonotConfirmState();
                        // savePetrocardStatusVisibility(true);
                    });
                }else if ("107".equals(statusCode)){
                    //deletenozzleimage();
                    img_fnozzle.setVisibility(View.VISIBLE);
                    remove_nozzle_slip.setVisibility(View.GONE);
                    img_snozzle.setVisibility(View.GONE);
                    isNozzleSlipCaptured = false;
                    //saveSharedPrefBoolean("isNozzleImageCaptured", false);
                    bp2 = null;
                    picture2.setImageResource(R.drawable.fnozile);
                    picture2.setClickable(true);
                    //remove_nozzle_slip.setVisibility(View.GONE);
                    // isNozzleSlipCaptured = false;
                    picture3.setEnabled(false);
                    btnCancel.setVisibility(View.GONE);
                   // resetNozzleSlipUI();
                   // captureImage();

                } else {
                    showDialog("Unknown status code: " + statusCode);
                }
                break;


            case "post":
                if ("1000".equals(statusCode)) {
                    runOnUiThread(() -> {
                        picture3.setImageBitmap(bp3);
                        picture3.setClickable(false);
                        remove_post_clustermeter.setVisibility(View.VISIBLE);
                        remove_nozzle_slip.setVisibility(View.GONE);
                        img_s_post.setVisibility(View.VISIBLE);
                        img_f_post.setVisibility(View.GONE);
                        btn_submit.setVisibility(View.VISIBLE);
                        isPostClusterMeterCaptured =true;
                        btnCancel.setVisibility(View.GONE);
                        setUIToConfirmSuccessState();
                        saveUIState();
                        //saveSharedPrefBoolean("isNozzleImageCaptured", true);
                        //editor.putBoolean("submitButtonVisible", true);
                        //editor.apply();
                        showDialog(message);
                    });
                } else if ("107".equals(statusCode)) {
                    deletepostimage();
                    img_f_post.setVisibility(View.VISIBLE);
                    img_s_post.setVisibility(View.GONE);
                    showDialog(message);
                    //resetPostClusterMeterUI();
                    captureImage();
                    bp3 = null;
                    picture3.setImageResource(R.drawable.cluster);
                    picture3.setClickable(true);
                    remove_post_clustermeter.setVisibility(View.GONE);
                    btnCancel.setVisibility(View.GONE);
                    isPostClusterMeterCaptured = false;
                    // editor.putBoolean("submitButtonVisible", false);
                    // editor.apply();
                } else {
                    showDialog("Unknown status code: " + statusCode);
                }
                break;

            default:
                showDialog("Unknown image type: " + imageType);
                break;
        }
    }






    private void validateAndEnableButtons() {
        if (isPreClusterMeterCaptured && isNozzleSlipCaptured) {
            rd_tybutton.setEnabled(true);
            rd_tnbutton.setEnabled(true);
            rd_tybutton.setClickable(true);
            rd_tnbutton.setClickable(true);

        } else {
            rd_tybutton.setEnabled(false);
            rd_tnbutton.setEnabled(false);
        }
    }

    private boolean validateImagesCaptured() {
        if (!isPreClusterMeterCaptured) {
            showDialog("Pre image is required.");
            return false;
        }
        if (!isNozzleSlipCaptured) {
            showDialog("Nozzle image is required.");
            return false;
        }
        return true;
    }



    // Helper methods for SharedPreferences
    private void saveSharedPrefBoolean(String key, boolean value) {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(key, value);
        editor.apply();
    }

    private boolean getSharedPrefBoolean(String key, boolean defaultValue) {
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        return prefs.getBoolean(key, defaultValue);
    }







    private void resetPreClusterMeterUI() {
        // Reset the UI elements related to pre_cluster_meter
        picture1.setImageResource(R.drawable.cluster); // Set default image resource
        picture1.setClickable(true);
        isPreClusterMeterCaptured = false;
        remove_pre_clustermeter.setVisibility(View.GONE);
    }

    private void resetPostClusterMeterUI() {
        // Reset the UI elements related to post_cluster_meter
        picture3.setImageResource(R.drawable.cluster); // Set default image resource
        picture3.setClickable(true);
        isPostClusterMeterCaptured = false;
        remove_post_clustermeter.setVisibility(View.GONE);
    }

    private void resetNozzleSlipUI() {
        // Reset the UI elements related to nozzle_slip
        picture2.setImageResource(R.drawable.fnozile); // Set default image resource
        picture2.setClickable(true);
        isNozzleSlipCaptured = false;
        // Reset any other UI elements as needed
    }



    private void saveStatusVisibility(boolean isVisible) {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        //editor.putBoolean(PETROCARDSTATUS_VISIBLE_KEY, isVisible);
        //editor.putBoolean(TANKSTATUS_VISIBLE_KEY, isVisible);
        editor.apply();
    }

    private void savePetrocardStatusVisibility(boolean isVisible) {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean(PETROCARDSTATUS_VISIBLE_KEY, isVisible);
        editor.apply();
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



    private void saveImageLocally(Bitmap bitmap) {
        // Save the bitmap to a file or shared preferences
        File file = new File(ctx.getFilesDir(), "preimage.jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out); // Compress and save the image
            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("preimagePath", file.getAbsolutePath()); // Save the path of the image
            editor.apply();
        } catch (IOException e) {
            Log.e("saveImageLocally", "Error saving image", e);
        }
    }













    private void submitTransaction() {

        if (validateInputs()) {

            String transactionId = SharedPref.getCurrent_TxnID();
            String vehicleNumber = SharedPref.getVehicle_no();
            String stateAccountId = SharedPref.getState_account_id();
            String odometerValue = et_odo.getText().toString().trim();
            String gpsodometerValue = SharedPref.getLast_odoMeter();
            String submittedTime = Utils.getDateTime();
            String pilotEmployeeId = SharedPref.getPLoginId();
            String pilotName = SharedPref.getPLoginName();
            String earlyFuelStatus = "1";

            // ✅ Card Swiped Status
            String cardswipedstatus = rd_cybutton.isChecked() ? "1" : "0";

            // ✅ Reason Handling
            String cardnotswipedreasonId = "";

            if (cardswipedstatus.equals("0")) {
                MasterCardswipedResponse.Reason selectedReason =
                        (MasterCardswipedResponse.Reason) card_reason.getSelectedItem();

                if (selectedReason != null) {
                    cardnotswipedreasonId = String.valueOf(selectedReason.getId());
                } else {
                    showDialog("Please select card not swiped reason");
                    return;
                }
            }

            // ✅ Logs
            Log.e("API Request", "transaction_id " + transactionId);
            Log.e("API Request", "vehicle_number " + vehicleNumber);
            Log.e("API Request", "state_account_id " + stateAccountId);
            Log.e("API Request", "odometer " + odometerValue);
            Log.e("API Request", "gps_odo " + gpsodometerValue);
            Log.e("API Request", "submitted_time " + submittedTime);
            Log.e("API Request", "pilot_employee_id " + pilotEmployeeId);
            Log.e("API Request", "pilot_name " + pilotName);
            Log.e("API Request", "card_swiped " + cardswipedstatus);
            Log.e("API Request", "card_swiped_reason " + cardnotswipedreasonId);

            // ✅ Create Parts (SAFE)
            MultipartBody.Part transactionPart = safePart("transaction_id", transactionId);
            MultipartBody.Part vehiclePart = safePart("vehicle_no", vehicleNumber);
            MultipartBody.Part pilotIdPart = safePart("pilot_employee_id", pilotEmployeeId);
            MultipartBody.Part pilotNamePart = safePart("pilot_name", pilotName);
            MultipartBody.Part statePart = safePart("state_account_id", stateAccountId);
            MultipartBody.Part odoPart = safePart("odometer", odometerValue);
            MultipartBody.Part gpsPart = safePart("gps_odo", gpsodometerValue);
            MultipartBody.Part timePart = safePart("submitted_time", submittedTime);
            MultipartBody.Part earlyFuelPart = safePart("early_fuel_status", earlyFuelStatus);
            MultipartBody.Part cardStatusPart = safePart("card_swiped", cardswipedstatus);

            // ✅ IMPORTANT FIX
            MultipartBody.Part cardReasonPart =
                    MultipartBody.Part.createFormData("card_swiped_reason", cardnotswipedreasonId);

            // ✅ API Call
            Call<UploadPictureResponse> call = service.submit_data(
                    transactionPart,
                    vehiclePart,
                    pilotIdPart,
                    pilotNamePart,
                    statePart,
                    odoPart,
                    gpsPart,
                    timePart,
                    earlyFuelPart,
                    cardStatusPart,
                    cardReasonPart
            );

            call.enqueue(new Callback<UploadPictureResponse>() {
                @Override
                public void onResponse(Call<UploadPictureResponse> call, Response<UploadPictureResponse> response) {

                    Utils.hide_progress_bar();

                    if (response.isSuccessful() && response.body() != null) {

                        UploadPictureResponse saveResponse = response.body();

                        if ("success".equals(saveResponse.getStatus())) {

                            showSuccessDialog("Submitted Transaction Details Successfully");

                            deleteSavedImages1();
                            resetImageViews();
                            resetUIComponents();

                            isPreClusterMeterCaptured = false;
                            isNozzleSlipCaptured = false;
                            isPostClusterMeterCaptured = false;

                            resetUI();

                            sharedPref.setPushAmountSuccessful(false);
                            sharedPref.setConfirmButtonClicked(false);

                            Intent intent = new Intent(FueltopupActivity.this, TransactionActivity.class);
                            intent.putExtra("set_initial_values", true);
                            startActivity(intent);
                            finish();

                        } else {
                            showDialog(saveResponse.getMessage());
                        }

                    } else {
                        showDialog("Failed to submit transaction, please try again");
                    }
                }

                @Override
                public void onFailure(Call<UploadPictureResponse> call, Throwable t) {
                    Utils.hide_progress_bar();
                    Log.e("API Failure", t.getMessage(), t);
                    showDialog("Poor internet connection. Please try again.");
                }
            });
        }
    }

    private MultipartBody.Part safePart(String key, String value) {
        return MultipartBody.Part.createFormData(key, value != null ? value : "");
    }






    private void deletepreimage() {
        String transactionId = SharedPref.getCurrent_TxnID();
        File file1 = new File(getFilesDir(), "image1_" + transactionId + ".png");
        if (file1.exists()) {
            boolean deleted1 = file1.delete();  // Attempt to delete image1
            if (deleted1) {
                Log.d("ImageDelete", "Image1 deleted successfully.");
            } else {
                Log.e("ImageDelete", "Failed to delete Image1.");
            }
        }
    }

    private void deletenozzleimage() {
        String transactionId = SharedPref.getCurrent_TxnID();
        File file2 = new File(getFilesDir(), "image2_" + transactionId + ".png");
        if (file2.exists()) {
            boolean deleted2 = file2.delete();  // Attempt to delete image2
            if (deleted2) {
                Log.d("ImageDelete", "Image2 deleted successfully.");
            } else {
                Log.e("ImageDelete", "Failed to delete Image2.");
            }
        }


    }


    private void deletepostimage() {
        String transactionId = SharedPref.getCurrent_TxnID();
        File file3 = new File(getFilesDir(), "image3_" + transactionId + ".png");

        if (file3.exists()) {
            boolean deleted3 = file3.delete();  // Attempt to delete image3
            if (deleted3) {
                Log.d("ImageDelete", "Image3 deleted successfully.");
            } else {
                Log.e("ImageDelete", "Failed to delete Image3.");
            }
        }

    }


    private void deleteSavedImages() {
        File file1 = new File(getFilesDir(), "image1.png");
        File file2 = new File(getFilesDir(), "image2.png");
        File file3 = new File(getFilesDir(), "image3.png");

        if (file1.exists()) {
            file1.delete();
        }
        if (file2.exists()) {
            file2.delete();
        }
        if (file3.exists()) {
            file3.delete();
        }

    }

    private void resetImageCaptureUI() {
        // Reset image views and related states
        bp1 = null;
        bp2 = null;
        bp3 = null;

        picture1.setImageResource(R.drawable.cluster);
        picture1.setClickable(true);
        isPreClusterMeterCaptured = false;
        img_s_pre.setVisibility(View.GONE);
        remove_pre_clustermeter.setVisibility(View.GONE);

        picture2.setImageResource(R.drawable.fnozile);
        picture2.setClickable(true);
        img_snozzle.setVisibility(View.GONE);
        picture2.setEnabled(false);
        isNozzleSlipCaptured = false;
        // remove_nozzle_slip.setVisibility(View.GONE);

        picture3.setImageResource(R.drawable.cluster);
        img_s_post.setVisibility(View.GONE);
        picture3.setClickable(true);
        picture3.setEnabled(false);
        isPostClusterMeterCaptured = false;
        remove_post_clustermeter.setVisibility(View.GONE);

        // Reset other related UI elements if necessary
        ll_petrocardstatus.setVisibility(View.GONE);
        savePetrocardStatusVisibility(false);
    }



    private void deleteSavedImages1() {
        String transactionId = SharedPref.getCurrent_TxnID();
        File file1 = new File(getFilesDir(), "image1_" + transactionId + ".png");
        File file2 = new File(getFilesDir(), "image2_" + transactionId + ".png");
        File file3 = new File(getFilesDir(), "image3_" + transactionId + ".png");

        if (file1.exists()) {
            boolean deleted1 = file1.delete();  // Attempt to delete image1
            if (deleted1) {

                Log.d("ImageDelete", "Image1 deleted successfully.");
            } else {
                Log.e("ImageDelete", "Failed to delete Image1.");
            }
        }

        if (file2.exists()) {
            boolean deleted2 = file2.delete();  // Attempt to delete image2
            if (deleted2) {
                Log.d("ImageDelete", "Image2 deleted successfully.");
            } else {
                Log.e("ImageDelete", "Failed to delete Image2.");
            }
        }

        if (file3.exists()) {
            boolean deleted3 = file3.delete();  // Attempt to delete image3
            if (deleted3) {
                Log.d("ImageDelete", "Image3 deleted successfully.");
            } else {
                Log.e("ImageDelete", "Failed to delete Image3.");
            }
        }
    }



    private void resetImageViews() {
        if (picture1 != null) {
            picture1.setImageBitmap(null);
            picture1.setClickable(true);
            img_s_pre.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
        }

        if (picture2 != null) {
            picture2.setImageBitmap(null);
            picture2.setClickable(false);  // You can decide if it should be enabled or disabled
            img_snozzle.setVisibility(View.GONE);
            remove_nozzle_slip.setVisibility(View.GONE);
        }

        if (picture3 != null) {
            picture3.setImageBitmap(null);
            picture3.setClickable(false);
            img_s_post.setVisibility(View.GONE);
            remove_post_clustermeter.setVisibility(View.GONE);
        }

        // Reset other flags and fields as necessary
        isPreClusterMeterCaptured = false;
        isNozzleSlipCaptured = false;
        isPostClusterMeterCaptured = false;
    }






    private MultipartBody.Part prepareImagePart(String partName, File file) {

        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);

        return MultipartBody.Part.createFormData(partName, file.getName(), requestFile);
    }





    private boolean validateInputs() {
        if (!validateInternetConnection()) return false;
        if (!validateImageCaptures()) return false;
        if (!validateTankFullStatus()) return false;
        if (!validateConfirmButtonClick()) return false;
        if (!validateCardSwipeStatus()) return false;
        if (!validateOdometer()) return false;
        return true;
    }

    private boolean validateInternetConnection() {
        if (!Utils.hasConnection(ctx)) {
            showDialog("Please Check Internet Connection");
            return false;
        }
        return true;
    }

    private boolean validateImageCaptures() {
        if (!isPreClusterMeterCaptured) {
            showDialog("Please capture pre cluster meter");
            return false;
        }
        if (!isNozzleSlipCaptured) {
            showDialog("Please capture Nozzle slip");
            return false;
        }
        if (!isPostClusterMeterCaptured) {
            showDialog("Please capture post cluster meter");
            return false;
        }
        return true;
    }

    private boolean validateTankFullStatus() {
        if (!(rd_tybutton.isChecked() || rd_tnbutton.isChecked())) {
            showDialog("Please select tank full status");
            return false;
        }
        if (rd_tnbutton.isChecked() && tank_reason.getSelectedItem() == null) {
            showDialog("Please select a reason for tank not full");
            return false;
        }
        return true;
    }

    private boolean validateConfirmButtonClick() {
        if (!sharedPref.isConfirmButtonClicked()) {
            showDialog("Please click the confirm button");
            return false;
        }
        return true;
    }

    private boolean validateCardSwipeStatus() {
        if (!(rd_cybutton.isChecked() || rd_cnbutton.isChecked())) {
            showDialog("Please select card swipe status");
            return false;
        }
        if (rd_cnbutton.isChecked() && card_reason.getSelectedItem() == null) {
            showDialog("Please select a reason for card not swiped");
            return false;
        }
        return true;
    }
    private boolean validateOdometer() {
        String currentOdoStr = et_odo.getText().toString().trim();

        // Check if current odometer is empty
        if (TextUtils.isEmpty(currentOdoStr)) {
            showDialog("Please Enter Odometer");
            return false;
        }

        // Sanitize inputs
        currentOdoStr = currentOdoStr.replaceAll("[^\\d.]", "");
        String previousOdoStr = tv_podo.getText().toString().trim().replaceAll("[^\\d.]", "");

        Log.d("OdometerValidation", "Sanitized Current Odo: [" + currentOdoStr + "], Previous Odo: [" + previousOdoStr + "]");

        try {
            // Check if current odo is numeric
            if (!isNumeric(currentOdoStr)) {
                showDialog("Please enter a valid numeric value for current odometer.");
                return false;
            }

            double currentOdo = Double.parseDouble(currentOdoStr);

            // 🟢 Default previous odo to 0 if not numeric or empty
            double previousOdo = isNumeric(previousOdoStr) ? Double.parseDouble(previousOdoStr) : 0;

            // ✅ Skip all validations if previous odo is 0
            if (previousOdo == 0) {
                return true;
            }

            double maxOdoLimit = Double.parseDouble(sharedPref.getMaxODOLimit());
            double allowedMaxOdo = previousOdo + maxOdoLimit;

            if (currentOdo < previousOdo) {
                showDialog("Actual odometer should not be less than previous odometer.");
                return false;
            }

            if (currentOdo > allowedMaxOdo) {
                showDialog("Actual odometer should not exceed the allowed limit of (" + allowedMaxOdo + ").");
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
        return str != null && str.matches("\\d+(\\.\\d+)?");
    }





    private boolean validate() {
        // Existing validation for pictures
        if (!(isNozzleSlipCaptured)) {
            showDialog("Please capture Nozzle silp");
            return false;
        }

        // Existing validation for internet connection
        if (!Utils.hasConnection(ctx)) {
            showDialog("Please Check Internet Connection");
            return false;
        }

        // Validation for tank full scenario
        if (!(rd_tybutton.isChecked() || rd_tnbutton.isChecked())) {
            showDialog( "Please select tank full status");
            return false;
        } else {
            if (rd_tnbutton.isChecked() && tank_reason.getSelectedItem() == null) {
                showDialog("Please select a reason for tank not full");
                return false;
            }
        }

        // All validations passed
        return true;
    }


    // Reset UI components after submission
    private void resetUI() {
        // Reset radio buttons
        rd_tybutton.setChecked(false);
        rd_tnbutton.setChecked(false);
        rd_cybutton.setChecked(false);
        rd_cnbutton.setChecked(false);

        // Reset spinner selections
        tank_reason.setVisibility(View.GONE);
        card_reason.setEnabled(false);

        // Enable all radio buttons for next use
        rd_tybutton.setEnabled(true);
        rd_tnbutton.setEnabled(true);
        rd_cybutton.setEnabled(true);
        rd_cnbutton.setEnabled(true);

        // Clear any selected items in spinners
        tank_reason.setSelection(0);
        card_reason.setSelection(0);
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


    public boolean isInternetConnected() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }


    private void saveBitmapToFile(Bitmap bitmap, String fileName) {
        try {
            File file = new File(getFilesDir(), fileName);
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }





    private void savedpreimage() {

        // File file1 = new File(getFilesDir(), "image1.png");
        // File file2 = new File(getFilesDir(), "image2.png");
        // File file3 = new File(getFilesDir(), "image3.png");
        String transactionId = SharedPref.getCurrent_TxnID();
        File file1 = new File(getFilesDir(), "image1_" + transactionId + ".png");


        if (file1.exists()) {
            bp1 = BitmapFactory.decodeFile(file1.getAbsolutePath());
            if (picture1 != null) {
                picture1.setImageBitmap(bp1);
                picture1.setClickable(false);
                img_s_pre.setVisibility(View.VISIBLE);

            }
        }
    }



    private void savednozzleimage() {

        // File file1 = new File(getFilesDir(), "image1.png");
        // File file2 = new File(getFilesDir(), "image2.png");
        // File file3 = new File(getFilesDir(), "image3.png");
        String transactionId = SharedPref.getCurrent_TxnID();
        File file2 = new File(getFilesDir(), "image2_" + transactionId + ".png");



        if (file2.exists()) {
            bp2 = BitmapFactory.decodeFile(file2.getAbsolutePath());
            if (picture2 != null) {
                picture2.setImageBitmap(bp2);
                picture2.setClickable(false);
                img_snozzle.setVisibility(View.VISIBLE);
            }
        }
    }



    private void savedpostimage() {

        // File file1 = new File(getFilesDir(), "image1.png");
        // File file2 = new File(getFilesDir(), "image2.png");
        // File file3 = new File(getFilesDir(), "image3.png");
        String transactionId = SharedPref.getCurrent_TxnID();
        File file3 = new File(getFilesDir(), "image3_" + transactionId + ".png");

        if (file3.exists()) {
            bp3 = BitmapFactory.decodeFile(file3.getAbsolutePath());
            if (picture3 != null) {
                picture3.setImageBitmap(bp3);
                picture3.setClickable(false);
                img_s_post.setVisibility(View.VISIBLE);

            }
        }
    }









    private void showSuccessDialog(String message) {
        new AlertDialog.Builder(ctx)
                .setTitle("Success")
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> dialog.dismiss())
                .show();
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






    private void updateimage(Bitmap bitmap, String imageType, String statusCode) {
        if (bitmap == null) {
            Log.e("uploadImage", "Bitmap is null");
            return;
        }

        if (!isInternetConnected()) {
            showDialog("No internet connection. Please check your network and try again.");
            Log.e("uploadImage", "No internet connection.");
            return;
        }

        String transactionId = SharedPref.getCurrent_TxnID();
        String vehicleNo = SharedPref.getVehicle_no();
        String captureTime = getCurrentDateTime();
        String location = getLatitudeLongitude();
        String last_transaction_id = SharedPref.getLast_Transaction_id();

        String[] parts = location.split(", ");
        double latitude = 0.0;
        double longitude = 0.0;
        try {
            latitude = Double.parseDouble(parts[0].substring(parts[0].indexOf(":") + 2));
            longitude = Double.parseDouble(parts[1].substring(parts[1].indexOf(":") + 2));
        } catch (Exception e) {
            Log.e("uploadImage", "Failed to parse latitude and longitude", e);
            return;
        }

        File file = Utils.bitmapToFile(bitmap, "image.jpg", ctx, captureTime, latitude, longitude, transactionId);
        if (file == null) {
            Log.e("uploadImage", "File is null");
            return;
        }

        RequestBody reqFile = RequestBody.create(file, okhttp3.MediaType.parse("image/*"));
        MultipartBody.Part imageName = MultipartBody.Part.createFormData("image_name", file.getName(), reqFile);

        MultipartBody.Part transactionIdPart = MultipartBody.Part.createFormData("transaction_id", transactionId);
        MultipartBody.Part lasttransactionIdPart = MultipartBody.Part.createFormData("transaction_id", last_transaction_id);
        MultipartBody.Part vehicleNoPart = MultipartBody.Part.createFormData("vehicle_no", vehicleNo);
        MultipartBody.Part imageTypePart = MultipartBody.Part.createFormData("image_type", imageType);
        MultipartBody.Part latitudePart = MultipartBody.Part.createFormData("latitude", String.valueOf(latitude));
        MultipartBody.Part longitudePart = MultipartBody.Part.createFormData("longitude", String.valueOf(longitude));
        MultipartBody.Part captureTimePart = MultipartBody.Part.createFormData("capture_time", captureTime);
        MultipartBody.Part statusCodePart = MultipartBody.Part.createFormData("status_code", statusCode);

        Call<UploadImagesResponse> call = imageservice.uploadimages(
                transactionIdPart,
                vehicleNoPart,
                imageTypePart,
                imageName,
                latitudePart,
                longitudePart,
                captureTimePart,
                statusCodePart
                // lasttransactionIdPart
        );

        call.enqueue(new Callback<UploadImagesResponse>() {
            @Override
            public void onResponse(Call<UploadImagesResponse> call, Response<UploadImagesResponse> response) {
                if (response.isSuccessful()) {
                    UploadImagesResponse uploadImagesResponse = response.body();
                    if (uploadImagesResponse != null) {
                        handleupdatedResponse(uploadImagesResponse, imageType);
                    } else {
                        Log.e("uploadImage", "Response body is null");
                    }
                } else {
                    Log.e("uploadImage", "Response not successful: " + response.message());
                    showDialog("Failed to upload image: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<UploadImagesResponse> call, Throwable t) {
                Log.e("uploadImage", "Error: " + t.getMessage(), t);
                showDialog("The request was aborted due to a poor internet connection. Please try again.");

            }
        });
    }
    private void handleupdatedResponse(UploadImagesResponse response, String imageType) {
        String statusCode = response.getStatusCode();
        String message = response.getMessage();

        switch (imageType) {
            case "pre":
                if ("1000".equals(statusCode)) {
                    img_s_pre.setVisibility(View.GONE);
                    img_f_pre.setVisibility(View.GONE);
                    showDialog(message);
                    resetImageCaptureUI();
                    deleteSavedImages1();
                }
                else if ("106".equals(statusCode)) {
                    img_f_pre.setVisibility(View.VISIBLE);
                    img_s_pre.setVisibility(View.GONE);
                    showDialog(message);
                    resetImageCaptureUI();
                    deleteSavedImages1();
                    remove_pre_clustermeter.setVisibility(View.VISIBLE);
                    updateimage(null, imageType, STATUS_CODE_PRE_TRY_AGAIN);

                } else {
                    showDialog("Unknown status code: " + statusCode);
                }
                break;

            case "nozzle":
                if ("1000".equals(statusCode)) {
                    img_snozzle.setVisibility(View.GONE);
                    img_fnozzle.setVisibility(View.GONE);
                    showDialog("Bill slip image removed Successfully please capture again");
                } else if ("105".equals(statusCode)) {
                    img_fnozzle.setVisibility(View.VISIBLE);
                    img_snozzle.setVisibility(View.GONE);
                    showDialog(message);
                    resetNozzleSlipUI();
                    captureImage();
                    updateimage(null, imageType, STATUS_CODE_NOZZLE_TRY_AGAIN);


                } else {
                    showDialog("Unknown status code: " + statusCode);
                }
                break;
            case "post":
                if ("1000".equals(statusCode)) {
                    img_s_post.setVisibility(View.GONE);
                    img_f_post.setVisibility(View.GONE);
                    // btn_submit.setVisibility(View.VISIBLE);
                    showDialog("Post image removed Successfully please capture again");
                } else if ("105".equals(statusCode)) {
                    img_f_post.setVisibility(View.VISIBLE);
                    img_s_post.setVisibility(View.GONE);
                    showDialog(message);
                    resetPostClusterMeterUI();
                    captureImage();
                    updateimage(null, imageType, STATUS_CODE_POST_TRY_AGAIN);


                } else {
                    showDialog("Unknown status code: " + statusCode);
                }
                break;



            default:
                showDialog("Unknown image type: " + imageType);
                break;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();


        // Check for internet connection
        if (isInternetConnected()) {
            // Call the API to fetch cluster status if connected to the internet
            fetchClusterStatus(SharedPref.getCurrent_TxnID());
        } else {
            // Show a message to the user if there is no internet connection
            showDialog("No internet connection. Please check your network.");
        }



        SharedPreferences preferences = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("last_opened_activity", this.getClass().getName());
        editor.apply();
    }




    @Override
    public void onBackPressed() {
        finishAffinity();
    }

    private void pushamount(String statusCode) {
        // Validate inputs
        String txn_unique_id = SharedPref.getCurrent_TxnID();
        String vehicle_number = SharedPref.getVehicle_no();
        String last_transaction_id = SharedPref.getLast_Transaction_id();

        // Get the selected reason and handle null case
        MasterTankStatusResponse.Reason selectedTankReason = (MasterTankStatusResponse.Reason) tank_reason.getSelectedItem();
        String nofulltankreasonId = selectedTankReason != null ? String.valueOf(selectedTankReason.getId()) : null;

        if (txn_unique_id == null || txn_unique_id.isEmpty() || vehicle_number == null || vehicle_number.isEmpty()) {
            showDialog("Transaction ID or Vehicle Number is missing.");
            return;
        }

        // Ensure that tank reason is provided if tank is not full
        String tankstatus = rd_tybutton.isChecked() ? "1" : "0";
        if ("0".equals(tankstatus) && nofulltankreasonId == null) {
            showDialog("Please select a reason for not having a full tank.");
            return;
        }

        // Prepare request parts
        MultipartBody.Part txnPart = MultipartBody.Part.createFormData("txn_unique_id", txn_unique_id);
        MultipartBody.Part vehiclePart = MultipartBody.Part.createFormData("vehicle_number", vehicle_number);
        MultipartBody.Part statusPart = MultipartBody.Part.createFormData("status_code", statusCode);
        MultipartBody.Part tankFullPart = MultipartBody.Part.createFormData("tank_full_status", tankstatus);
        MultipartBody.Part tankReasonPart = nofulltankreasonId != null
                ? MultipartBody.Part.createFormData("reason", nofulltankreasonId)
                : null; // Add part only if a reason is available
        MultipartBody.Part lastTxnPart = MultipartBody.Part.createFormData("prev_iocl_tnx_id", last_transaction_id);

        // Make API call
        Call<PushedAmountResponse> call = service.pushamount(txnPart, vehiclePart, statusPart, tankFullPart, tankReasonPart, lastTxnPart);
        call.enqueue(new Callback<PushedAmountResponse>() {
            @Override
            public void onResponse(Call<PushedAmountResponse> call, Response<PushedAmountResponse> response) {
                Utils.hide_progress_bar();

                if (response.isSuccessful() && response.body() != null) {
                    PushedAmountResponse pushedAmountResponse = response.body();
                    isPushAmountSuccessful = true;
                    saveUIState();
                    // Handle the response based on status code
                    handleUpdatedResponse(pushedAmountResponse);
                } else {
                    logAndShowError(response);
                }
            }

            @Override
            public void onFailure(Call<PushedAmountResponse> call, Throwable t) {
                Utils.hide_progress_bar();
                Log.e("API Failure", t.getMessage(), t);
                showDialog("The request was aborted due to a poor internet connection. Please try again.");
                isPushAmountSuccessful = false;
                confirmfailure();
            }
        });
    }


    private void logAndShowError(Response<PushedAmountResponse> response) {
        try {
            Log.e("API Response", "Error Body: " + response.errorBody().string());
        } catch (IOException e) {
            e.printStackTrace();
        }
        showDialog("Failed, please contact administrator.");
        isPushAmountSuccessful = false;
        confirmfailure();
    }

    // Handle response codes
    private void handleUpdatedResponse(PushedAmountResponse body) {
        String statusCode = body.getStatusCode();
        String message = body.getMessage();

        switch (statusCode) {
            case "1000":
                showSuccessDialog(message);
                setUIToConfirmSuccessState();
                fetchClusterStatus(SharedPref.getCurrent_TxnID());

                // Persist success state in SharedPreferences
                sharedPref.setConfirmButtonClicked(true);
                sharedPref.setPushAmountSuccessful(true);
                picture3.setEnabled(true);
                picture3.setClickable(true);
                break;

            case "200":
            case "201":
                showDialog("Failed to credit amount to the petrol card, please try again.");
                confirmfailure();
                break;

            default:
                showDialog("Unknown status code: " + statusCode);
                confirmfailure();
                break;
        }
    }

    private void saveUIState() {
        sharedPref.setstring(SharedPref.PreferredString.KEY_BTN_CONFIRM_CLICKABLE, "yes");
        sharedPref.setstring(SharedPref.PreferredString.KEY_RD_TY_BUTTON_CLICKABLE, rd_tybutton.isChecked() ? "1" : "0");
        sharedPref.setstring(SharedPref.PreferredString.KEY_RD_TN_BUTTON_CLICKABLE, rd_tnbutton.isChecked() ? "1" : "0");
        //sharedPref.setstring(SharedPref.PreferredString.KEY_TANK_REASON_CLICKABLE, String.valueOf(tank_reason.getSelectedItem()));

        MasterTankStatusResponse.Reason selectedReason = (MasterTankStatusResponse.Reason) tank_reason.getSelectedItem();
        sharedPref.setstring(SharedPref.PreferredString.KEY_TANK_REASON_CLICKABLE, selectedReason != null ? selectedReason.toString() : "");
    }

    private void restoreUIState() {
        // Restore the selected reason
        String savedReason = sharedPref.getstring(SharedPref.PreferredString.KEY_TANK_REASON_CLICKABLE);
        if (savedReason != null && !savedReason.isEmpty()) {
            ArrayAdapter<MasterTankStatusResponse.Reason> adapter = (ArrayAdapter<MasterTankStatusResponse.Reason>) tank_reason.getAdapter();
            if (adapter != null) {
                for (int i = 0; i < adapter.getCount(); i++) {
                    MasterTankStatusResponse.Reason reason = adapter.getItem(i);
                    if (reason != null && reason.toString().equals(savedReason)) {
                        tank_reason.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    private void confirmfailure(){
        img_s_confirm.setVisibility(View.GONE);
        img_f_confirm.setVisibility(View.VISIBLE);
        btn_confirm.setClickable(true);
        btn_confirm.setEnabled(true);

        btn_confirm.setVisibility(View.VISIBLE);
        sharedPref.setPushAmountSuccessful(false);
        sharedPref.setConfirmButtonClicked(false);
        rd_tybutton.setClickable(false);
        rd_tnbutton.setClickable(false);
        tank_reason.setClickable(false);
        rd_tybutton.setEnabled(false);
        rd_tnbutton.setEnabled(false);
        tank_reason.setEnabled(false);

    }



    private void setUIToConfirmSuccessState() {
        btn_confirm.setClickable(false);
        btn_confirm.setEnabled(false);
        rd_tybutton.setClickable(false);
        rd_tnbutton.setClickable(false);
        remove_nozzle_slip.setVisibility(View.GONE);
        btn_confirm.setBackgroundResource(android.R.color.darker_gray);
        rd_tybutton.setEnabled(false);
        rd_tnbutton.setEnabled(false);
        tank_reason.setEnabled(false);
        img_s_confirm.setVisibility(View.VISIBLE);
        img_f_confirm.setVisibility(View.GONE);

    }


    private void setUITonotConfirmState() {
        //btn_confirm.setClickable(true);
        //btn_confirm.setEnabled(true);
        rd_tybutton.setClickable(true);
        rd_tnbutton.setClickable(true);
        remove_nozzle_slip.setVisibility(View.VISIBLE);
        // btn_confirm.setVisibility(View.VISIBLE);
        // btn_nconfirm.setVisibility(View.VISIBLE);
        rd_tybutton.setEnabled(true);
        rd_tnbutton.setEnabled(true);
        tank_reason.setEnabled(true);
        img_s_confirm.setVisibility(View.GONE);
        img_f_confirm.setVisibility(View.GONE);

    }
    private void tankfullstatus() {
        btn_confirm.setClickable(false);
        rd_tybutton.setClickable(false);
        rd_tnbutton.setClickable(false);
        tank_reason.setClickable(false);
        btn_confirm.setEnabled(false);
        rd_tybutton.setEnabled(false);
        rd_tnbutton.setEnabled(false);
        tank_reason.setEnabled(false);
        img_s_confirm.setVisibility(View.GONE);
        img_f_confirm.setVisibility(View.GONE);
    }

    private void resetUIComponents() {
        btn_confirm.setClickable(true);
        rd_tybutton.setClickable(true);
        rd_tnbutton.setClickable(true);
        tank_reason.setClickable(true);
        img_s_confirm.setVisibility(View.GONE);
        img_f_confirm.setVisibility(View.GONE);


        SharedPref sharedPref = SharedPref.getInstance(this);
        sharedPref.setstring(SharedPref.PreferredString.KEY_BTN_CONFIRM_CLICKABLE, "no");
        sharedPref.setstring(SharedPref.PreferredString.KEY_RD_TY_BUTTON_CLICKABLE, "0");
        sharedPref.setstring(SharedPref.PreferredString.KEY_RD_TN_BUTTON_CLICKABLE, "0");
        sharedPref.setstring(SharedPref.PreferredString.KEY_TANK_REASON_CLICKABLE, "");
    }

    private void fetchClusterStatus(String transactionId) {
        // Find the ProgressBar by ID
        ProgressBar progressBar = findViewById(R.id.progressBar);

        // Show ProgressBar when starting the API call
        progressBar.setVisibility(View.VISIBLE);

        // Make the API call
        Call<ImageResponse> call = service.imagedata(transactionId);
        call.enqueue(new Callback<ImageResponse>() {
            @Override
            public void onResponse(Call<ImageResponse> call, Response<ImageResponse> response) {
                // Hide ProgressBar when the response is received
                progressBar.setVisibility(View.GONE);

                // Check if the response was successful
                if (response.isSuccessful()) {
                    // Check if the response body is not null
                    if (response.body() != null) {
                        ImageResponse imageResponse = response.body();

                        // Check if the status is "success"
                        if ("success".equalsIgnoreCase(imageResponse.getStatus())) {
                            Image image = imageResponse.getData(); // Getting the single Image object

                            if (image != null) {
                                handleImageData(image); // Handle the data
                            } else {
                                Toast.makeText(getApplicationContext(), "No data found for this transaction.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                           // Toast.makeText(getApplicationContext(), "Failed: " + imageResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getApplicationContext(), "Empty response body", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Log the response code for debugging
                    Log.e("API Error", "Response Code: " + response.code());
                    //showDialog("Please fill the all details....");

                }
            }

            @Override
            public void onFailure(Call<ImageResponse> call, Throwable t) {
                // Hide ProgressBar on failure
                progressBar.setVisibility(View.GONE);
                // Log the error message for debugging
                Log.e("API Error", "Network Error: " + t.getMessage());
                showDialog("No internet connection. Please check your network and try again.");
            }
        });
    }


    private void handleImageData(Image image) {

        // Display PreImage status
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "No".equalsIgnoreCase(image.getNozzleImage())
                && "No".equalsIgnoreCase(image.getPostImage())&& "No".equals(image.getIs_TankFull_Status())
                && "No".equals(image.getAmountReferenceId())) {
            //img_s_pre.setVisibility(View.VISIBLE);
            img_f_pre.setVisibility(View.GONE);
            isPreClusterMeterCaptured=true;
            savedpreimage();
            remove_pre_clustermeter.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);


        }

        // Display NozzleImage status
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "Yes".equalsIgnoreCase(image.getNozzleImage())
                && "No".equals(image.getIs_TankFull_Status()) && "No".equals(image.getAmountReferenceId())
                &&"No".equalsIgnoreCase(image.getPostImage())) {
            //img_snozzle.setVisibility(View.VISIBLE);
            // img_s_pre.setVisibility(View.VISIBLE);
            img_fnozzle.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
            isPreClusterMeterCaptured = true;
            isNozzleSlipCaptured= true;
            savednozzleimage();
            setUITonotConfirmState();
            savedpreimage();
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);
            picture3.setClickable(false);
            picture3.setEnabled(false);
            isPushAmountSuccessful = false;
            sharedPref.setConfirmButtonClicked(false);
            sharedPref.setPushAmountSuccessful(false);


        }

        // Check for Is_TankFull_Status "Yes" with AmountReferenceId not null
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "Yes".equalsIgnoreCase(image.getNozzleImage())
                && "Yes".equals(image.getIs_TankFull_Status()) && "No".equals(image.getAmountReferenceId())
                &&"No".equalsIgnoreCase(image.getPostImage())) {
            // img_snozzle.setVisibility(View.VISIBLE);
            //img_s_pre.setVisibility(View.VISIBLE);
            img_fnozzle.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
            isPreClusterMeterCaptured = true;
            isNozzleSlipCaptured= true;
            setUITonotConfirmState();
            savednozzleimage();
            savedpreimage();
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);
            remove_nozzle_slip.setVisibility(View.GONE);
            picture3.setClickable(false);
            picture3.setEnabled(false);
            isPushAmountSuccessful = false;
            sharedPref.setConfirmButtonClicked(false);
            sharedPref.setPushAmountSuccessful(false);
            remove_nozzle_slip.setVisibility(View.VISIBLE);

        }







        // Check for Is_TankFull_Status "Yes" with AmountReferenceId not null
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "Yes".equalsIgnoreCase(image.getNozzleImage())
                && "Yes".equals(image.getIs_TankFull_Status()) && "Yes".equals(image.getAmountReferenceId())
                &&"No".equalsIgnoreCase(image.getPostImage())) {
            // img_snozzle.setVisibility(View.VISIBLE);
            //img_s_pre.setVisibility(View.VISIBLE);
            img_fnozzle.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
            isPreClusterMeterCaptured = true;
            isNozzleSlipCaptured= true;
            picture3.setClickable(true);
            picture3.setEnabled(true);
            setUIToConfirmSuccessState();
            savednozzleimage();
            savedpreimage();
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);
            isPushAmountSuccessful = true;
            remove_nozzle_slip.setVisibility(View.GONE);
            sharedPref.setConfirmButtonClicked(true);
            sharedPref.setPushAmountSuccessful(true);
            restoreUIState();

            if(sharedPref.getstring(SharedPref.PreferredString.KEY_BTN_CONFIRM_CLICKABLE).equalsIgnoreCase("yes")){
                btn_confirm.setEnabled(false);
                img_s_confirm.setVisibility(View.VISIBLE);
                btn_confirm.setBackgroundResource(android.R.color.darker_gray);
                rd_tybutton.setEnabled(false);
                rd_tnbutton.setEnabled(false);
            } else {
                btn_confirm.setClickable(true);
            }
            if(sharedPref.getstring(SharedPref.PreferredString.KEY_RD_TY_BUTTON_CLICKABLE).equalsIgnoreCase("1")){
                rd_tybutton.setChecked(true);

            }else {
                rd_tybutton.setClickable(true);
            }
            if(sharedPref.getstring(SharedPref.PreferredString.KEY_RD_TN_BUTTON_CLICKABLE).equalsIgnoreCase("1")){
                rd_tnbutton.setChecked(true);
                tank_reason.setVisibility(View.VISIBLE);
                tank_reason.setEnabled(false);
            }else {
                rd_tnbutton.setClickable(true);
                tank_reason.setClickable(true);
                tank_reason.setVisibility(View.GONE);
            }

        }



        // Display PostImage status
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "Yes".equalsIgnoreCase(image.getNozzleImage())
                && "Yes".equals(image.getIs_TankFull_Status()) && "Yes".equals(image.getAmountReferenceId())
                && "Yes".equalsIgnoreCase(image.getPostImage())) {
            //img_s_post.setVisibility(View.VISIBLE);
            img_f_post.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
            remove_nozzle_slip.setVisibility(View.GONE);
            remove_post_clustermeter.setVisibility(View.VISIBLE);

            //img_s_pre.setVisibility(View.VISIBLE);
            //img_snozzle.setVisibility(View.VISIBLE);
            img_s_pre.setVisibility(View.VISIBLE);
            isPreClusterMeterCaptured = true;
            isNozzleSlipCaptured= true;
            isPostClusterMeterCaptured = true;
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.VISIBLE);
            setUIToConfirmSuccessState();
            savednozzleimage();
            savedpreimage();
            savedpostimage();
            // Persist success state in SharedPreferences
            isPushAmountSuccessful = true;
            sharedPref.setConfirmButtonClicked(true);
            sharedPref.setPushAmountSuccessful(true);
            restoreUIState();

            if(sharedPref.getstring(SharedPref.PreferredString.KEY_BTN_CONFIRM_CLICKABLE).equalsIgnoreCase("yes")){
                btn_confirm.setEnabled(false);
                img_s_confirm.setVisibility(View.VISIBLE);
                btn_confirm.setBackgroundResource(android.R.color.darker_gray);
                rd_tybutton.setEnabled(false);
                rd_tnbutton.setEnabled(false);
            } else {
                btn_confirm.setClickable(true);
            }
            if(sharedPref.getstring(SharedPref.PreferredString.KEY_RD_TY_BUTTON_CLICKABLE).equalsIgnoreCase("1")){
                rd_tybutton.setChecked(true);

            }else {
                rd_tybutton.setClickable(true);
            }
            if(sharedPref.getstring(SharedPref.PreferredString.KEY_RD_TN_BUTTON_CLICKABLE).equalsIgnoreCase("1")){
                rd_tnbutton.setChecked(true);
                tank_reason.setVisibility(View.VISIBLE);
                tank_reason.setEnabled(false);
            }else {
                rd_tnbutton.setClickable(true);
                tank_reason.setClickable(true);
                tank_reason.setVisibility(View.GONE);
            }

        }
        // Check for Is_TankFull_Status "Yes" with AmountReferenceId not null
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "Yes".equalsIgnoreCase(image.getNozzleImage())
                && "Yes".equals(image.getIs_TankFull_Status()) && "No".equals(image.getAmountReferenceId())
                &&"Yes".equalsIgnoreCase(image.getPostImage())) {
            // img_snozzle.setVisibility(View.VISIBLE);
            //img_s_pre.setVisibility(View.VISIBLE);
            img_fnozzle.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
            isPreClusterMeterCaptured = true;
            isNozzleSlipCaptured= true;
            isPostClusterMeterCaptured = true;
            btn_submit.setVisibility(View.VISIBLE);
            setUITonotConfirmState();
            savednozzleimage();
            savedpreimage();
            savedpostimage();
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);
            remove_nozzle_slip.setVisibility(View.GONE);
            isPushAmountSuccessful = false;
            sharedPref.setConfirmButtonClicked(false);
            sharedPref.setPushAmountSuccessful(false);
            remove_nozzle_slip.setVisibility(View.VISIBLE);

        }



        // Check for Is_TankFull_Status "Yes" with AmountReferenceId not null
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "Yes".equalsIgnoreCase(image.getNozzleImage())
                && "No".equals(image.getIs_TankFull_Status()) && "Yes".equals(image.getAmountReferenceId())
                &&"Yes".equalsIgnoreCase(image.getPostImage())) {
            // img_snozzle.setVisibility(View.VISIBLE);
            //img_s_pre.setVisibility(View.VISIBLE);
            img_fnozzle.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
            isPreClusterMeterCaptured = true;
            isNozzleSlipCaptured= true;
            setUITonotConfirmState();
            btn_submit.setVisibility(View.VISIBLE);
            savednozzleimage();
            savedpreimage();
            savedpostimage();
            isPostClusterMeterCaptured = true;
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);
            remove_nozzle_slip.setVisibility(View.GONE);
            isPushAmountSuccessful = true;
            sharedPref.setConfirmButtonClicked(true);
            sharedPref.setPushAmountSuccessful(true);
            remove_nozzle_slip.setVisibility(View.VISIBLE);


        }


        // Check for Is_TankFull_Status "Yes" with AmountReferenceId not null
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "Yes".equalsIgnoreCase(image.getNozzleImage())
                && "No".equals(image.getIs_TankFull_Status()) && "Yes".equals(image.getAmountReferenceId())
                &&"No".equalsIgnoreCase(image.getPostImage())) {
            // img_snozzle.setVisibility(View.VISIBLE);
            //img_s_pre.setVisibility(View.VISIBLE);
            img_fnozzle.setVisibility(View.GONE);
            remove_pre_clustermeter.setVisibility(View.GONE);
            isPreClusterMeterCaptured = true;
            isNozzleSlipCaptured= true;
            setUITonotConfirmState();
            savednozzleimage();
            savedpreimage();
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);
            remove_nozzle_slip.setVisibility(View.GONE);
            picture3.setClickable(false);
            picture3.setEnabled(false);
            isPushAmountSuccessful = false;
            sharedPref.setConfirmButtonClicked(false);
            sharedPref.setPushAmountSuccessful(false);
            remove_nozzle_slip.setVisibility(View.VISIBLE);

        }



        // Check for Is_TankFull_Status "Yes" with AmountReferenceId not null
        if ("Yes".equalsIgnoreCase(image.getPreImage()) && "No".equalsIgnoreCase(image.getNozzleImage())
                && "No".equals(image.getIs_TankFull_Status()) && "Yes".equals(image.getAmountReferenceId())
                &&"No".equalsIgnoreCase(image.getPostImage())) {
            img_f_pre.setVisibility(View.GONE);
            isPreClusterMeterCaptured=true;
            savedpreimage();
            remove_pre_clustermeter.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.GONE);
            btn_submit.setVisibility(View.GONE);
        }















    }






    @Override
    protected void onStart() {
        super.onStart();
        // Check for internet connection
        if (isInternetConnected()) {
            // Call the API to fetch cluster status if connected to the internet
            fetchClusterStatus(SharedPref.getCurrent_TxnID());
        } else {
            // Show a message to the user if there is no internet connection
            showDialog("No internet connection. Please check your network.");
        }
    }

}























