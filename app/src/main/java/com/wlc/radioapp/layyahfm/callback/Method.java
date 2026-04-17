package com.wlc.radioapp.layyahfm.callback;

public class Method {

    private Method() {
        throw new IllegalStateException("Utility class");
    }

    public static final String LOGIN_TYPE_NORMAL = "Normal";
    public static final String LOGIN_TYPE_GOOGLE = "Google";

    public static final String METHOD_APP_DETAILS = "app_details";
    public static final String METHOD_LOGIN = "user_login";
    public static final String METHOD_REGISTER = "user_register";
    public static final String METHOD_PROFILE = "user_profile";
    public static final String METHOD_ACCOUNT_DELETE = "account_delete";
    public static final String METHOD_EDIT_PROFILE = "edit_profile";
    public static final String METHOD_USER_IMAGES_UPDATE = "user_images_update";
    public static final String METHOD_FORGOT_PASSWORD = "forgot_pass";
    public static final String METHOD_NOTIFICATION = "get_notification";
    public static final String METHOD_REMOVE_NOTIFICATION = "remove_notification";

    public static final String METHOD_HOME = "get_home";
    public static final String METHOD_HOME_DETAILS = "home_collections";
    public static final String METHOD_LATEST = "get_latest";
    public static final String METHOD_MOST_VIEWED = "get_trending_radio";
    public static final String METHOD_RADIO_RECENT = "get_recent_radio";
    public static final String METHOD_CAT = "cat_list";
    public static final String METHOD_SINGLE_RADIO = "single_radio";
    //  RadioByActivity
    public static final String METHOD_RADIO_BY_BANNER = "banner_radio";
    public static final String METHOD_POST_BY_FAV = "get_favourite";
    public static final String METHOD_RADIO_BY_CAT = "cat_radio";
    public static final String METHOD_RADIO_BY_COU = "cou_radio";

    public static final String METHOD_REPORT = "post_report";
    public static final String METHOD_GET_RATINGS = "get_rating";
    public static final String METHOD_RATINGS = "post_rating";

    public static final String METHOD_COU = "cou_list";
    public static final String METHOD_PODCASTS = "podcasts_list";
    public static final String METHOD_SUGGESTION = "post_suggest";
    public static final String METHOD_SEARCH = "get_search";
    public static final String METHOD_SEARCH_RADIO  = "get_search_radio";

    public static final String METHOD_PODCASTS_BY = "get_podcasts_by";
    public static final String METHOD_DO_FAV = "favourite_post";

    //
    public static final String METHOD_PLAN = "subscription_list";
    public static final String TRANSACTION_URL = "transaction";
}
