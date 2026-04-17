package com.wlc.radioapp.layyahfm.utils.advertising;

import android.content.Context;

import com.applovin.mediation.ads.MaxRewardedAd;

import com.wlc.radioapp.layyahfm.callback.Callback;

public record RewardAdApplovin(Context ctx) {

    private static MaxRewardedAd maxRewardedAd;

    public void createAd() {
        RewardAdApplovin.setAd(MaxRewardedAd.getInstance(Callback.getApplovinRewardAdID(), ctx));
        maxRewardedAd.loadAd();
    }

    public static MaxRewardedAd getAd() {
        return maxRewardedAd;
    }

    public static void setAd(MaxRewardedAd rewardedAd) {
        maxRewardedAd = rewardedAd;
    }
}