package com.ghs.fueltopup.retrofit_interface;


import com.ghs.fueltopup.response.CardswipedResponse;
import com.ghs.fueltopup.response.DeleteImagesResponse;
import com.ghs.fueltopup.response.ImageResponse;
import com.ghs.fueltopup.response.MasterCardswipedResponse;
import com.ghs.fueltopup.response.MasterTankStatusResponse;
import com.ghs.fueltopup.response.PushResponse;
import com.ghs.fueltopup.response.PushedAmountResponse;
import com.ghs.fueltopup.response.RegisterResponse;
import com.ghs.fueltopup.response.RequestResponse;
import com.ghs.fueltopup.response.SaveTransactionResponse;
import com.ghs.fueltopup.response.TransactionResponse;
import com.ghs.fueltopup.response.UploadImagesResponse;
import com.ghs.fueltopup.response.UploadPictureResponse;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;


import retrofit2.http.GET;


public interface GetDataService {


    @FormUrlEncoded
    @POST("vehicle_registration")
    Call<RegisterResponse> RegisterVehicle(@Field(value = "cug_number", encoded = true) String cug_number);



  @FormUrlEncoded
 @POST("handleRefresh")
 Call<TransactionResponse> fetchdata(@Field(value = "vehicle_number", encoded = true) String vehicle_number,
                                     @Field(value = "state_account_id", encoded = true) String state_account_id);





   @POST("submitCluster")
    @Multipart
    Call<UploadPictureResponse> submit_data(
            @Part MultipartBody.Part transactionId,
            @Part MultipartBody.Part vehicleNumber,
            @Part MultipartBody.Part pilotEmployeeId,
            @Part MultipartBody.Part pilotName,
            @Part MultipartBody.Part stateAccountId,
            @Part MultipartBody.Part odometerValue,
            @Part MultipartBody.Part gpsodometerValue,
            @Part MultipartBody.Part submittedTime,
            @Part MultipartBody.Part earlyFuelStatus,
            @Part MultipartBody.Part cardswipedstatus,
            @Part MultipartBody.Part cardnotswipedreasonId


   );



    @POST("earlyFuelRequest")
    @Multipart
    Call<RequestResponse> requestEarlyFuel1(
            @Part MultipartBody.Part transactionId,
            @Part MultipartBody.Part fuelReqId,
            @Part MultipartBody.Part fuelReqImage,
            @Part MultipartBody.Part createdBy,
            @Part MultipartBody.Part vehicleNumber,
            @Part MultipartBody.Part fuelReqDesc,
            @Part MultipartBody.Part pilotName,
            @Part MultipartBody.Part pilotId,
            @Part MultipartBody.Part codo,
            @Part MultipartBody.Part accountid
    );





    @FormUrlEncoded
    @POST("getClusterStatus")
    Call<ImageResponse> imagedata(@Field(value = "TransactionId", encoded = true) String transactionId);



    @Multipart
    @POST("addAmountPetrocard")
    Call<PushedAmountResponse> pushamount(
            @Part MultipartBody.Part txn_unique_id,
            @Part MultipartBody.Part vehicle_number,
            @Part MultipartBody.Part status_code,
             @Part MultipartBody.Part nofulltankreasonId,
            @Part MultipartBody.Part tankstatus,
            @Part MultipartBody.Part last_transaction_id
    );



    @Multipart
    @POST("clusterImage")
    Call<UploadImagesResponse> uploadimages(
            @Part MultipartBody.Part transactionId,
            @Part MultipartBody.Part vehicle_no,
            @Part MultipartBody.Part image_type,
            @Part MultipartBody.Part image_name,
            @Part MultipartBody.Part latitude,
            @Part MultipartBody.Part longitude,
            @Part MultipartBody.Part capture_time,
            @Part MultipartBody.Part status_code
            //  @Part MultipartBody.Part last_transaction_id

    );




    @GET("master_tnk_status")
    Call<MasterTankStatusResponse> getMasterTankStatus();


    @GET("master_swiped_card_status")
    Call<MasterCardswipedResponse> getMasterCardswipedResponse();




}





