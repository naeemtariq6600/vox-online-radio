package nemosofts.voxradio.interfaces;

import java.util.ArrayList;

import nemosofts.voxradio.item.ItemCountries;

public interface CountriesListener {
    void onStart();
    void onEnd(String success,
               String verifyStatus, String message, ArrayList<ItemCountries> arrayListCou
    );
}