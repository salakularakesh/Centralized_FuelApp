package com.ghs.fueltopup.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;

import java.io.ByteArrayOutputStream;

public class SharedPref {

    Context ctx;
    private static SharedPref instance;
    public static SharedPreferences sharedpreferences;
    public static SharedPreferences.Editor editor;
    public class PreferredString{

        public static final String KEY_BTN_CONFIRM_CLICKABLE = "btn_confirm_clickable";
        public static final String KEY_RD_TY_BUTTON_CLICKABLE = "rd_ty_button_clickable";
        public static final String KEY_RD_TN_BUTTON_CLICKABLE = "rd_tn_button_clickable";
        public static final String KEY_TANK_REASON_CLICKABLE = "tank_reason_clickable";
        public static final String KEY_IMG_S_CONFIRM_VISIBLE = "img_s_confirm_visible";
        public static final String KEY_IMG_F_CONFIRM_VISIBLE = "img_f_confirm_visible";
        public static final String KEY_SELECTED_TANK_REASON = "selected_tank_reason";
        public static final String KEY_REASON_CONFIRMED = "reason_confirmed";

    }
    public static String Register = "Register";
    public static String Otp_Service = "otpservice";
    private static final String KEY_OTP_SENT = "otp_sent";
    public static String Otp_SMS = "otpsms";
    public static String Device_id  = "device_id";
    public static String refreshtime = "refreshtime";
    public static String LastRefreshTime = "last_refreshtime";
    public static String Current_TxnID = "currentTxnID";
    public static String Push_TxnID = "Push_TxnID";
    public static String Est_Gps_Kms = "Est_Gps_Kms";
    public static String Est_Elg_Amount = "Est_Elg_Amount";
    public static String Est_fuel_Consumed = "Est_fuel_Consumed";
    public static String Est_fuel_Level = "Est_fuel_Level";
    public static String Avl_fuel_Level = "Avl_fuel_Level";
    public static String Last_transaction_date = "last_transaction_created_date";
    public static String Tnx_Created_date = "tnx_Created_date";
    public static String Last_gps_sync_time = "last_gps_sync_time";
    public static String Last_Transaction_id = "last_transaction_id";
    public static String Emri_Transaction_id = "emri_transaction_id";
    public static String Last_Tnx_Kmpl = "Last_Tnx_Kmpl";
    public static String Last_Fuel_Qty = "Last_Fuel_Qty";
    public static String Early_fuel_req_status = "early_fuel_req_status";
    public static String Early_fuel_status = "early_fuel_status";
    public static String Early_fuel_appr_amount = "early_fuel_appr_amount";
    public static String Amount_swiped = "amount_swiped";
    public static String Is_new_tnx = "is_new_tnx";
    public static String Is_kmpl_calc = "is_kmpl_calc";
    public static String Above_limit = "above_limit";
    public static String Between_limit = "between_limit";
    public static String Lower_limit = "lower_limit";
    public static String State = "state";
    public static String Cardlimit = "cardlimit";
    public static String Swiped_at = "swiped_at";
    public static String State_Id = "state_id";
    public static String Version = "version";
    public static String Loginstatus = "Loginstatus";
    public static String LoggedInUser = "userId";
    public static String odo_number = "odo_number";
    public static String Last_odoMeter = "last_odoMeter";
    public static String presentOdometer = "presentOdometer";
    public static String cug_number = "cug_number";
    public static String Early_fuel_odometer = "early_fuel_odometer";
    public static String Gps_km_last_sync_on = "gps_km_last_sync_on";
    public static String otp = "otp";
    public static String Actual_vehicle = "actual_vehicle";
    public static String Actual_account_id = "actual_account_id";
    public static String Is_Ready_Nxt_Tnx = "Is_Ready_Nxt_Tnx";
    public static String Amount_Push_code = "Amount_Push_code";
    public static String Final_Elg_Amount = "Final_Elg_Amount";
    public static String Prev_Tnx_Amount = "Prev_Tnx_Amount";
    public static String Prev_Tnx_ID = "_Prev_Tnx_ID";
    public static String StatusCode = "StatusCode";
    public static String BreakdownId = "breakdownId";
    public static String RegularVehicle = "regularVehicle";
    public static String MaxODOLimit = "maxODOLimit";


