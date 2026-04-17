package com.wlc.radioapp.layyahfm.interfaces;

import java.util.ArrayList;

import com.wlc.radioapp.layyahfm.item.ItemRadio;

public interface EpisodeListener {
    void onStart();
    void onEnd(String success,
               String verifyStatus, String message, ArrayList<ItemRadio> arrayListRadio
    );
}