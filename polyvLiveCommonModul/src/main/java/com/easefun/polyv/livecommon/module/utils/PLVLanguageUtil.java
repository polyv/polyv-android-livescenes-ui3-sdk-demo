package com.easefun.polyv.livecommon.module.utils;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import android.support.annotation.RequiresApi;
import android.support.v4.os.ConfigurationCompat;
import android.util.DisplayMetrics;
import android.util.Pair;

import com.easefun.polyv.livecommon.module.modules.player.floating.PLVFloatingPlayerManager;
import com.easefun.polyv.livecommon.module.utils.rotaion.PLVOrientationManager;
import com.plv.foundationsdk.log.PLVCommonLog;
import com.plv.foundationsdk.utils.PLVAppUtils;
import com.plv.livescenes.model.PLVLiveClassDetailVO;
import com.plv.thirdpart.blankj.utilcode.util.ActivityUtils;
import com.plv.thirdpart.blankj.utilcode.util.SPUtils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * 语言切换工具
 */
public class PLVLanguageUtil {
    private static final String TAG = PLVLanguageUtil.class.getSimpleName();
    private static final String SP_KEY = "plv_language_switch_type_key";
    private static final String LANGUAGE_ZH = "zh";
    private static final boolean DISPLAY_SIMPLIFIED_FOR_TRADITIONAL = true;
    public static final int LANGUAGE_FOLLOW_SYSTEM = 0; // 跟随系统
    public static final int LANGUAGE_EN = 1; //英文
    public static final int LANGUAGE_CHINESE_SIMPLIFIED = 2; // 简体
    public static final int LANGUAGE_CHINESE_TRADITIONAL = 3; // 繁体
    public static final int LANGUAGE_JAPANESE = 4; // 日文
    public static final int LANGUAGE_KOREAN = 5; // 韩文
    private static final LinkedHashMap<Activity, UserLocaleInfo> USER_LOCALE_INFO_MAP = new LinkedHashMap<>();
    private static String lastSaveKeyOrType = "";

    private static final Map<String, Integer> LANG_MAP = new HashMap<String, Integer>() {
        {
            // 目前后台还不支持添加 日文、韩文、繁体
            put(PLVLiveClassDetailVO.LangType.LANG_TYPE_FOLLOW_SYSTEM, LANGUAGE_FOLLOW_SYSTEM);
            put(PLVLiveClassDetailVO.LangType.LANG_TYPE_ZH_CN, LANGUAGE_CHINESE_SIMPLIFIED);
            put(PLVLiveClassDetailVO.LangType.LANG_TYPE_EN, LANGUAGE_EN);
        }
    };

    public static void recreateWithLanguage(String channelId, int languageType, Activity activity) {
        String key = SP_KEY + "_" + channelId;
        lastSaveKeyOrType = key;
        UserLocaleInfo userLocaleInfo = USER_LOCALE_INFO_MAP.get(activity);
        if (userLocaleInfo != null) {
            userLocaleInfo.lastSaveKeyOrType = key;
        }
        SPUtils.getInstance().put(key, languageType);
        updateConfiguration(activity, key);
        if (PLVFloatingPlayerManager.getInstance().isFloatingWindowShowing()) {
            PLVFloatingPlayerManager.getInstance().hide();
        }
        Activity topActivity = ActivityUtils.getTopActivity();
        if (topActivity == null) {
            return;
        }
        if (topActivity.getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            PLVOrientationManager.getInstance().unlockOrientation();
            PLVOrientationManager.getInstance().setPortrait(topActivity);
        }
        activity.recreate();
    }

    public static boolean checkOverrideLanguage(String channelId, String langType) {
        int languageType = LANGUAGE_FOLLOW_SYSTEM;
        if (LANG_MAP.containsKey(langType)) {
            Integer lang = LANG_MAP.get(langType);
            languageType = lang == null ? languageType : lang;
        }
        return checkOverrideLanguage(channelId, languageType);
    }