    public static String Backup_vehicle = "backup_vehicle";
    public static String Vehicle_number = "vehicle_number";
    public static String Vehicle_no = "Vehicle_no";
    public static String State_account_id = "state_account_id";

    public static String PLoginName = "pname";
    public static String PLoginId = "pid";
    public static String EXPECTED_BACKUP_VEHICLE = "expected_backup_vehicle";
    public static String BACKUP_SERVICE_CALLED = "backupServiceCalled";
    private static final String KEY_LANGUAGE = "language";
    private static final String Previous_odoMeter = "previous_odometer";
    private static final String REFRESH_TIME_KEY = "refresh_time";
    private static final String PREFS_NAME = "FuelTopupPrefs";
    private static final String KEY_IS_NOT_COMPLETED = "isNotCompleted";
    private static final String IMAGE_PATH_KEY = "image_path_key";
    private static final String IMAGE_PRE_CLUSTER = "pre_cluster_image";
    private static final String IMAGE_NOZZLE_SLIP = "nozzle_slip_image";
    private static final String IMAGE_POST_CLUSTER = "post_cluster_image";
    private static final String PERMISSIONS_GRANTED = "permissions_granted";
    private static final String KEY_REASONS = "reasons";
    private static final String KEY_CARDREASONS = "card_reasons";


    private static final String KEY_SUBMISSION_STATUS = "submission_status";
    private static final String PREF_NAME = "MyPref";
    //private static final String KEY_CONFIRM_BUTTON_CLICKED = "ConfirmButtonClicked";
    private static final String KEY_SENT_CUG_NUMBER = "sent_cug_number";
    private static final String KEY_CONFIRM_BUTTON_CLICKED = "CONFIRM_BUTTON_CLICKED";
    private static final String KEY_PUSH_AMOUNT_SUCCESSFUL = "PUSH_AMOUNT_SUCCESSFUL";


















    @SuppressLint("CommitPrefEdits")
    public SharedPref(Context ctx) {
        this.ctx = ctx;
        sharedpreferences = ctx.getSharedPreferences("fuel_topup", Context.MODE_PRIVATE);
        editor = sharedpreferences.edit();
    }


    // Method to get a string value from SharedPreferences with a default value
    public String getString(String key, String defaultValue) {
        return sharedpreferences.getString(key, defaultValue);
    }


    // Method to save a string value to SharedPreferences
    public void putString(String key, String value) {
        editor.putString(key, value);
        editor.apply();
    }





    public static boolean getPermissionsGranted() {
        return sharedpreferences.getBoolean(PERMISSIONS_GRANTED, false);
    }

    public static void setPermissionsGranted(boolean granted) {
        editor.putBoolean(PERMISSIONS_GRANTED, granted);
        editor.commit();
    }

