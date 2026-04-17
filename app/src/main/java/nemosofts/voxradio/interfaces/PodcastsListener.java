package nemosofts.voxradio.interfaces;

import java.util.ArrayList;

import nemosofts.voxradio.item.ItemPodcasts;

public interface PodcastsListener {
    void onStart();
    void onEnd(String success,
               String verifyStatus, String message, ArrayList<ItemPodcasts> arrayListPod
    );
}