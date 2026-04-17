package nemosofts.voxradio.interfaces;

import java.util.ArrayList;

import nemosofts.voxradio.item.ItemNotify;


public interface NotifyListener {
    void onStart();
    void onEnd(String success, ArrayList<ItemNotify> notificationArrayList);
}