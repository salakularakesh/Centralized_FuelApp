package com.ghs.fueltopup.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;
import android.widget.Toast;
import com.ghs.fueltopup.util.SharedPref;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmsReceiver extends BroadcastReceiver {
    private static final String TAG = "SmsReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.e(TAG, "SmsReceiver onReceive triggered");

        final Bundle bundle = intent.getExtras();
        if (bundle != null) {
            try {
                Object[] pdusObj = (Object[]) bundle.get("pdus");
                if (pdusObj != null) {
                    StringBuilder bodyText = new StringBuilder();
                    String senderAddress = null;

                    for (Object aPdusObj : pdusObj) {
                        SmsMessage currentMessage = SmsMessage.createFromPdu((byte[]) aPdusObj);
                        if (currentMessage != null) {
                            bodyText.append(currentMessage.getDisplayMessageBody());
                            senderAddress = currentMessage.getDisplayOriginatingAddress();
                        }
                    }

                    String message = bodyText.toString();
                    Log.e(TAG, "Received SMS from: " + senderAddress + ", Message: " + message);

                    if (senderAddress != null && senderAddress.contains("EMRITS") && message != null && !message.isEmpty()) {
                        // Extract OTP using Regex (4-digit number)
                        Pattern pattern = Pattern.compile("\\d{4}");
                        Matcher matcher = pattern.matcher(message);
                        if (matcher.find()) {
                            String result = matcher.group(0).trim();
                            SharedPref.setOtp_SMS(result);
                            Log.e(TAG, "Extracted OTP: " + result);
                            Toast.makeText(context, "OTP Received: " + result, Toast.LENGTH_SHORT).show();
                        } else {
                            Log.e(TAG, "OTP Extraction Failed: No 4-digit OTP found");
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Exception: " + e.getMessage());
            }
        }
    }
}
