package nemosofts.voxradio.interfaces;

import java.util.ArrayList;

import nemosofts.voxradio.item.ItemRadio;

public interface EpisodeListener {
    void onStart();
    void onEnd(String success,
               String verifyStatus, String message, ArrayList<ItemRadio> arrayListRadio
    );
}