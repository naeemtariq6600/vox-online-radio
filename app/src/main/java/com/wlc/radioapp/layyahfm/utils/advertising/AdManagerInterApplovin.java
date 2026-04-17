package com.wlc.radioapp.layyahfm.utils.advertising;

import android.content.Context;

import com.applovin.mediation.ads.MaxInterstitialAd;

import com.wlc.radioapp.layyahfm.callback.Callback;


public record AdManagerInterApplovin(Context ctx) {

    private static MaxInterstitialAd interstitialAd;

    public void createAd() {
        AdManagerInterApplovin.setAd(new MaxInterstitialAd(Callback.getApplovinInterstitialAdID(), ctx));
        interstitialAd.loadAd();
    }

    public MaxInterstitialAd getAd() {
        return interstitialAd;
    }

    public static void setAd(MaxInterstitialAd appLovingInter) {
        interstitialAd = appLovingInter;
    }
}