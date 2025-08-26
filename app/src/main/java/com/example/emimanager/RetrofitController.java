package com.example.emimanager;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitController {
    private static final String url="http://192.168.0.218:8000/api/";
    private static RetrofitController clientobject;
    private static Retrofit retrofit;

    RetrofitController() {
        retrofit=new Retrofit.Builder()
                .baseUrl(url)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public static synchronized RetrofitController getInstance()
    {
        if(clientobject==null)
            clientobject=new RetrofitController();
        return clientobject;
    }

    RetrofitApi getapi()
    {
        return retrofit.create(RetrofitApi.class);
    }
}