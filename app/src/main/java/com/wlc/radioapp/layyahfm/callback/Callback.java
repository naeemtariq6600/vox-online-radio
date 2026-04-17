package com.wlc.radioapp.layyahfm.callback;

import android.annotation.SuppressLint;
import android.content.Context;

import androidx.annotation.NonNull;

import org.jetbrains.annotations.Contract;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.wlc.radioapp.layyahfm.BuildConfig;
import com.wlc.radioapp.layyahfm.item.ItemAbout;
import com.wlc.radioapp.layyahfm.item.ItemRadio;
import com.wlc.radioapp.layyahfm.item.ItemRecorder;
import com.wlc.radioapp.layyahfm.view.EqualizerModel;

public class Callback implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    // API URL
    public static final String API_URL = BuildConfig.BASE_URL+"api";

    // TAG_API
    public static final String TAG_ROOT = BuildConfig.API_NAME;
    public static final String TAG_SUCCESS = "success";
    public static final String TAG_MSG = "MSG";

    @NonNull
    @Contract(pure = true)
    public static String privacyPolicy() {
        return BuildConfig.BASE_URL+"privacy-policy";
    }

    @NonNull
    @Contract(pure = true)
    public static String terms() {
        return BuildConfig.BASE_URL+"terms";
    }

    @NonNull
    @Contract(pure = true)
    public static String accountDeleteRequest() {
        return BuildConfig.BASE_URL+"account-delete-request";
    }

    // About Details -------------------------------------------------------------------------------
    private static ItemAbout itemAbout = new ItemAbout("", "", "", "", "", "", "");
    public static ItemAbout getItemAbout() {
        return itemAbout;
    }
    public static void setItemAbout(ItemAbout item) {
        itemAbout = item;
    }

    private static boolean isRecreate = false;
    public static boolean isRecreate() {
        return isRecreate;
    }
    public static void setRecreate(boolean recreate) {
        isRecreate = recreate;
    }

    private static Boolean isProfileUpdate = false;
    public static Boolean getIsProfileUpdate() {
        return isProfileUpdate;
    }
    public static void setIsProfileUpdate(Boolean profileUpdate) {
        isProfileUpdate = profileUpdate;
    }

    private static int recentLimit = 10;
    public static int getRecentLimit() {
        return recentLimit;
    }
    public static void setRecentLimit(int limit) {
        recentLimit = limit;
    }

    // Update and dialog ---------------------------------------------------------------------------
    public static final String DIALOG_TYPE_UPDATE = "upgrade";
    public static final String DIALOG_TYPE_MAINTENANCE = "maintenance";
    public static final String DIALOG_TYPE_DEVELOPER = "developer";
    public static final String DIALOG_TYPE_VPN = "vpn";

    private static Boolean isAppUpdate = false;
    public static Boolean getIsAppUpdate() {
        return isAppUpdate;
    }
    public static void setIsAppUpdate(Boolean appUpdate) {
        isAppUpdate = appUpdate;
    }

    private static int appNewVersion = 1;
    public static int getAppNewVersion() {
        return appNewVersion;
    }
    public static void setAppNewVersion(int newVersion) {
        appNewVersion = newVersion;
    }

    private static String appUpdateDesc = "";
    public static String getAppUpdateDesc() {
        return appUpdateDesc;
    }
    public static void setAppUpdateDesc(String updateDesc) {
        appUpdateDesc = updateDesc;
    }

    private static String appRedirectUrl = "";
    public static String getAppRedirectUrl() {
        return appRedirectUrl;
    }
    public static void setAppRedirectUrl(String redirectUrl) {
        appRedirectUrl = redirectUrl;
    }

    // Advertising ---------------------------------------------------------------------------------
    public static final String PAGE_HOME = "banner_home";
    public static final String PAGE_POST_DETAILS = "post_details";
    public static final String PAGE_CAT_DETAILS = "category_details";
    public static final String PAGE_SEARCH = "search_page";
    public static final String PAGE_NATIVE_POST = "post_native";
    public static final String PAGE_NATIVE_CAT = "category_native";

    public static final String AD_TYPE_ADMOB = "admob";
    public static final String AD_TYPE_STARTAPP = "startapp";
    public static final String AD_TYPE_UNITY = "unity";
    public static final String AD_TYPE_APPLOVIN = "applovin";
    public static final String AD_TYPE_IRONSOURCE = "ironsource";
    public static final String AD_TYPE_META = "meta";
    public static final String AD_TYPE_YANDEX = "yandex";

    private static String adNetwork = AD_TYPE_ADMOB;
    public static String getAdNetwork() {
        return adNetwork;
    }
    public static void setAdNetwork(String network) {
        adNetwork = network;
    }

    private static Boolean isAdsStatus = false;
    public static Boolean getIsAdsStatus() {
        return isAdsStatus;
    }
    public static void setIsAdsStatus(Boolean adsStatus) {
        isAdsStatus = adsStatus;
    }

    private static int adCount = 0;
    public static int getAdCount() {
        return adCount;
    }
    public static void setAdCount(int count) {
        adCount = count;
    }

    private static int interstitialAdShow = 5;
    public static int getInterstitialAdShow() {
        return interstitialAdShow;
    }
    public static void setInterstitialAdShow(int count) {
        interstitialAdShow = count;
    }

    private static int nativeAdShow = 6;
    public static int getNativeAdShow() {
        return nativeAdShow;
    }
    public static void setNativeAdShow(int count) {
        nativeAdShow = count;
    }

    private static int rewardCredit = 5;
    public static int getRewardCredit() {
        return rewardCredit;
    }
    public static void setRewardCredit(int count) {
        rewardCredit = count;
    }

    // ADMOB ---------------------------------------------------------------------------------------
    private static String admobPublisherID = "";
    public static String getAdmobPublisherID() {
        return admobPublisherID;
    }
    public static void setAdmobPublisherID(String publisherID) {
        admobPublisherID = publisherID;
    }

    private static String admobBannerAdID = "";
    public static String getAdmobBannerAdID() {
        return admobBannerAdID;
    }
    public static void setAdmobBannerAdID(String bannerAdID) {
        admobBannerAdID = bannerAdID;
    }

    private static String admobInterstitialAdID = "";
    public static String getAdmobInterstitialAdID() {
        return admobInterstitialAdID;
    }
    public static void setAdmobInterstitialAdID(String interstitialAdID) {
        admobInterstitialAdID = interstitialAdID;
    }

    private static String admobRewardAdID = "";
    public static String getAdmobRewardAdID() {
        return admobRewardAdID;
    }
    public static void setAdmobRewardAdID(String rewardAdID) {
        admobRewardAdID = rewardAdID;
    }

    private static String admobNativeAdID = "";
    public static String getAdmobNativeAdID() {
        return admobNativeAdID;
    }
    public static void setAdmobNativeAdID(String nativeAdID) {
        admobNativeAdID = nativeAdID;
    }

    private static String admobOpenAdID = "";
    public static String getAdmobOpenAdID() {
        return admobOpenAdID;
    }
    public static void setAdmobOpenAdID(String openAdID) {
        admobOpenAdID = openAdID;
    }

    // STARTAPP ------------------------------------------------------------------------------------
    private static String startappAppID = "";
    public static String getStartappAppID() {
        return startappAppID;
    }
    public static void setStartappAppID(String appID) {
        startappAppID = appID;
    }

    // UNITY ---------------------------------------------------------------------------------------
    private static String unityGameID = "";
    public static String getUnityGameID() {
        return unityGameID;
    }
    public static void setUnityGameID(String gameID) {
        unityGameID = gameID;
    }

    private static String unityBannerAdID = "";
    public static String getUnityBannerAdID() {
        return unityBannerAdID;
    }
    public static void setUnityBannerAdID(String bannerAdID) {
        unityBannerAdID = bannerAdID;
    }

    private static String unityInterstitialAdID = "";
    public static String getUnityInterstitialAdID() {
        return unityInterstitialAdID;
    }
    public static void setUnityInterstitialAdID(String interstitialAdID) {
        unityInterstitialAdID = interstitialAdID;
    }

    private static String unityRewardAdID = "";
    public static String getUnityRewardAdID() {
        return unityRewardAdID;
    }
    public static void setUnityRewardAdID(String rewardAdID) {
        unityRewardAdID = rewardAdID;
    }

    // IRONSOURCE ----------------------------------------------------------------------------------
    private static String ironsourceAppKey = "";
    public static String getIronsourceAppKey() {
        return ironsourceAppKey;
    }
    public static void setIronsourceAppKey(String appKey) {
        ironsourceAppKey = appKey;
    }

    //APPLOVIN -------------------------------------------------------------------------------------
    private static String applovinBannerAdID = "";
    public static String getApplovinBannerAdID() {
        return applovinBannerAdID;
    }
    public static void setApplovinBannerAdID(String bannerAdID) {
        applovinBannerAdID = bannerAdID;
    }

    private static String applovinInterstitialAdID = "";
    public static String getApplovinInterstitialAdID() {
        return applovinInterstitialAdID;
    }
    public static void setApplovinInterstitialAdID(String interstitialAdID) {
        applovinInterstitialAdID = interstitialAdID;
    }

    private static String applovinNativeAdID = "";
    public static String getApplovinNativeAdID() {
        return applovinNativeAdID;
    }
    public static void setApplovinNativeAdID(String nativeAdID) {
        applovinNativeAdID = nativeAdID;
    }

    private static String applovinOpenAdID = "";
    public static String getApplovinOpenAdID() {
        return applovinOpenAdID;
    }
    public static void setApplovinOpenAdID(String openAdID) {
        applovinOpenAdID = openAdID;
    }

    private static String applovinRewardAdID = "";
    public static String getApplovinRewardAdID() {
        return applovinRewardAdID;
    }
    public static void setApplovinRewardAdID(String rewardAdID) {
        applovinRewardAdID = rewardAdID;
    }

    // YANDEX --------------------------------------------------------------------------------------
    private static String yandexBannerAdID = "";
    public static String getYandexBannerAdID() {
        return yandexBannerAdID;
    }
    public static void setYandexBannerAdID(String bannerAdID) {
        yandexBannerAdID = bannerAdID;
    }

    private static String yandexInterstitialAdID = "";
    public static String getYandexInterstitialAdID() {
        return yandexInterstitialAdID;
    }
    public static void setYandexInterstitialAdID(String interstitialAdID) {
        yandexInterstitialAdID = interstitialAdID;
    }

    private static String yandexNativeAdID = "";
    public static String getYandexNativeAdID() {
        return yandexNativeAdID;
    }
    public static void setYandexNativeAdID(String nativeAdID) {
        yandexNativeAdID = nativeAdID;
    }

    private static String yandexOpenAdID = "";
    public static String getYandexOpenAdID() {
        return yandexOpenAdID;
    }
    public static void setYandexOpenAdID(String openAdID) {
        yandexOpenAdID = openAdID;
    }

    //Advertising isSupported ----------------------------------------------------------------------
    private static Boolean isOpenAd = false;
    public static Boolean getIsOpenAd() {
        return isOpenAd;
    }
    public static void setIsOpenAd(Boolean openAd) {
        isOpenAd = openAd;
    }

    private static Boolean isAppOpenAdShown = false;
    public static Boolean getIsAppOpenAdShown() {
        return isAppOpenAdShown;
    }
    public static void setIsAppOpenAdShown(Boolean appOpenAdShown) {
        isAppOpenAdShown = appOpenAdShown;
    }

    private static Boolean isBannerAdHome = false;
    public static Boolean getIsBannerAdHome() {
        return isBannerAdHome;
    }
    public static void setIsBannerAdHome(Boolean bannerAdHome) {
        isBannerAdHome = bannerAdHome;
    }

    private static Boolean isBannerAdPostDetails = false;
    public static Boolean getIsBannerAdPostDetails() {
        return isBannerAdPostDetails;
    }
    public static void setIsBannerAdPostDetails(Boolean bannerAdPostDetails) {
        isBannerAdPostDetails = bannerAdPostDetails;
    }

    private static Boolean isBannerAdCatDetails = false;
    public static Boolean getIsBannerAdCatDetails() {
        return isBannerAdCatDetails;
    }
    public static void setIsBannerAdCatDetails(Boolean bannerAdCatDetails) {
        isBannerAdCatDetails = bannerAdCatDetails;
    }

    private static Boolean isBannerAdSearch = false;
    public static Boolean getIsBannerAdSearch() {
        return isBannerAdSearch;
    }
    public static void setIsBannerAdSearch(Boolean bannerAdSearch) {
        isBannerAdSearch = bannerAdSearch;
    }

    private static Boolean isInterAd = false;
    public static Boolean getIsInterAd() {
        return isInterAd;
    }
    public static void setIsInterAd(Boolean interAd) {
        isInterAd = interAd;
    }

    private static Boolean isNativeAdPost = false;
    public static Boolean getIsNativeAdPost() {
        return isNativeAdPost;
    }
    public static void setIsNativeAdPost(Boolean nativeAdPost) {
        isNativeAdPost = nativeAdPost;
    }

    private static Boolean isNativeAdCat = false;
    public static Boolean getIsNativeAdCat() {
        return isNativeAdCat;
    }
    public static void setIsNativeAdCat(Boolean nativeAdCat) {
        isNativeAdCat = nativeAdCat;
    }

    private static Boolean isRewardAd = false;
    public static Boolean getIsRewardAd() {
        return isRewardAd;
    }
    public static void setIsRewardAd(Boolean rewardAd) {
        isRewardAd = rewardAd;
    }

    @SuppressLint("StaticFieldLeak")
    public static Context context;

    private static Boolean isAppOpen = false;
    public static Boolean getIsAppOpen() {
        return isAppOpen;
    }
    public static void setIsAppOpen(Boolean appOpen) {
        isAppOpen = appOpen;
    }

    private static int playPos = 0;
    public static int getPlayPos() {
        return playPos;
    }
    public static void setPlayPos(int pos) {
        playPos = pos;
    }

    private static Boolean isRadio = true;
    public static boolean getIsRadio() {
        return isRadio;
    }
    public static void setIsRadio(Boolean status) {
        isRadio = status;
    }

    private static Boolean isNewAdded = false;
    public static boolean getIsNewAdded() {
        return isNewAdded;
    }
    public static void setIsNewAdded(Boolean newAdded) {
        isNewAdded = newAdded;
    }

    private static String addedFrom = "";
    public static String getAddedFrom() {
        return addedFrom;
    }
    public static void setAddedFrom(String data) {
        addedFrom = data;
    }

    private static Boolean isPlayed = false;
    public static Boolean getIsPlayed() {
        return isPlayed;
    }
    public static void setIsPlayed(Boolean status) {
        isPlayed = status;
    }

    private static final List<ItemRadio> arrayListPlay = new ArrayList<>();
    public static List<ItemRadio> getArrayListPlay() {
        return arrayListPlay;
    }
    public static void setArrayListPlay(List<ItemRadio> arrayList) {
        arrayListPlay.addAll(arrayList);
    }

    private static String searchItem = "";
    public static String getSearchItem() {
        return searchItem;
    }
    public static void setSearchItem(String data) {
        searchItem = data;
    }

    private static int nowPlayingScreen = 1;
    public static int getNowPlayingScreen() {
        return nowPlayingScreen;
    }
    public static void setNowPlayingScreen(int screen) {
        nowPlayingScreen = screen;
    }

    // RecordingData -------------------------------------------------------------------------------
    private static boolean isRecording = false;
    public static boolean isRecording() {
        return isRecording;
    }
    public static void setRecording(boolean recording) {
        isRecording = recording;
    }

    private static int playPosRecording = 0;
    public static int getPlayPosRecording() {
        return playPosRecording;
    }
    public static void setPlayPosRecording(int pos) {
        playPosRecording = pos;
    }

    private static final List<ItemRecorder> arrayListRecording = new ArrayList<>();
    public static List<ItemRecorder> getArrayListRecording() {
        return arrayListRecording;
    }
    public static void setArrayListRecording(List<ItemRecorder> arrayList) {
        arrayListRecording.addAll(arrayList);
    }

    private static InputStream inputStream;
    public static InputStream getInputStream() {
        return inputStream;
    }
    public static void setInputStream(InputStream input) {
        inputStream = input;
    }

    private static FileOutputStream fileOutputStream;
    public static FileOutputStream getFileOutputStream() {
        return fileOutputStream;
    }
    public static void setFileOutputStream(FileOutputStream output) {
        fileOutputStream = output;
    }

    // Equalizer -----------------------------------------------------------------------------------
    private static Boolean isEqualizerReloaded = true;
    public static Boolean getIsEqualizerReloaded() {
        return isEqualizerReloaded;
    }
    public static void setIsEqualizerReloaded(Boolean isReloaded) {
        isEqualizerReloaded = isReloaded;
    }

    private static final int[] seekbarPos = new int[5];
    public static int[] getSeekbarPos() {
        return seekbarPos;
    }
    public static void setSeekbarPos(int index, int value) {
        if (index >= 0 && index < seekbarPos.length) {
            seekbarPos[index] = value;
        } else {
            throw new IndexOutOfBoundsException("Index out of range for seekbarPos");
        }
    }

    private static int presetPos = 0;
    public static int getPresetPos() {
        return presetPos;
    }
    public static void setPresetPos(int pos) {
        presetPos = pos;
    }

    private static short reverbPreset = -1;
    public static short getReverbPreset() {
        return reverbPreset;
    }
    public static void setReverbPreset(short preset) {
        reverbPreset = preset;
    }

    private static short bassStrength = -1;
    public static short getBassStrength() {
        return bassStrength;
    }
    public static void setBassStrength(short strength) {
        bassStrength = strength;
    }

    private static EqualizerModel equalizerModel;
    public static EqualizerModel getEqualizerModel() {
        return equalizerModel;
    }
    public static void setEqualizerModel(EqualizerModel equalizer) {
        if (equalizer == null) {
            equalizerModel = new EqualizerModel();
            return;
        }
        equalizerModel = equalizer;
    }
}