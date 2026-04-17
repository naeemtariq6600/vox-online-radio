package com.wlc.radioapp.layyahfm.utils.advertising;

import android.annotation.SuppressLint;
import android.content.Context;

import com.startapp.sdk.adsbase.StartAppAd;

public record AdManagerInterStartApp(Context ctx) {

    @SuppressLint("StaticFieldLeak")
    private static StartAppAd startAppAd;

    public void createAd() {
        AdManagerInterStartApp.setAd(new StartAppAd(ctx));
        startAppAd.loadAd();
    }

    public StartAppAd getAd() {
        return startAppAd;
    }

    public static void setAd(StartAppAd startAppAdInter) {
        startAppAd = startAppAdInter;
    }
}