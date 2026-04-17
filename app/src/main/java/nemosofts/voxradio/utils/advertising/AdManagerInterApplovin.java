package nemosofts.voxradio.utils.advertising;

import android.content.Context;

import com.applovin.mediation.ads.MaxInterstitialAd;

import nemosofts.voxradio.callback.Callback;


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