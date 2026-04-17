package com.wlc.radioapp.layyahfm.activity;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.media.session.MediaSession;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.PowerManager;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MediaMetadata;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.common.util.Util;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.hls.HlsMediaSource;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter;
import androidx.media3.ui.PlayerNotificationManager;
import androidx.media.MediaBrowserServiceCompat;
import androidx.nemosofts.utils.NetworkUtils;
import android.support.v4.media.MediaBrowserCompat;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.net.ssl.HttpsURLConnection;

import com.wlc.radioapp.layyahfm.R;
import com.wlc.radioapp.layyahfm.callback.Callback;
import com.wlc.radioapp.layyahfm.callback.Method;
import com.wlc.radioapp.layyahfm.item.ItemCat;
import com.wlc.radioapp.layyahfm.item.ItemRadio;
import com.wlc.radioapp.layyahfm.utils.ApplicationUtil;
import com.wlc.radioapp.layyahfm.utils.AsyncTaskExecutor;
import com.wlc.radioapp.layyahfm.utils.AudioRecorder;
import com.wlc.radioapp.layyahfm.utils.GlobalBus;
import com.wlc.radioapp.layyahfm.utils.MessageEvent;
import com.wlc.radioapp.layyahfm.utils.ParserM3UToURL;
import com.wlc.radioapp.layyahfm.utils.helper.DBHelper;
import com.wlc.radioapp.layyahfm.utils.helper.Helper;
import com.wlc.radioapp.layyahfm.utils.helper.SPHelper;
import com.wlc.radioapp.layyahfm.utils.receiver.MediaButtonIntentReceiver;
import com.wlc.radioapp.layyahfm.widget.PlayerWidgetProvider;

@UnstableApi
public class PlayerService extends MediaBrowserServiceCompat implements Player.Listener {

    private static final String TAG = "PlayerService";
    private static final String LOG_ERROR_ON_DESTROY = "Error onDestroy";
    private static final String MEDIA_ROOT_ID = "media_root_id";
    public static final String ACTION_TOGGLE = "action.ACTION_TOGGLE";
    public static final String ACTION_PLAY = "action.ACTION_PLAY";
    public static final String ACTION_NEXT = "action.ACTION_NEXT";
    public static final String ACTION_PREVIOUS = "action.ACTION_PREVIOUS";
    public static final String ACTION_STOP = "action.ACTION_STOP";
    public static final String ACTION_SEEKTO = "action.ACTION_SEEKTO";

    public static final String ACTION_START_TIMER = "action.ACTION_START_TIMER";
    public static final String ACTION_STOP_TIMER = "action.ACTION_STOP_TIMER";

    private static ExoPlayer exoPlayer = null;
    MediaSessionCompat mMediaSession;
    DefaultBandwidthMeter.Builder bandwidthMeter;
    DataSource.Factory dataSourceFactory;
    static PlayerService playerService;
    Helper helper;
    SPHelper spHelper;
    DBHelper dbHelper;
    Boolean isNewSong = false;
    Bitmap bitmap;
    ComponentName componentName;
    AudioManager mAudioManager;
    PowerManager.WakeLock mWakeLock;
    PlayerNotificationManager notificationManager;
    NotificationReceiver notificationReceiver;
    PlayerNotificationManager.BitmapCallback callbackBitmap;
    Boolean buffering = false;
    PlaybackStateCompat.Builder playbackStateBuilder;

    public static PlayerService getInstance() {
        return playerService;
    }

    public static ExoPlayer getExoPlayer() {
        return exoPlayer;
    }

    @NonNull
    public static Boolean getIsPlaying() {
        return exoPlayer != null && exoPlayer.getPlayWhenReady();
    }

    public long getDuration() {
        if (exoPlayer == null) {
            return 0;
        }
        return exoPlayer.getDuration();
    }

    public int getAudioSessionID() {
        if (exoPlayer == null) {
            return 0;
        }
        return exoPlayer.getAudioSessionId();
    }

    private CountDownTimer countDownTimer;
    private void startTimer(long countdownDuration) {
        long timeLeft = countdownDuration - System.currentTimeMillis();
        countDownTimer = new CountDownTimer(timeLeft, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                // this method is empty
            }

            @Override
            public void onFinish() {
                try {
                    Intent intent = new Intent(getApplicationContext(), PlayerService.class);
                    intent.setAction(PlayerService.ACTION_STOP);
                    startService(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error onFinish Timer");
                }
            }
        };
        countDownTimer.start();
    }

