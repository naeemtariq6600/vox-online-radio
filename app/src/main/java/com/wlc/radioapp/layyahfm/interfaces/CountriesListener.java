package com.wlc.radioapp.layyahfm.interfaces;

import java.util.ArrayList;

import com.wlc.radioapp.layyahfm.item.ItemCountries;

public interface CountriesListener {
    void onStart();
    void onEnd(String success,
               String verifyStatus, String message, ArrayList<ItemCountries> arrayListCou
    );
}