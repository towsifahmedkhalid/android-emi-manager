package com.example.emimanager;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface RetrofitApi {
    @POST("firebase-key")
    Call<ResponseModel> getDeviceList(@Body RequestModel requestModel);

    @POST("hit-api")
    Call<ResponseModel> getLocationList(@Body LocationRequestModel locationRequestModel);

}
