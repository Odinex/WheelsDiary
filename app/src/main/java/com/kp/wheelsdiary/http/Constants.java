package com.kp.wheelsdiary.http;

import com.kp.wheelsdiary.BuildConfig;

public final class Constants {
    private static final String BASE_URL = BuildConfig.API_BASE_URL;
    public static final String REGISTER = BASE_URL + "/public/users/register";
    public static final String LOGIN = BASE_URL + "/public/users/login";
    public static final String WHEELTASKS_BY_USER_ID = BASE_URL + "/tasks/userId";
    public static final String WHEELTASKS_BY_USER_ID_AND_WHEEL_ID = BASE_URL + "/tasks/ids";
    public static final String WHEELTASK_BY_ID = BASE_URL + "/tasks/id";
    public static final String SAVE_UPDATE_DELETE_WHEELTASK = BASE_URL + "/tasks";
    public static final String WHEELS_BY_USER_ID = BASE_URL + "/wheels/userId";
    public static final String SAVE_UPDATE_DELETE_WHEEL = BASE_URL + "/wheels";

}