    public static boolean checkOverrideLanguage(String channelId, int languageType) {
        String key = SP_KEY + "_" + channelId;
        int saveLanguageType = SPUtils.getInstance().getInt(key, LANGUAGE_FOLLOW_SYSTEM);
        if (saveLanguageType != LANGUAGE_FOLLOW_SYSTEM) {
            lastSaveKeyOrType = key;
            return true;
        } else {
            lastSaveKeyOrType = languageType + "";
        }
        return false;
    }

    public static Context useAttachLanguage(Context baseContext) {
        UserLocaleInfo userLocaleInfo = getLastUserLocaleInfo();
        if (userLocaleInfo == null || userLocaleInfo.userLocale == null) {
            return baseContext;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            return createConfigurationContext(baseContext, userLocaleInfo.lastSaveKeyOrType).first;
        } else {
            updateConfiguration(baseContext, userLocaleInfo.lastSaveKeyOrType);
            return baseContext;
        }
    }

    public static Context attachLanguageActivity(Context baseContext, Activity languageActivity) {
        PLVAppUtils.updateLanguageActivity(languageActivity);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
            Pair<Context, Locale> createConfigurationContext = createConfigurationContext(baseContext, lastSaveKeyOrType);
            Locale userLocale = createConfigurationContext.second;
            USER_LOCALE_INFO_MAP.put(languageActivity, new UserLocaleInfo(lastSaveKeyOrType, userLocale));
            return createConfigurationContext.first;
        } else {
            Locale userLocale = updateConfiguration(baseContext, lastSaveKeyOrType);
            USER_LOCALE_INFO_MAP.put(languageActivity, new UserLocaleInfo(lastSaveKeyOrType, userLocale));
            return baseContext;
        }
    }

    public static void detachLanguageActivity(Activity languageActivity) {
        USER_LOCALE_INFO_MAP.remove(languageActivity);
        if (USER_LOCALE_INFO_MAP.size() == 0) {
            PLVAppUtils.updateLanguageActivity(null);
        } else {
            PLVAppUtils.updateLanguageActivity(getLastDetachedActivity());
        }
    }

    public static Configuration setToConfiguration(Configuration newConfig, Activity activity) {
        activity.getResources().getConfiguration().setTo(newConfig);
        return newConfig;
    }

    public static boolean isENLanguage() {
        Locale userLocale = getLastUserLocale();
        return userLocale != null && !LANGUAGE_ZH.equals(userLocale.getLanguage());
    }

    public static Locale getLocale() {
        if (getLastUserLocale() != null) {
            return getLastUserLocale();
        }
        return Locale.SIMPLIFIED_CHINESE;
    }

    public static boolean isEqualsLanguage(int languageType) {
        Locale userLocale = getLastUserLocale();
        int currentLanguageType = LANGUAGE_FOLLOW_SYSTEM;
        if (userLocale != null) {
            currentLanguageType = getCurrentLanguageCode(userLocale);
        }
        return languageType == currentLanguageType;
    }

    private static int getCurrentLanguageCode(Locale userLocale) {
        if (userLocale != null) {
            String language = userLocale.getLanguage();
            String country = userLocale.getCountry();
            PLVCommonLog.d(TAG, "=== language: " + language +  " country: " + country);
            if (Locale.CHINESE.getLanguage().equals(language)) {
                return country.equals(Locale.TRADITIONAL_CHINESE.getCountry()) ? LANGUAGE_CHINESE_TRADITIONAL : LANGUAGE_CHINESE_SIMPLIFIED;
            } else if (Locale.ENGLISH.getLanguage().equals(language)) {
                return LANGUAGE_EN;
            } else if (Locale.JAPANESE.getLanguage().equals(language)) {
                return LANGUAGE_JAPANESE;
            } else if (Locale.KOREAN.getLanguage().equals(language)) {
                return LANGUAGE_KOREAN;
            }
        }
        return LANGUAGE_FOLLOW_SYSTEM;
    }

    private static Activity getLastDetachedActivity() {
        Activity lastDetachedActivity = null;
        Iterator<Map.Entry<Activity, UserLocaleInfo>> iterator = USER_LOCALE_INFO_MAP.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Activity, UserLocaleInfo> entry = iterator.next();
            lastDetachedActivity = entry.getKey();
        }
        return lastDetachedActivity;
    }

    private static UserLocaleInfo getLastUserLocaleInfo() {
        UserLocaleInfo lastUserLocale = null;
        Iterator<Map.Entry<Activity, UserLocaleInfo>> iterator = USER_LOCALE_INFO_MAP.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Activity, UserLocaleInfo> entry = iterator.next();
            lastUserLocale = entry.getValue();
        }
        return lastUserLocale;
    }

    private static Locale getLastUserLocale() {
        UserLocaleInfo lastUserLocale = getLastUserLocaleInfo();
        return lastUserLocale != null ? lastUserLocale.userLocale : null;
    }

    private static Locale updateConfiguration(Context context, String lastSaveKeyOrType) {
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        Locale locale = getLanguageLocale(lastSaveKeyOrType);
        PLVCommonLog.d(TAG, "PLVLanguageUtil.updateConfiguration locale:" + locale.getLanguage());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // apply locale 注意此处是setLocales
            configuration.setLocales(new LocaleList(locale));
        } else {
            // updateConfiguration
            configuration.locale = locale;
            DisplayMetrics dm = resources.getDisplayMetrics();
            resources.updateConfiguration(configuration, dm);
        }
        return locale;
    }

    // 注意此处不是Build.VERSION_CODES.N
    @RequiresApi(api = Build.VERSION_CODES.N_MR1)
    private static Pair<Context, Locale> createConfigurationContext(Context context, String lastSaveKeyOrType) {
        Configuration configuration = new Configuration();
        Locale locale = getLanguageLocale(lastSaveKeyOrType);
        PLVCommonLog.d(TAG, "PLVLanguageUtil.createConfigurationContext locale:" + locale);
        LocaleList localeList = new LocaleList(locale);
        // 注意此处setLocales
        configuration.setLocales(localeList);
        return new Pair<>(context.createConfigurationContext(configuration), locale);
    }

    private static Locale getLanguageLocale(String lastSaveKeyOrType) {
        int languageType;
        try {
            languageType = Integer.parseInt(lastSaveKeyOrType);
        } catch (Exception e) {
            languageType = SPUtils.getInstance().getInt(lastSaveKeyOrType, LANGUAGE_FOLLOW_SYSTEM);
        }
        Locale locale = Locale.SIMPLIFIED_CHINESE;
        if (languageType == LANGUAGE_FOLLOW_SYSTEM) {
            locale = getSysLocale();
            boolean displaySimplifiedForTraditional = DISPLAY_SIMPLIFIED_FOR_TRADITIONAL && (locale == null || LANGUAGE_ZH.equals(locale.getLanguage()));
            locale = displaySimplifiedForTraditional ? Locale.SIMPLIFIED_CHINESE : locale;
        } else if (languageType == LANGUAGE_EN) {
            locale = Locale.ENGLISH;
        } else if (languageType == LANGUAGE_CHINESE_SIMPLIFIED) {
            locale = Locale.SIMPLIFIED_CHINESE;
        } else if (languageType == LANGUAGE_CHINESE_TRADITIONAL) {
            locale = Locale.TRADITIONAL_CHINESE;
        } else if (languageType == LANGUAGE_JAPANESE) {
            locale = Locale.JAPAN;
        } else if (languageType == LANGUAGE_KOREAN) {
            locale = Locale.KOREA;
        }
        return locale;
    }

    private static Locale getSysLocale() {
        return ConfigurationCompat.getLocales(Resources.getSystem().getConfiguration()).get(0);
    }

    public static class UserLocaleInfo {
        public String lastSaveKeyOrType;
        public Locale userLocale;

        public UserLocaleInfo(String lastSaveKeyOrType, Locale userLocale) {
            this.lastSaveKeyOrType = lastSaveKeyOrType;
            this.userLocale = userLocale;
        }
    }
}
