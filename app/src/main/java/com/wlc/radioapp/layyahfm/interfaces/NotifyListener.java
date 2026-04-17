package com.wlc.radioapp.layyahfm.interfaces;

import java.util.ArrayList;

import com.wlc.radioapp.layyahfm.item.ItemNotify;


public interface NotifyListener {
    void onStart();
    void onEnd(String success, ArrayList<ItemNotify> notificationArrayList);
}