package com.wlc.radioapp.layyahfm.activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.media3.common.util.UnstableApi;
import androidx.nemosofts.utils.NetworkUtils;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import com.startapp.sdk.ads.nativead.NativeAdPreferences;
import com.startapp.sdk.ads.nativead.StartAppNativeAd;
import com.startapp.sdk.adsbase.Ad;
import com.startapp.sdk.adsbase.adlisteners.AdEventListener;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;

import com.wlc.radioapp.layyahfm.R;
import com.wlc.radioapp.layyahfm.adapter.AdapterRadioList;
import com.wlc.radioapp.layyahfm.callback.Callback;
import com.wlc.radioapp.layyahfm.callback.Method;
import com.wlc.radioapp.layyahfm.dialog.DialogUtil;
import com.wlc.radioapp.layyahfm.executor.LoadRadio;
import com.wlc.radioapp.layyahfm.interfaces.RadioListener;
import com.wlc.radioapp.layyahfm.interfaces.RewardAdListener;
import com.wlc.radioapp.layyahfm.item.ItemCat;
import com.wlc.radioapp.layyahfm.item.ItemPodcasts;
import com.wlc.radioapp.layyahfm.item.ItemRadio;
import com.wlc.radioapp.layyahfm.utils.GlobalBus;
import com.wlc.radioapp.layyahfm.utils.helper.Helper;
import com.wlc.radioapp.layyahfm.utils.helper.SPHelper;
import com.wlc.radioapp.layyahfm.utils.recycler.EndlessRecyclerViewScrollListener;
import okhttp3.RequestBody;

public class RadioByActivity extends NSoftsPlayerActivity {

    private static final String TAG = "RadioByActivity";
    RecyclerView rvRadio;
    AdapterRadioList adapterRadioList;
    ArrayList<ItemRadio> arrayListRadio;
    Boolean isOver = false;
    Boolean isScroll = false;
    Boolean isLoading = false;
    Boolean isFromPush = false;
    int pageRadio = 1;
    ProgressBar pbRadio;
    FloatingActionButton fabRadio;
    String errorMsg;
    FrameLayout frameLayoutRadio;
    String addedFromRadio = "";
    String id = "";
    String name = "";
    String type = "";
    SearchView searchView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout contentFrameLayout = findViewById(R.id.content_frame);
        getLayoutInflater().inflate(R.layout.activity_radio_by, contentFrameLayout);

        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        bottomNav.setVisibility(View.GONE);
        adViewPlayer.setVisibility(View.VISIBLE);
        toolbar.setVisibility(View.GONE);

        isFromPush = getIntent().getBooleanExtra("isPush", false);
        type = getIntent().getStringExtra("type");
        id = getIntent().getStringExtra("id");
        name = getIntent().getStringExtra("name");

        Toolbar toolbar1 = findViewById(R.id.toolbar_audio);
        toolbar1.setTitle(name);
        setSupportActionBar(toolbar1);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        spHelper = new SPHelper(this);
        helper = new Helper(this, (position, type) -> playRadio(position));
        helper.showBannerAd(adViewPlayer, Callback.PAGE_CAT_DETAILS);

        arrayListRadio = new ArrayList<>();

        frameLayoutRadio = findViewById(R.id.fl_empty);
        fabRadio = findViewById(R.id.fab);
        pbRadio = findViewById(R.id.pb);
        rvRadio = findViewById(R.id.rv);