    public static synchronized SharedPref getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPref(context.getApplicationContext());
        }
        return instance;
    }





    public static String getCug_number() {
        return sharedpreferences.getString(cug_number, "");
    }

    public static void setCug_number(String value) {
        editor.putString(cug_number, value);
        editor.commit();
    }

    public static String getstring(String key) {
        return sharedpreferences.getString(key, "");
    }

    public static void setstring(String key,String value) {
        editor = sharedpreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    public static String getState_Id() {
        return sharedpreferences.getString(State_Id, "");
    }

    public static void setState_Id(String value) {
        editor.putString(State_Id, value);
        editor.commit();
    }




    public static String getDevice_id() {
        return sharedpreferences.getString(Device_id, "");
    }

    public static void setDevice_id(String value) {
        editor.putString(Device_id, value);
        editor.commit();
    }

    public static void setRegister(boolean value) {
        editor.putBoolean(Register, value);
        editor.commit();
    }

    public static boolean getRegister() {
        return sharedpreferences.getBoolean(Register, false);
    }

    public static void setLoginStatus(boolean value) {
        editor.putBoolean(Loginstatus, value);
        editor.commit();
    }

    public static boolean getLoginStatus() {
        return sharedpreferences.getBoolean(Loginstatus, false);
    }

    public static String getLoggedInUser() {
        return sharedpreferences.getString(LoggedInUser,"");
    }

    public static void setLoggedInUser(String loggedInUser) {
        editor.putString(LoggedInUser,loggedInUser);
        editor.commit();
    }

    public static String getOtp_Service() {
        return sharedpreferences.getString(Otp_Service, "");
    }

    public static void setOtp_Service(String value) {
        editor.putString(Otp_Service, value);
        editor.commit();
    }

    public static String getOtp_SMS() {
        return sharedpreferences.getString(Otp_SMS, "");
    }

    public static void setOtp_SMS(String value) {
        editor.putString(Otp_SMS, value);
        editor.commit();
    }


  /*  public static void setOtp_Service(String value) {
        editor.putString(Otp_Service, value);
        editor.commit();
        Log.e("OTP Save", "Saved OTP: " + value); // Add this line to log the OTP value
    }

    public static void setOtp_SMS(String value) {
        editor.putString(Otp_SMS, value);
        editor.commit();
        Log.e("OTP Save", "Received OTP: " + value); // Log the received OTP
    }

    public static String getOtp_Service() {
        String otpService = sharedpreferences.getString(Otp_Service, "");
        Log.e("OTP Retrieve", "Saved OTP: " + otpService); // Log the retrieved OTP value
        return otpService;
    }

    public static String getOtp_SMS() {
        String otpSMS = sharedpreferences.getString(Otp_SMS, "");
        Log.e("OTP Retrieve", "Received OTP: " + otpSMS); // Log the retrieved OTP value
        return otpSMS;
    }*/




    public static void setOtpSent(boolean sent) {
        editor.putBoolean("otp_sent", sent);
        editor.commit();
    }

    public static boolean isOtpSent() {
        return sharedpreferences.getBoolean("otp_sent", false);
    }


    public void setOtpVerified(boolean verified) {
        editor.putBoolean("OTP_VERIFIED", verified);
        editor.commit();
    }

    public boolean isOtpVerified() {
        return sharedpreferences.getBoolean("OTP_VERIFIED", false);
    }

    public static String getRefreshtime() {
        return sharedpreferences.getString(refreshtime, "Not Available");
    }

    public static void setRefreshtime(String value) {
        editor.putString(refreshtime, value);
        editor.commit();
    }

    public String getRefreshTime() {
        return sharedpreferences.getString(REFRESH_TIME_KEY, "Not Available");
    }

    public void setRefreshTime(String value) {
        editor.putString(REFRESH_TIME_KEY, value);
        editor.apply(); // Asynchronous commit
    }


    public static void setLastRefreshTime(String value) {
        editor.putString(LastRefreshTime, value);
        editor.commit();
    }

    public static String getLastRefreshTime() {
        return sharedpreferences.getString(LastRefreshTime, "Not Available");
    }

    public static void setCurrent_TxnID(String value) {
        editor.putString(Current_TxnID, value);
        editor.commit();
    }

    public static String getCurrent_TxnID() {
        return sharedpreferences.getString(Current_TxnID, "0.0");
    }

    public static void setPush_TxnID(String value) {
        editor.putString(Push_TxnID, value);
        editor.commit();
    }

    public static String getPush_TxnID() {
        return sharedpreferences.getString(Push_TxnID, "0.0");
    }

    public static void setPrevious_odoMeter(String value) {
        editor.putString(Previous_odoMeter, value);
        editor.commit();
    }

    public static String getPrevious_odoMeter() {
        return sharedpreferences.getString(Previous_odoMeter, "0");
    }

    public static void setEst_Gps_Kms(String value) {
        editor.putString(Est_Gps_Kms, value);
        editor.commit();
    }

    public static String getEst_Gps_Kms() {
        return sharedpreferences.getString(Est_Gps_Kms, "");
    }

    public static void setEst_Elg_Amount(String value) {
        editor.putString(Est_Elg_Amount, value);
        editor.commit();
    }

    public static String getEst_Elg_Amount() {
        return sharedpreferences.getString(Est_Elg_Amount, "");
    }


    public static void setEst_fuel_Consumed(String value) {
        editor.putString(Est_fuel_Consumed, value);
        editor.commit();
    }

    public static String getEst_fuel_Consumed() {
        return sharedpreferences.getString(Est_fuel_Consumed, "");
    }

    public static void setEst_fuel_Level(String value) {
        editor.putString(Est_fuel_Level, value);
        editor.commit();
    }

    public static String getEst_fuel_Level() {
        return sharedpreferences.getString(Est_fuel_Level, "");
    }

    public static void setAvl_fuel_Level(String value) {
        editor.putString(Avl_fuel_Level, value);
        editor.commit();
    }

    public static String getAvl_fuel_Level() {
        return sharedpreferences.getString(Avl_fuel_Level, "");
    }
    public static void setLast_transaction_date(String value) {
        editor.putString(Last_transaction_date, value);
        editor.commit();
    }

    public static String getLast_transaction_date() {
        return sharedpreferences.getString(Last_transaction_date, "");
    }

    public static void setTnx_Created_date(String value) {
        editor.putString(Tnx_Created_date, value);
        editor.commit();
    }

    public static String getTnx_Created_date() {
        return sharedpreferences.getString(Tnx_Created_date, "");
    }


    public static void setOdo_number(String value) {
        editor.putString(odo_number, value);
        editor.commit();
    }

    public static String getOdo_number() {
        return sharedpreferences.getString(odo_number, "");
    }


    public static void setLast_gps_sync_time(String value) {
        editor.putString(Last_gps_sync_time, value);
        editor.commit();
    }

    public static String getLast_gps_sync_time() {
        return sharedpreferences.getString(Last_gps_sync_time, "");
    }

    public static void setLast_Transaction_id(String value) {
        editor.putString(Last_Transaction_id, value);
        editor.commit();
    }

    public static String getLast_Transaction_id() {
        return sharedpreferences.getString(Last_Transaction_id, "");
    }


    public static void setLast_Tnx_Kmpl(String value) {
        editor.putString(Last_Tnx_Kmpl, value);
        editor.commit();
    }

    public static String getLast_Tnx_Kmpl() {
        return sharedpreferences.getString(Last_Tnx_Kmpl, "");
    }

    public static void setLast_Fuel_Qty(String value) {
        editor.putString(Last_Fuel_Qty, value);
        editor.commit();
    }

    public static String getLast_Fuel_Qty() {
        return sharedpreferences.getString(Last_Fuel_Qty, "");
    }

    public static void setIs_kmpl_calc(String value) {
        editor.putString(Is_kmpl_calc, value);
        editor.commit();
    }

    public static String getIs_kmpl_calc() {
        return sharedpreferences.getString(Is_kmpl_calc, "");
    }


    public static void setAbove_limit(String value) {
        editor.putString(Above_limit, value);
        editor.commit();
    }

    public static String getAbove_limit() {
        return sharedpreferences.getString(Above_limit, "");
    }



    public static void setBetween_limit(String value) {
        editor.putString(Between_limit, value);
        editor.commit();
    }

    public static String getBetween_limit() {
        return sharedpreferences.getString(Between_limit, "");
    }

    public static void setLower_limit(String value) {
        editor.putString(Lower_limit, value);
        editor.commit();
    }

    public static String getLower_limit() {
        return sharedpreferences.getString(Lower_limit, "");
    }

    public static void setState(String value) {
        editor.putString(State, value);
        editor.commit();
    }

    public static String getState() {
        return sharedpreferences.getString(State, "");
    }

    public static void setCardlimit(String value) {
        editor.putString(Cardlimit, value);
        editor.commit();
    }

    public static String getCardlimit() {
        return sharedpreferences.getString(Cardlimit, "");
    }

    public static void setEarly_fuel_req_status(String value) {
        editor.putString(Early_fuel_req_status, value);
        editor.commit();
    }

    public static String getEarly_fuel_req_status() {
        return sharedpreferences.getString(Early_fuel_req_status, "");
    }

    public static void setEarly_fuel_status(String value) {
        editor.putString(Early_fuel_status, value);
        editor.commit();
    }

    public static String getEarly_fuel_status() {
        return sharedpreferences.getString(Early_fuel_status, "");
    }

    public static void setEarly_fuel_appr_amount(String value) {
        editor.putString(Early_fuel_appr_amount, value);
        editor.commit();
    }

    public static String getEarly_fuel_appr_amount() {
        return sharedpreferences.getString(Early_fuel_appr_amount, "");
    }


    public static void setGps_km_last_sync_on(String value) {
        editor.putString(Gps_km_last_sync_on, value);
        editor.commit();
    }

    public static String getGps_km_last_sync_on() {
        return sharedpreferences.getString(Gps_km_last_sync_on, "");
    }


    public static void setEmri_Transaction_id(String value) {
        editor.putString(Emri_Transaction_id, value);
        editor.commit();
    }

    public static String getEmri_Transaction_id() {
        return sharedpreferences.getString(Emri_Transaction_id, "");
    }



    public static void setIs_new_tnx(String value) {
        editor.putString(Is_new_tnx, value);
        editor.commit();
    }

    public static String getIs_new_tnx() {
        return sharedpreferences.getString(Is_new_tnx, "");
    }

    public static void setAmount_swiped(String value) {
        editor.putString(Amount_swiped, value);
        editor.commit();
    }

    public static String getAmount_swiped() {
        return sharedpreferences.getString(Amount_swiped, "");
    }

    public static void setSwiped_at(String value) {
        editor.putString(Swiped_at, value);
        editor.commit();
    }



    public static String getSwiped_at() {
        return sharedpreferences.getString(Swiped_at, "");
    }
    public static String getLast_odoMeter() {
        return sharedpreferences.getString(Last_odoMeter, "0");
    }

    public static void setLast_odoMeter(String value) {
        editor.putString(Last_odoMeter, value);
        editor.commit();
    }

    public static String getEarly_fuel_odometer() {
        return sharedpreferences.getString(Early_fuel_odometer, "0");
    }

    public static void setEarly_fuel_odometer(String value) {
        editor.putString(Early_fuel_odometer, value);
        editor.commit();
    }


    public static String getOtp() {
        return sharedpreferences.getString(otp, "");
    }
    public static void setOtp(String value) {
        editor.putString(otp, value);
        editor.commit();
    }

    public static String getVersion() {
        return sharedpreferences.getString(Version, "");
    }

    public static void setVersion(String value) {
        editor.putString(Version, value);
        editor.commit();
    }

    public static String getActual_vehicle() {
        return sharedpreferences.getString(Actual_vehicle, "");
    }

    public static void setActual_vehicle(String value) {
        editor.putString(Actual_vehicle, value);
        editor.commit();
    }


    public static String getActual_account_id() {
        return sharedpreferences.getString(Actual_account_id, "");
    }

    public static void setActual_account_id(String value) {
        editor.putString(Actual_account_id, value);
        editor.commit();
    }

    public static String getIs_Ready_Nxt_Tnx() {
        return sharedpreferences.getString(Is_Ready_Nxt_Tnx, "");
    }

    public static void setIs_Ready_Nxt_Tnx(String value) {
        editor.putString(Is_Ready_Nxt_Tnx, value);
        editor.commit();
    }

    public static String getAmount_Push_code() {
        return sharedpreferences.getString(Amount_Push_code, "");
    }

    public static void setAmount_Push_code(String value) {
        editor.putString(Amount_Push_code, value);
        editor.commit();
    }
    public static String getFinal_Elg_Amount() {
        return sharedpreferences.getString(Final_Elg_Amount, "");
    }

    public static void setFinal_Elg_Amount(String value) {
        editor.putString(Final_Elg_Amount, value);
        editor.commit();
    }

    public static String getPrev_Tnx_Amount() {
        return sharedpreferences.getString(Prev_Tnx_Amount, "");
    }

    public static void setPrev_Tnx_Amount(String value) {
        editor.putString(Prev_Tnx_Amount, value);
        editor.commit();
    }

    public static String getPrev_Tnx_ID() {
        return sharedpreferences.getString(Prev_Tnx_ID, "");
    }

    public static void setPrev_Tnx_ID(String value) {
        editor.putString(Prev_Tnx_ID, value);
        editor.commit();
    }


    public static String getStatusCode() {
        return sharedpreferences.getString(StatusCode, "");
    }

    public static void setStatusCode(String value) {
        editor.putString(StatusCode, value);
        editor.commit();
    }



    public static String getBreakdownId() {
        return sharedpreferences.getString(BreakdownId, "");
    }

    public static void setBreakdownId(String value) {
        editor.putString(BreakdownId, value);
        editor.commit();
    }

    public static String getRegularVehicle() {
        return sharedpreferences.getString(RegularVehicle, "");
    }

    public static void setRegularVehicle(String value) {
        editor.putString(RegularVehicle, value);
        editor.commit();
    }


    public static String getMaxODOLimit() {
        return sharedpreferences.getString(MaxODOLimit, "");
    }

    public static void setMaxODOLimit(String value) {
        editor.putString(MaxODOLimit, value);
        editor.commit();
    }




    public static String getBackup_vehicle() {
        return sharedpreferences.getString(Backup_vehicle, "");
    }

    public static void setBackup_vehicle(String value) {
        editor.putString(Backup_vehicle, value);
        editor.commit();
    }



    public static String getVehicle_number() {
        return sharedpreferences.getString(Vehicle_number, "");
    }

    public static void setVehicle_number(String value) {
        editor.putString(Vehicle_number, value);
        editor.commit();
    }

    public static String getVehicle_no() {
        return sharedpreferences.getString(Vehicle_no, "");
    }

    public static void setVehicle_no(String value) {
        editor.putString(Vehicle_no, value);
        editor.commit();
    }

    public static String getState_account_id() {
        return sharedpreferences.getString(State_account_id, "");
    }

    public static void setState_account_id(String value) {
        editor.putString(State_account_id, value);
        editor.commit();
    }





    public static String getPLoginId() {
        return sharedpreferences.getString(PLoginId, "");
    }

    public static void setPLoginId(String value) {
        editor.putString(PLoginId, value);
        editor.commit();
    }


    public static String getPLoginName() {
        return sharedpreferences.getString(PLoginName, "");
    }

    public static void setPLoginName(String value) {
        editor.putString(PLoginName, value);
        editor.commit();
    }

    public static void setExpectedBackupVehicle(String expectedBackupVehicle) {
        editor.putString(EXPECTED_BACKUP_VEHICLE, expectedBackupVehicle);
        editor.apply();
    }

    public static String getExpectedBackupVehicle(String vehicleId) {
        return sharedpreferences.getString(EXPECTED_BACKUP_VEHICLE, "");
    }


    public static boolean isBackupServiceCalled(Context context) {
        return sharedpreferences.getBoolean(BACKUP_SERVICE_CALLED, false);
    }

    public static void setBackupServiceCalled(Context context, boolean called) {
        editor.putBoolean(BACKUP_SERVICE_CALLED, called);
        editor.commit();
    }

    public String getLanguage() {
        return sharedpreferences.getString(KEY_LANGUAGE, "en");
    }

    public void setLanguage(String langCode) {
        editor.putString(KEY_LANGUAGE, langCode);
        editor.apply();
    }

    public static void setImagePath(String path) {
        editor.putString(IMAGE_PATH_KEY, path);
        editor.commit();
    }

    public static String getImagePath() {
        return sharedpreferences.getString(IMAGE_PATH_KEY, null);
    }

    public static void saveImage(String key, Bitmap bitmap) {
        if (bitmap != null) {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String encodedImage = Base64.encodeToString(byteArray, Base64.DEFAULT);
            editor.putString(key, encodedImage);
            editor.apply();
        }
    }

    public static Bitmap getImage(String key) {
        String encodedImage = sharedpreferences.getString(key, null);
        if (encodedImage != null) {
            byte[] decodedByte = Base64.decode(encodedImage, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedByte, 0, decodedByte.length);
        }
        return null;
    }

    public static void clearImages() {
        editor.remove(IMAGE_PRE_CLUSTER);
        editor.remove(IMAGE_NOZZLE_SLIP);
        editor.remove(IMAGE_POST_CLUSTER);
        editor.apply();
    }

    public static void savePreClusterImage(Bitmap bitmap) {
        saveImage(IMAGE_PRE_CLUSTER, bitmap);
    }

    public static Bitmap getPreClusterImage() {
        return getImage(IMAGE_PRE_CLUSTER);
    }

    public static void saveNozzleSlipImage(Bitmap bitmap) {
        saveImage(IMAGE_NOZZLE_SLIP, bitmap);
    }

    public static Bitmap getNozzleSlipImage() {
        return getImage(IMAGE_NOZZLE_SLIP);
    }

    public static void savePostClusterImage(Bitmap bitmap) {
        saveImage(IMAGE_POST_CLUSTER, bitmap);
    }

    public static Bitmap getPostClusterImage() {
        return getImage(IMAGE_POST_CLUSTER);
    }

    public void setReasons(String reasons) {
        editor.putString(KEY_REASONS, reasons);
        editor.apply();
    }

    public String getReasons() {
        return sharedpreferences.getString(KEY_REASONS, null);
    }

    public void setCardSwipeReasons(String reasons) {
        editor.putString(KEY_CARDREASONS, reasons);
        editor.apply();
    }

    public String getCardSwipeReasons() {
        return sharedpreferences.getString(KEY_CARDREASONS, null);
    }

    public static void setImageVisibility(String imageType, boolean isVisible) {
        SharedPreferences.Editor editor = sharedpreferences.edit();
        editor.putBoolean(imageType + "_visible", isVisible);
        editor.apply();
    }

    public static boolean isImageVisible(String imageType) {
        return sharedpreferences.getBoolean(imageType + "_visible", false);
    }


    public static void setSubmissionSuccess(boolean isSuccess) {
        editor.putBoolean(KEY_SUBMISSION_STATUS, isSuccess);
        editor.apply();
    }

    public static boolean isSubmissionSuccess() {
        return sharedpreferences.getBoolean(KEY_SUBMISSION_STATUS, false);
    }



    public static void setSentCugNumber(String cugNumber) {
        editor.putString(KEY_SENT_CUG_NUMBER, cugNumber);
        editor.commit();
    }

    public static String getSentCugNumber() {
        return sharedpreferences.getString(KEY_SENT_CUG_NUMBER, "");
    }

    public void setConfirmButtonClicked(boolean isClicked) {
        SharedPreferences.Editor editor = sharedpreferences.edit();
        editor.putBoolean(KEY_CONFIRM_BUTTON_CLICKED, isClicked);
        editor.apply();
    }




    public boolean isConfirmButtonClicked() {
        return sharedpreferences.getBoolean("CONFIRM_BUTTON_CLICKED", false);
    }

    public void setPushAmountSuccessful(boolean status) {
        SharedPreferences.Editor editor = sharedpreferences.edit();
        editor.putBoolean("PUSH_AMOUNT_SUCCESSFUL", status);
        editor.apply();
    }

    public boolean isPushAmountSuccessful() {
        return sharedpreferences.getBoolean("PUSH_AMOUNT_SUCCESSFUL", false);
    }

    // For example, to get or set "selected_tank_reason"
    public static String getSelectedTankReason() {
        return sharedpreferences.getString(PreferredString.KEY_SELECTED_TANK_REASON, "default_value");
    }

    public static void setSelectedTankReason(String value) {
        editor.putString(PreferredString.KEY_SELECTED_TANK_REASON, value);
        editor.commit();
    }

    public static boolean getReasonConfirmed() {
        return sharedpreferences.getBoolean(PreferredString.KEY_REASON_CONFIRMED, false);
    }

    public static void setReasonConfirmed(boolean value) {
        editor.putBoolean(PreferredString.KEY_REASON_CONFIRMED, value);
        editor.commit();
    }
















}











