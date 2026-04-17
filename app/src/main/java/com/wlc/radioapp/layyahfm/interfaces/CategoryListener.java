package com.wlc.radioapp.layyahfm.interfaces;

import java.util.ArrayList;

import com.wlc.radioapp.layyahfm.item.ItemCat;

public interface CategoryListener {
    void onStart();
    void onEnd(String success, String verifyStatus, String message, ArrayList<ItemCat> arrayListCat);
}