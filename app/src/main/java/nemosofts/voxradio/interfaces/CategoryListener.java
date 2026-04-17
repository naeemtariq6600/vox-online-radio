package nemosofts.voxradio.interfaces;

import java.util.ArrayList;

import nemosofts.voxradio.item.ItemCat;

public interface CategoryListener {
    void onStart();
    void onEnd(String success, String verifyStatus, String message, ArrayList<ItemCat> arrayListCat);
}