    private void stopTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    @Override
    @SuppressLint({"UnspecifiedRegisterReceiverFlag", "deprecation"})
    public void onCreate() {
        super.onCreate();

        playerService = this;
        helper = new Helper(getApplicationContext());
        dbHelper = new DBHelper(getApplicationContext());
        spHelper = new SPHelper(getApplicationContext());

        mAudioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        mAudioManager.requestAudioFocus(onAudioFocusChangeListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);

        componentName = new ComponentName(getPackageName(), MediaButtonIntentReceiver.class.getName());
        mAudioManager.registerMediaButtonEventReceiver(componentName);

        try {
            registerReceiver(onCallIncome, new IntentFilter("android.intent.action.PHONE_STATE"));
            registerReceiver(onHeadPhoneDetect, new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY));
        } catch (Exception e) {
            Log.e(TAG, "Error registering receivers", e);
        }

        bandwidthMeter = new DefaultBandwidthMeter.Builder(this);

        exoPlayer = new ExoPlayer.Builder(getApplicationContext()).build();
        exoPlayer.addListener(this);

        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        mWakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, getClass().getName());
        mWakeLock.setReferenceCounted(false);

        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build();
        exoPlayer.setAudioAttributes(audioAttributes, true);

        mMediaSession = new MediaSessionCompat(this, getResources().getString(R.string.app_name));
        // Flags deprecated; kept for legacy media button handling on older devices.
        mMediaSession.setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS | MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS);
        mMediaSession.setCallback(mediaSessionCallback);
        setSessionToken(mMediaSession.getSessionToken());
        mMediaSession.setActive(true);
        playbackStateBuilder = new PlaybackStateCompat.Builder()
                .setActions(
                        PlaybackStateCompat.ACTION_PLAY
                                | PlaybackStateCompat.ACTION_PAUSE
                                | PlaybackStateCompat.ACTION_PLAY_PAUSE
                                | PlaybackStateCompat.ACTION_STOP
                                | PlaybackStateCompat.ACTION_SEEK_TO
                                | PlaybackStateCompat.ACTION_SKIP_TO_NEXT
                                | PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
                );
        updatePlaybackState(Player.STATE_IDLE, false);

        notificationReceiver = new NotificationReceiver();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(notificationReceiver, addIntentFilter(), RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(notificationReceiver, addIntentFilter());
        }
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        if (intent == null) {
            return START_STICKY;
        }
        try {
            String action = intent.getAction();
            if (action == null) {
                return START_STICKY;
            }
            switch (action) {
                case ACTION_START_TIMER:
                    startTimer(spHelper.getSleepTime());
                    break;
                case ACTION_STOP_TIMER:
                    stopTimer();
                    break;
                case ACTION_PLAY :
                    startNewRadio();
                    break;
                case ACTION_TOGGLE :
                    togglePlay();
                    break;
                case ACTION_SEEKTO :
                    long seekPosition = intent.getLongExtra("seekto", 0L);
                    seekTo(seekPosition);
                    break;
                case ACTION_STOP :
                    stop(intent);
                    break;
                case ACTION_PREVIOUS :
                    handlePrevious();
                    break;
                case ACTION_NEXT :
                    handleNext();
                    break;
                default :
                    break;
            }
        } catch (Exception e) {
            return START_STICKY;
        }
        return START_STICKY;
    }

    private void handlePrevious() {
        if (NetworkUtils.isConnected(this)) {
            navigateToRadio(false);
            exoPlayer.seekToDefaultPosition(Callback.getPlayPos());
        } else {
            Toast.makeText(getApplicationContext(), getResources().getString(R.string.err_internet_not_connected), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleNext() {
        if (NetworkUtils.isConnected(this)) {
            navigateToRadio(true);
            exoPlayer.seekToDefaultPosition(Callback.getPlayPos());
        } else {
            Toast.makeText(getApplicationContext(), getResources().getString(R.string.err_internet_not_connected), Toast.LENGTH_SHORT).show();
        }
    }

    private void createNoti() {
        int notificationId = 111111;
        int channelImportance = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                ? NotificationManager.IMPORTANCE_HIGH
                : NotificationManager.IMPORTANCE_DEFAULT;

        notificationManager = new PlayerNotificationManager.Builder(this, notificationId, getResources().getString(R.string.app_name))
                .setNotificationListener(notificationListener)
                .setMediaDescriptionAdapter(descriptionAdapter)
                .setChannelImportance(channelImportance)
                .setSmallIconResourceId(R.drawable.ic_audio_track)
                .setChannelDescriptionResourceId(R.string.app_name)
                .setNextActionIconResourceId(R.drawable.ic_skip_next)
                .setPreviousActionIconResourceId(R.drawable.ic_skip_previous)
                .setPlayActionIconResourceId(R.drawable.ic_play)
                .setPauseActionIconResourceId(R.drawable.ic_pause)
                .setChannelNameResourceId(R.string.app_name)
                .build();

        notificationManager.setPlayer(exoPlayer);
        notificationManager.setPriority(NotificationCompat.PRIORITY_MAX);

        notificationManager.setUsePlayPauseActions(true);
        notificationManager.setUseFastForwardAction(false);
        notificationManager.setUseRewindAction(false);
        notificationManager.setUseNextAction(true);
        notificationManager.setUsePreviousAction(true);
        notificationManager.setUseStopAction(true);
        notificationManager.setUseNextActionInCompactView(true);
        notificationManager.setUsePreviousActionInCompactView(true);

        MediaSessionCompat.Token compatToken = mMediaSession.getSessionToken();
        MediaSession.Token frameworkToken = (MediaSession.Token) compatToken.getToken();
        notificationManager.setMediaSessionToken(frameworkToken);

        updateNotiImage();
    }

    PlayerNotificationManager.NotificationListener notificationListener = new PlayerNotificationManager.NotificationListener() {
        @Override
        public void onNotificationPosted(int notificationId, @NonNull Notification notification, boolean ongoing) {
            if (ongoing) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
                } else {
                    startForeground(notificationId, notification);
                }
            }
        }
    };

    PlayerNotificationManager.MediaDescriptionAdapter descriptionAdapter = new PlayerNotificationManager.MediaDescriptionAdapter() {
        @NonNull
        @Override
        public CharSequence getCurrentContentTitle(@NonNull Player player) {
            int playPos = player.getCurrentMediaItemIndex();
            if (playPos != Callback.getPlayPos()){
                changePlayerPlayPos(playPos);
            }
            return Callback.getArrayListPlay().get(Callback.getPlayPos()).getRadioTitle();
        }

        @Nullable
        @Override
        public PendingIntent createCurrentContentIntent(@NonNull Player player) {
            Intent notificationIntent = new Intent(PlayerService.this, LauncherActivity.class);
            notificationIntent.setAction(Intent.ACTION_MAIN);
            notificationIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            notificationIntent.putExtra("isnoti", true);
            return PendingIntent.getActivity(PlayerService.this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
        }

        @Nullable
        @Override
        public CharSequence getCurrentContentText(@NonNull Player player) {
            if (Callback.getArrayListPlay() == null || Callback.getPlayPos() < 0) {
                return "";
            }
            return Callback.getArrayListPlay().get(Callback.getPlayPos()).getCategoryName();
        }

        @Nullable
        @Override
        public Bitmap getCurrentLargeIcon(@NonNull Player player, @NonNull PlayerNotificationManager.BitmapCallback callback) {
            callbackBitmap = callback;
            return bitmap;
        }
    };

    private final MediaSessionCompat.Callback mediaSessionCallback = new MediaSessionCompat.Callback() {
        @Override
        public void onPlay() {
            startNewRadio();
        }

        @Override
        public void onPause() {
            togglePlay();
        }

        @Override
        public void onStop() {
            stop(new Intent(PlayerService.this, PlayerService.class));
        }

        @Override
        public void onSkipToNext() {
            navigateToRadio(true);
        }

        @Override
        public void onSkipToPrevious() {
            navigateToRadio(false);
        }

        @Override
        public void onSeekTo(long pos) {
            seekTo(pos);
        }
    };

    @Override
    public void onPlaybackStateChanged(int playbackState) {
        Player.Listener.super.onPlaybackStateChanged(playbackState);
        updatePlaybackState(playbackState, exoPlayer != null && exoPlayer.getPlayWhenReady());
        if (playbackState == Player.STATE_READY) {
            exoPlayer.play();
            if (Boolean.TRUE.equals(isNewSong)) {
                isNewSong = false;
                Callback.setIsPlayed(true);
                setBuffer(false);
                GlobalBus.getBus().postSticky(Callback.getArrayListPlay().get(Callback.getPlayPos()));
                updateSessionMetadata();
                if (notificationManager == null) {
                    createNoti();
                } else {
                    updateNotiImage();
                }
            }
            if (Callback.getIsPlayed() && buffering){
                buffering = false;
                GlobalBus.getBus().postSticky(new MessageEvent(false, "buffering"));
            }
        } else if (playbackState == Player.STATE_BUFFERING) {
            if (Boolean.TRUE.equals(Callback.getIsPlayed())){
                buffering = true;
                GlobalBus.getBus().postSticky(new MessageEvent(true, "buffering"));
            }
        } else if (playbackState == Player.STATE_ENDED) {
            navigateToRadio(true);
        }
    }

    @Override
    public void onIsPlayingChanged(boolean isPlaying) {
        Player.Listener.super.onIsPlayingChanged(isPlaying);
        changePlayPause(isPlaying);
        updatePlaybackState(exoPlayer != null ? exoPlayer.getPlaybackState() : Player.STATE_IDLE, isPlaying);
        if (isPlaying) {
            if (!mWakeLock.isHeld()) {
                mWakeLock.acquire(60000);
            }
            return;
        }
        if (mWakeLock.isHeld()) {
            mWakeLock.release();
        }
        isRecord();
    }

    @Override
    public void onPlayerError(@NonNull PlaybackException error) {
        Player.Listener.super.onPlayerError(error);
        Toast.makeText(getApplicationContext(), "Failed : " + error.getErrorCodeName(), Toast.LENGTH_SHORT).show();
        exoPlayer.setPlayWhenReady(false);
        setBuffer(false);
        changePlayPause(false);
        isRecord();
    }

    @Override
    public void onMediaMetadataChanged(@NonNull MediaMetadata mediaMetadata) {
        Player.Listener.super.onMediaMetadataChanged(mediaMetadata);
    }

    @Override
    public void onPositionDiscontinuity(@NonNull Player.PositionInfo oldPosition, @NonNull Player.PositionInfo newPosition, int reason) {
        Player.Listener.super.onPositionDiscontinuity(oldPosition, newPosition, reason);
    }

    private void startNewRadio() {
        isNewSong = true;
        setBuffer(true);
        isRecord();
        try {

            dataSourceFactory = new DefaultHttpDataSource.Factory()
                    .setAllowCrossProtocolRedirects(true)
                    .setKeepPostFor302Redirects(true)
                    .setUserAgent(Util.getUserAgent(getApplicationContext(), "VoxRadioApp"));

            if (Callback.getIsNewAdded() || exoPlayer.getMediaItemCount() == 0
                    || Callback.getPlayPos() >= exoPlayer.getMediaItemCount()) {
                loadMultipleMedia();
            }
            exoPlayer.seekToDefaultPosition(Callback.getPlayPos());
            exoPlayer.prepare();
            exoPlayer.setPlayWhenReady(true);
            addRecent();
            updateSessionMetadata();
        } catch (Exception e) {
            Log.e(TAG, "Error startNewSong", e);
        }
    }

    private void addRecent() {
        try {
            if (Callback.getIsRadio() && !Callback.getArrayListPlay().isEmpty()) {
                if (Boolean.FALSE.equals(Callback.getArrayListPlay().get(Callback.getPlayPos()).getIsPremium())){
                    dbHelper.addToRecent(Callback.getArrayListPlay().get(Callback.getPlayPos()).getId());
                } else {
                    if (spHelper.getIsSubscribed()){
                        dbHelper.addToRecent(Callback.getArrayListPlay().get(Callback.getPlayPos()).getId());
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error addToRecent", e);
        }
    }

    private void loadMultipleMedia() {
        List<MediaSource> mediaItemsSource = new ArrayList<>();
        String description = "Media description for item ";
        for (ItemRadio playerItem : Callback.getArrayListPlay()) {
            MediaSource sampleSource;
            MediaMetadata metadata = new MediaMetadata.Builder()
                    .setTitle(playerItem.getRadioTitle())
                    .setSubtitle(playerItem.getCategoryName())
                    .setDescription(description + playerItem.getRadioTitle())
                    .build();
            String url = playerItem.getRadioUrl();
            if (url.contains(".m3u8")) {
                MediaItem mediaItem = new MediaItem.Builder().setUri(playerItem.getRadioUrl()).setMediaMetadata(metadata).build();
                sampleSource = new HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem);
            } else if (url.contains(".m3u") || url.contains("yp.shoutcast.com/sbin/tunein-station.m3u?id=")) {
                url = ParserM3UToURL.parse(url, "m3u");
                MediaItem mediaItem = new MediaItem.Builder().setUri(url).setMediaMetadata(metadata).build();
                sampleSource = new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem);
            } else if (url.contains(".pls") || url.contains("listen.pls?sid=") || url.contains("yp.shoutcast.com/sbin/tunein-station.pls?id=")) {
                url = ParserM3UToURL.parse(url, "pls");
                MediaItem mediaItem = new MediaItem.Builder().setUri(url).setMediaMetadata(metadata).build();
                sampleSource = new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem);
            } else {
                MediaItem mediaItem = new MediaItem.Builder().setUri(url).setMediaMetadata(metadata).build();
                sampleSource = new ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem);
            }
            mediaItemsSource.add(sampleSource);
        }

        exoPlayer.setMediaSources(mediaItemsSource);
    }

    private void togglePlay() {
        exoPlayer.setPlayWhenReady(!exoPlayer.getPlayWhenReady());
        changePlayPause(exoPlayer.getPlayWhenReady());
        isRecord();
    }

    private void navigateToRadio(boolean isNext) {
        isNewSong = true;
        setBuffer(true);
        int currentPosition = Callback.getPlayPos();
        int playlistSize = Callback.getArrayListPlay().size();
        if (playlistSize > 0) {
            if (isNext) {
                Callback.setPlayPos((currentPosition + 1) % playlistSize); // Wrap around
            } else {
                Callback.setPlayPos((currentPosition > 0) ? currentPosition - 1 : playlistSize - 1);
            }
            handlePlayback();
        } else {
            Log.e(TAG, "Playlist is empty. Cannot navigate to the next radio.");
        }
    }

    private void handlePlayback() {
        if (spHelper.getIsSubscribed()) {
            playOrStartNewRadio();
        } else {
            if (Boolean.TRUE.equals(Callback.getArrayListPlay().get(Callback.getPlayPos()).getIsPremium())) {
                if (spHelper.getRewardCredit() > 0) {
                    spHelper.useRewardCredit(1);
                    playOrStartNewRadio();
                } else {
                    navigateToRadio(true);
                }
            } else {
                playOrStartNewRadio();
            }
        }
    }

    private void playOrStartNewRadio() {
        if (exoPlayer.getMediaItemCount() != 0) {
            exoPlayer.setPlayWhenReady(true);
            return;
        }
        startNewRadio();
    }

    private void seekTo(long seek) {
        exoPlayer.seekTo((int) seek);
    }

    private void changePlayPause(Boolean flag) {
        try {
            changeEqualizer();
            GlobalBus.getBus().postSticky(new MessageEvent(flag, "playicon"));
            PlayerWidgetProvider.notifyWidgets(this);
            updateSessionMetadata();
        } catch (Exception e) {
            Log.e(TAG, "Error changePlayPause", e);
        }
    }

    private void updateNotiImage() {
        new AsyncTaskExecutor<String, String, String>() {
            @Override
            protected void onPostExecute(String s) {
                // this method is empty
            }

            @Override
            protected String doInBackground(String strings) {
                try {
                    if(Boolean.TRUE.equals(Callback.getIsRadio())) {
                        ApplicationUtil.responsePost(Callback.API_URL, helper.getAPIRequest(Method.METHOD_SINGLE_RADIO,0,
                                Callback.getArrayListPlay().get(Callback.getPlayPos()).getId(),"",
                                "","","","","","", "",
                                "","", "", null)
                        );
                    }
                    getBitmapFromURL(Callback.getArrayListPlay().get(Callback.getPlayPos()).getImage());
                    return "1";
                } catch (Exception e) {
                    return "0";
                }
            }
        }.execute();
    }

    private void setBuffer(Boolean isBuffer) {
        if (Boolean.FALSE.equals(isBuffer)) {
            changeEqualizer();
        }
        GlobalBus.getBus().postSticky(new MessageEvent(isBuffer, "buffer"));
    }

    private void changeEqualizer() {
        GlobalBus.getBus().postSticky(new ItemCat("", "", null));
    }

    private void updatePlaybackState(int exoState, boolean isPlaying) {
        if (mMediaSession == null || playbackStateBuilder == null) {
            return;
        }
        int state;
        switch (exoState) {
            case Player.STATE_BUFFERING:
                state = PlaybackStateCompat.STATE_BUFFERING;
                break;
            case Player.STATE_READY:
                state = isPlaying ? PlaybackStateCompat.STATE_PLAYING : PlaybackStateCompat.STATE_PAUSED;
                break;
            case Player.STATE_ENDED:
                state = PlaybackStateCompat.STATE_STOPPED;
                break;
            case Player.STATE_IDLE:
            default:
                state = PlaybackStateCompat.STATE_STOPPED;
                break;
        }
        long position = exoPlayer != null ? exoPlayer.getCurrentPosition() : 0;
        playbackStateBuilder.setState(state, position, isPlaying ? 1f : 0f);
        mMediaSession.setPlaybackState(playbackStateBuilder.build());
    }

    private void updateSessionMetadata() {
        try {
            if (mMediaSession == null || Callback.getArrayListPlay() == null || Callback.getArrayListPlay().isEmpty()) {
                return;
            }
            int playPos = Callback.getPlayPos();
            if (playPos < 0 || playPos >= Callback.getArrayListPlay().size()) {
                return;
            }
            ItemRadio current = Callback.getArrayListPlay().get(playPos);
            MediaMetadataCompat.Builder builder = new MediaMetadataCompat.Builder()
                    .putString(MediaMetadataCompat.METADATA_KEY_TITLE, current.getRadioTitle())
                    .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, current.getCategoryName());
            if (bitmap != null) {
                builder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, bitmap);
            }
            mMediaSession.setMetadata(builder.build());
        } catch (Exception e) {
            Log.e(TAG, "Error updateSessionMetadata", e);
        }
    }

    public static Bitmap getCurrentBitmap() {
        if (playerService == null) {
            return null;
        }
        return playerService.bitmap;
    }

    public void changePlayerPlayPos(int playPos) {
        addRecent();
        try {
            Callback.setPlayPos(playPos);
            GlobalBus.getBus().postSticky(Callback.getArrayListPlay().get(Callback.getPlayPos()));
            if (notificationManager != null) {
                updateNotiImage();
            }
            PlayerWidgetProvider.notifyWidgets(this);
            changeEqualizer();
            updateSessionMetadata();
        } catch (Exception e) {
            Log.e(TAG, "Error changePlayerPlayPos", e);
        }
    }

    private void getBitmapFromURL(String src) {
        try {
            URL url = new URL(src);
            InputStream input;
            if (src.contains("https://")) {
                HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                input = connection.getInputStream();
            } else {
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                input = connection.getInputStream();
            }
            bitmap = BitmapFactory.decodeStream(input);
            if (callbackBitmap != null) {
                callbackBitmap.onBitmap(bitmap);
            }
            updateSessionMetadata();
        } catch (IOException e) {
            Log.e(TAG, "Error getBitmapFromURL", e);
        }
    }

    BroadcastReceiver onCallIncome = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, @NonNull Intent intent) {
            try {
                String a = intent.getStringExtra(TelephonyManager.EXTRA_STATE);
                if (a != null && exoPlayer.getPlayWhenReady()
                        && (a.equals(TelephonyManager.EXTRA_STATE_OFFHOOK)
                        || a.equals(TelephonyManager.EXTRA_STATE_RINGING))) {
                    exoPlayer.setPlayWhenReady(false);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error onCallIncome", e);
            }
        }
    };

    BroadcastReceiver onHeadPhoneDetect = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                if (exoPlayer.getPlayWhenReady()) {
                    togglePlay();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error onHeadPhoneDetect", e);
            }
        }
    };

    AudioManager.OnAudioFocusChangeListener onAudioFocusChangeListener = focusChange -> {
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT){
            try {
                if (exoPlayer.getPlayWhenReady()) {
                    togglePlay();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error onAudioFocusChangeListener", e);
            }
        }
    };

    private class NotificationReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, @NonNull Intent intent) {
            String action = intent.getAction();
            if (action == null) {
                return;
            }
            switch (Objects.requireNonNull(intent.getAction())) {
                case PlayerNotificationManager.ACTION_PREVIOUS :
                    navigateToRadio(false);
                    break;
                case PlayerNotificationManager.ACTION_NEXT :
                    navigateToRadio(true);
                    break;
                case PlayerNotificationManager.ACTION_STOP :
                    stop(intent);
                    break;
                default:
                    break;
            }
        }
    }

    @NonNull
    private IntentFilter addIntentFilter() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(PlayerNotificationManager.ACTION_PREVIOUS);
        intentFilter.addAction(PlayerNotificationManager.ACTION_NEXT);
        intentFilter.addAction(PlayerNotificationManager.ACTION_NEXT);
        intentFilter.addAction(PlayerNotificationManager.ACTION_STOP);
        return intentFilter;
    }

    private void stop(Intent intent) {
        try {
            if (Boolean.TRUE.equals(new SPHelper(this).getIsSleepTimeOn())) {
                spHelper.setSleepTime(false, 0, 0);
            }
            Callback.setIsPlayed(false);
            exoPlayer.setPlayWhenReady(false);
            changePlayPause(false);
            exoPlayer.stop();
            exoPlayer.release();
            exoPlayer = null;
            isRecord();
            updatePlaybackState(Player.STATE_IDLE, false);
        } catch (Exception e) {
            Log.e(TAG, "Error stop", e);
        }

        try {
            if (mMediaSession != null) {
                mMediaSession.setActive(false);
            }
            mAudioManager.abandonAudioFocus(onAudioFocusChangeListener);
            mAudioManager.unregisterMediaButtonEventReceiver(componentName);
            unregisterReceiver(onCallIncome);
            unregisterReceiver(onHeadPhoneDetect);
        } catch (Exception e) {
            Log.e(TAG, "Error Receiver AudioManager", e);
        }

        try {
            stopService(intent);
            stopForeground(true);
            stopSelf();
        } catch (Exception e) {
            Log.e(TAG, "Error stop", e);
        }
    }

    @Override
    public void onDestroy() {
        try {
            if (notificationManager != null) {
                notificationManager.setPlayer(null);
                notificationManager = null;
            }

            try {
                isRecord();
                Callback.setIsPlayed(false);
                try {
                    mAudioManager.abandonAudioFocus(onAudioFocusChangeListener);
                    mAudioManager.unregisterMediaButtonEventReceiver(componentName);
                    unregisterReceiver(onCallIncome);
                    unregisterReceiver(onHeadPhoneDetect);
                } catch (Exception e) {
                    Log.e(TAG, LOG_ERROR_ON_DESTROY, e);
                }
                stopForeground(true);
                stopSelf();
            } catch (Exception e) {
                Log.e(TAG, LOG_ERROR_ON_DESTROY, e);
            }

            unregisterReceiver(notificationReceiver);
            if (mWakeLock.isHeld()) {
                mWakeLock.release();
            }
            if (mMediaSession != null) {
                mMediaSession.release();
            }
            dbHelper.close();
            playerService = null;
        } catch (Exception e) {
            Log.e(TAG, LOG_ERROR_ON_DESTROY, e);
        }
        super.onDestroy();
    }

    private void isRecord(){
        if (AudioRecorder.isRecording()){
            AudioRecorder.stopRecording();
        }
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        try {
            if (!exoPlayer.getPlayWhenReady())
                stopForeground(true);
        } catch (Exception e) {
            Log.e(TAG, "Error onTaskRemoved", e);
        }
    }

    @Nullable
    @Override
    public BrowserRoot onGetRoot(@NonNull String clientPackageName, int clientUid, @Nullable Bundle rootHints) {
        return new BrowserRoot(MEDIA_ROOT_ID, null);
    }

    @Override
    public void onLoadChildren(@NonNull String parentId, @NonNull Result<List<MediaBrowserCompat.MediaItem>> result) {
        result.sendResult(new ArrayList<>());
    }
}
