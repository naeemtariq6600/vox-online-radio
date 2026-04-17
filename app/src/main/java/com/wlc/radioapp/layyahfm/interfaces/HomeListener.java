package com.wlc.radioapp.layyahfm.interfaces;

import java.util.ArrayList;

import com.wlc.radioapp.layyahfm.item.ItemPost;

public interface HomeListener {
    void onStart();
    void onEnd(String success, String message, ArrayList<ItemPost> arrayListPost);
}
