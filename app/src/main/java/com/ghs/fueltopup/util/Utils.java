package com.ghs.fueltopup.util;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.location.Address;
import android.location.Geocoder;
import android.media.ExifInterface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.RequiresApi;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class Utils {

    public static final int SIGNUP_ACTIVITY_RESULT = 100;

    public static ProgressDialog progressDialog;

    public static Context mContext;

    public static void show_progressBar(Context ctx, String msg) {
        mContext = ctx;
        if (ctx != null) {
            progressDialog = new ProgressDialog(ctx);
            progressDialog.setTitle("Please wait");
            progressDialog.setMessage(msg);
            progressDialog.setCancelable(false);
            progressDialog.show();
        }

    }

    public static String getDateTime() {
        return new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date());
    }

    public static String getDay() {
        return new SimpleDateFormat("EEEE").format(new Date());
    }

    public static String getDate() {
        return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
    }


    public static void hide_progress_bar() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }


    public static boolean hasConnection(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getApplicationContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo wifiNetwork = cm.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
        if (wifiNetwork != null && wifiNetwork.isConnected()) {
            return true;
        }

        NetworkInfo mobileNetwork = cm.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
        if (mobileNetwork != null && mobileNetwork.isConnected()) {
            return true;
        }

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork != null && activeNetwork.isConnected()) {
            return true;
        }

        return false;
    }

    public static boolean CheckString(String value) {
        if (value == null)
            return true;
        if (TextUtils.isEmpty(value))
            return true;
        if (value.trim().length() == 0)
            return true;
        return false;
    }

    public static String CompareOdometer(String lastOdo, String presentOdo) {
        if (Integer.valueOf(lastOdo) > Integer.valueOf(presentOdo)) {
            return lastOdo;
        } else if (Integer.valueOf(presentOdo) > Integer.valueOf(lastOdo)) {
            return presentOdo;
        } else if (presentOdo.equals(lastOdo)) {
            return lastOdo;
        }
        return "0";
    }

    public static String GetDeviceId(Context ctx) {
        @SuppressLint("HardwareIds") String deviceToken = Settings.Secure.getString(ctx.getContentResolver(), Settings.Secure.ANDROID_ID);
        Log.d("refresh token ", "deviceToken " + deviceToken);
        return deviceToken;
    }

    public static String getStringBetweenTwoCharacters(String input, String to, String from) {
        return input.substring(input.indexOf(to) + 1, input.lastIndexOf(from));
    }


    // Method to convert Bitmap to File
   /* public static File bitmapToFile(Bitmap bitmap, String fileName, Context context) {
        // Get the directory for storing temporary image files
        File filesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File imageFile = new File(filesDir, fileName);

        try {
            // Compress the bitmap and write it to the file
            FileOutputStream fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos); // Adjust quality as needed
            fos.flush();
            fos.close();
            return imageFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }*/

    public static File  bitmapToFile(Bitmap bitmap, String fileName, Context context, String captureTime, double latitude, double longitude,String transactionId ) {
        // Get the directory for storing temporary image files
        File filesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File imageFile = new File(filesDir, fileName);

        try {
            // Compress the bitmap and write it to the file
            FileOutputStream fos = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos); // Adjust quality as needed
            fos.flush();
            fos.close();

            // Add EXIF data for capture time, latitude, and longitude
            ExifInterface exif = new ExifInterface(imageFile.getAbsolutePath());
            exif.setAttribute(ExifInterface.TAG_DATETIME, captureTime);
            exif.setAttribute(ExifInterface.TAG_GPS_LATITUDE, convert(latitude));
            exif.setAttribute(ExifInterface.TAG_GPS_LONGITUDE, convert(longitude));
            exif.setAttribute("UserComment", "Transaction ID: " + transactionId);
            exif.saveAttributes();

            return imageFile;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String convert(double coordinate) {
        coordinate = Math.abs(coordinate);
        int degrees = (int) coordinate;
        coordinate = (coordinate - degrees) * 60;
        int minutes = (int) coordinate;
        coordinate = (coordinate - minutes) * 60;
        int seconds = (int) (coordinate * 1000);

        return degrees + "/1," + minutes + "/1," + seconds + "/1000";
    }




    // Method to prepare a file part for multipart request
    public static MultipartBody.Part prepareFilePart(String partName, File file) {
        // Create a RequestBody instance from the file
        RequestBody requestBody = RequestBody.create(MediaType.parse("image/*"), file);

        // Create a MultipartBody.Part from the RequestBody
        return MultipartBody.Part.createFormData(partName, file.getName(), requestBody);
    }

    // Method to get latitude and longitude using GPSTracker
    @RequiresApi(api = Build.VERSION_CODES.M)
    public static String getLatitudeLongitude(Context context) {
        GPSTracker gpsTracker = new GPSTracker(context);

        if (gpsTracker.getIsGPSTrackingEnabled()) {
            double latitude = gpsTracker.getLatitude();
            double longitude = gpsTracker.getLongitude();
            return "Latitude: " + latitude + ", Longitude: " + longitude;
        } else {
            gpsTracker.showSettingsAlert();
            return "GPS is not enabled";
        }
    }

    public static String getLocationName(double latitude, double longitude, Context context) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0); // Get the first address
                StringBuilder locationName = new StringBuilder();
                locationName.append(address.getAddressLine(0)); // Full address
                // For more specific address fields, you can also use:
                // address.getLocality();    // City name
                // address.getCountryName(); // Country name
                return locationName.toString();
            } else {
                return "Location not found";
            }
        } catch (IOException e) {
            e.printStackTrace();
            return "Geocoder service unavailable";
        }
    }
}