        LinearLayoutManager manager = new LinearLayoutManager(this);
        rvRadio.setLayoutManager(manager);
        rvRadio.setItemAnimator(new DefaultItemAnimator());
        rvRadio.setNestedScrollingEnabled(false);
        rvRadio.addOnScrollListener(new EndlessRecyclerViewScrollListener(manager) {
            @Override
            public void onLoadMore(int p, int totalItemsCount) {
                if (isFinishing()){
                    return;
                }
                boolean isLoadMore = !isOver && !isLoading;
                if (isLoadMore) {
                    isLoading = true;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        isScroll = true;
                        getData();
                    }, 0);
                }
            }
        });

        rvRadio.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                int firstVisibleItem = manager.findFirstVisibleItemPosition();
                if (firstVisibleItem > 6) {
                    fabRadio.show();
                } else {
                    fabRadio.hide();
                }
            }
        });

        fabRadio.setOnClickListener(v -> rvRadio.smoothScrollToPosition(0));

        if (type.equals(getString(R.string.favourite))) {
            if (spHelper.isLogged()){
                getData();
            } else {
                errorMsg = getString(R.string.err_login_required);
                setEmpty();
            }
        } else {
            getData();
        }

        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleOnBack();
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            handleOnBack();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_search, menu);
        MenuItem item = menu.findItem(R.id.menu_search);
        item.setShowAsAction(MenuItem.SHOW_AS_ACTION_COLLAPSE_ACTION_VIEW | MenuItem.SHOW_AS_ACTION_IF_ROOM);
        searchView = (SearchView) menu.findItem(R.id.menu_search).getActionView();
        if (searchView != null){
            searchView.setOnQueryTextListener(queryTextListener);
        }
        return super.onCreateOptionsMenu(menu);
    }

    SearchView.OnQueryTextListener queryTextListener = new SearchView.OnQueryTextListener() {

        @Override
        public boolean onQueryTextSubmit(String s) {
            return false;
        }

        @SuppressLint("NotifyDataSetChanged")
        @Override
        public boolean onQueryTextChange(String s) {
            if (adapterRadioList != null && (!searchView.isIconified())) {
                adapterRadioList.getFilter().filter(s);
                adapterRadioList.notifyDataSetChanged();
            }
            return true;
        }
    };

    private void getData() {
        if (!NetworkUtils.isConnected(this)) {
            errorMsg = getString(R.string.err_internet_not_connected);
            setEmpty();
            return;
        }
        RequestBody requestBody;
        if (type.equals(getString(R.string.categories))) {
            addedFromRadio = "cat" + name;
            requestBody = helper.getAPIRequest(Method.METHOD_RADIO_BY_CAT, pageRadio, "",
                    id, "", "", spHelper.getUserId(), "", "",
                    "", "", "", "", "", null);
        } else if (type.equals(getString(R.string.countries))) {
            addedFromRadio = "cun" + name;
            requestBody = helper.getAPIRequest(Method.METHOD_RADIO_BY_COU, pageRadio, "",
                    id, "", "", spHelper.getUserId(), "", "",
                    "", "", "", "", "", null);
        } else if (type.equals(getString(R.string.banner))) {
            addedFromRadio = "banner" + name;
            requestBody = helper.getAPIRequest(Method.METHOD_RADIO_BY_BANNER, pageRadio, id,
                    "", "", "", spHelper.getUserId(), "", "",
                    "", "", "", "", "",  null);
        } else if (type.equals(getString(R.string.favourite))) {
            addedFromRadio = "favourite" + name;
            requestBody = helper.getAPIRequest(Method.METHOD_POST_BY_FAV, pageRadio, "", "",
                    "", "", spHelper.getUserId(), "", "",
                    "", "", "", "", "radio",  null);
        } else {
            addedFromRadio = "latest";
            requestBody = helper.getAPIRequest(Method.METHOD_LATEST, pageRadio, "","",
                    "", "", spHelper.getUserId(), "", "", "",
                    "", "", "", "",  null);
        }
        LoadRadio loadRadio = new LoadRadio(new RadioListener() {
            @Override
            public void onStart() {
                if (arrayListRadio.isEmpty()) {
                    frameLayoutRadio.setVisibility(View.GONE);
                    rvRadio.setVisibility(View.GONE);
                    pbRadio.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onEnd(String success, String verifyStatus, String message, ArrayList<ItemRadio> arrayListRa) {
                if (isFinishing()){
                    return;
                }
                handleEnd(success, verifyStatus, message, arrayListRa);
            }
        }, requestBody);
        loadRadio.execute();
    }

    private void handleEnd(String success, String verifyStatus, String message, ArrayList<ItemRadio> arrayListRa) {
        if (!success.equals("1")) {
            errorMsg = getString(R.string.err_server_not_connected);
            setEmpty();
            isLoading = false;
            return;
        }

        if (!verifyStatus.equals("-1")) {
            if (arrayListRa.isEmpty()) {
                isOver = true;
                errorMsg = getString(R.string.err_no_data_found);
                setEmpty();
            } else {
                arrayListRadio.addAll(arrayListRa);
                if (Boolean.TRUE.equals(isScroll) && Callback.getAddedFrom().equals(addedFromRadio)) {
                    Callback.getArrayListPlay().clear();
                    Callback.setArrayListPlay(arrayListRadio);
                    try {
                        GlobalBus.getBus().postSticky(new ItemPodcasts("", "", null));
                    } catch (Exception e) {
                        Log.e(TAG, "Error posting sticky event", e);
                    }
                }
                pageRadio = pageRadio + 1;
                setAdapter();
            }
        } else {
            DialogUtil.verifyDialog(RadioByActivity.this, getString(R.string.err_unauthorized_access), message, () -> {
            });
        }
        isLoading = false;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setAdapter() {
        if(Boolean.FALSE.equals(isScroll)) {
            adapterRadioList = new AdapterRadioList(RadioByActivity.this, false, arrayListRadio,
                    new AdapterRadioList.RecyclerItemClickListener() {
                    @Override
                    public void onClick(int position) {
                        helper.showInterAd(position, "");
                    }

                    @Override
                    public void onRewardAds(int position) {
                        if (spHelper.getRewardCredit() != 0){
                            spHelper.useRewardCredit(1);
                            playRadio(position);
                            Toast.makeText(RadioByActivity.this, "Your Total Credit ("+spHelper.getRewardCredit()+")", Toast.LENGTH_SHORT).show();
                        } else {
                            helper.showRewardAds(position, new RewardAdListener() {
                                @Override
                                public void onClick(boolean isLoad, int pos) {
                                    if (isLoad){
                                        spHelper.addRewardCredit(Callback.getRewardCredit());
                                        spHelper.useRewardCredit(1);
                                        playRadio(pos);
                                        Toast.makeText(RadioByActivity.this, "Your Total Credit ("+spHelper.getRewardCredit()+")", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(RadioByActivity.this, "Display Failed", Toast.LENGTH_SHORT).show();
                                    }
                                }

                                @Override
                                public void onPurchases(int pos) {
                                    playRadio(pos);
                                }
                            });
                        }
                    }
            });
            rvRadio.setAdapter(adapterRadioList);
            rvRadio.scheduleLayoutAnimation();
            setEmpty();
            loadNativeAds();
        } else {
            adapterRadioList.notifyDataSetChanged();
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void playRadio(int position) {
        Callback.setIsRadio(true);
        if (!Callback.getAddedFrom().equals(addedFromRadio)) {
            Callback.getArrayListPlay().clear();
            Callback.setArrayListPlay(arrayListRadio);
            Callback.setAddedFrom(addedFromRadio);
            Callback.setIsNewAdded(true);
        }
        Callback.setPlayPos(position);

        Intent intent = new Intent(this, PlayerService.class);
        intent.setAction(PlayerService.ACTION_PLAY);
        startService(intent);
    }

    private void loadNativeAds() {
        if (helper.canLoadNativeAds(this, Callback.PAGE_NATIVE_POST) && arrayListRadio.size() >= 10) {
            switch (Callback.getAdNetwork()) {
                case Callback.AD_TYPE_ADMOB -> {
                    AdLoader.Builder builder = new AdLoader.Builder(this, Callback.getAdmobNativeAdID());
                    AdLoader adLoader = builder.forNativeAd(
                            nativeAd -> {
                                // A native ad loaded successfully, check if the ad loader has finished loading
                                // and if so, insert the ads into the list.
                                try {
                                    adapterRadioList.addAds(nativeAd);
                                } catch (Exception e) {
                                    Log.e(TAG, "Error adding native ad", e);
                                }
                            }).build();

                    // Load the Native Express ad.
                    adLoader.loadAds(new AdRequest.Builder().build(), 5);
                }
                case Callback.AD_TYPE_STARTAPP -> {
                    StartAppNativeAd nativeAd = new StartAppNativeAd(this);
                    nativeAd.loadAd(new NativeAdPreferences()
                            .setAdsNumber(3)
                            .setAutoBitmapDownload(true)
                            .setPrimaryImageSize(2), new AdEventListener() {
                        @Override
                        public void onReceiveAd(@NonNull Ad ad) {
                            if (adapterRadioList != null) {
                                adapterRadioList.addNativeAds(nativeAd.getNativeAds());
                            }
                        }

                        @Override
                        public void onFailedToReceiveAd(Ad ad) {
                            // this method is empty
                        }
                    });
                }
                case Callback.AD_TYPE_APPLOVIN ->
                        adapterRadioList.setNativeAds(true);
                default ->
                        adapterRadioList.setNativeAds(false);
            }
        }
    }

    private void setEmpty() {
        if (!arrayListRadio.isEmpty()) {
            rvRadio.setVisibility(View.VISIBLE);
            pbRadio.setVisibility(View.INVISIBLE);
            frameLayoutRadio.setVisibility(View.GONE);
        } else {
            pbRadio.setVisibility(View.INVISIBLE);
            rvRadio.setVisibility(View.GONE);
            frameLayoutRadio.setVisibility(View.VISIBLE);

            frameLayoutRadio.removeAllViews();
            LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);

            @SuppressLint("InflateParams") View myView = inflater.inflate(R.layout.row_empty, null);

            TextView textView = myView.findViewById(R.id.tv_empty_msg);
            textView.setText(errorMsg);

            if (type.equals(getString(R.string.favourite)) && !spHelper.isLogged()) {
                TextView tvEmpty = myView.findViewById(R.id.tv_empty);
                tvEmpty.setText(getString(R.string.login));

                ImageView ivEmpty = myView.findViewById(R.id.iv_empty);
                ivEmpty.setImageResource(R.drawable.ic_login);
            }

            myView.findViewById(R.id.ll_empty_try).setOnClickListener(v -> {
                myView.findViewById(R.id.iv_empty).setVisibility(View.GONE);
                myView.findViewById(R.id.pb_empty).setVisibility(View.VISIBLE);
                new Handler().postDelayed(() -> {
                    myView.findViewById(R.id.iv_empty).setVisibility(View.VISIBLE);
                    myView.findViewById(R.id.pb_empty).setVisibility(View.GONE);
                    if (type.equals(getString(R.string.favourite))) {
                        if (spHelper.isLogged()){
                            getData();
                        } else {
                            helper.clickLogin();
                        }
                    } else {
                        getData();
                    }
                }, 500);
            });
            frameLayoutRadio.addView(myView);
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    public void onEquilizerChange(ItemCat itemCat) {
        if (adapterRadioList != null){
            adapterRadioList.notifyDataSetChanged();
        }
        GlobalBus.getBus().removeStickyEvent(itemCat);
    }

    private void handleOnBack() {
        if (mLayout.getPanelState().equals(SlidingUpPanelLayout.PanelState.EXPANDED)) {
            mLayout.setPanelState(SlidingUpPanelLayout.PanelState.COLLAPSED);
        } else if (Boolean.TRUE.equals(isFromPush)) {
            Intent intent = new Intent(RadioByActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            finish();
        }
    }
}