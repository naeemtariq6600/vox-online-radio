package com.wlc.radioapp.layyahfm.interfaces;

import java.util.ArrayList;

import com.wlc.radioapp.layyahfm.item.ItemPodcasts;

public interface PodcastsListener {
    void onStart();
    void onEnd(String success,
               String verifyStatus, String message, ArrayList<ItemPodcasts> arrayListPod
    );
}