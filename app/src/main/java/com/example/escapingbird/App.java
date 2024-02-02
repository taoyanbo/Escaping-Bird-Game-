/*
 * Copyright (c) 2012-2016 Arne Schwabe
 * Distributed under the GNU GPL v2 with additional terms. For full terms see the file doc/LICENSE.txt
 */
package com.example.escapingbird;
import android.app.Activity;
import android.app.Application;

import android.app.Application.ActivityLifecycleCallbacks;

import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.Lifecycle.Event;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Build;

import android.os.Bundle;
import android.os.Handler;
import android.util.ArraySet;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

//import com.freeapp.henvpn.BuildConfig;
import com.cleversolutions.ads.AdCallback;
import com.cleversolutions.ads.AdStatusHandler;
import com.cleversolutions.ads.AdType;
import com.cleversolutions.ads.Audience;
import com.cleversolutions.ads.CASAppOpen;
import com.cleversolutions.ads.ConsentFlow;
import com.cleversolutions.ads.LoadAdCallback;
import com.cleversolutions.ads.MediationManager;
import com.cleversolutions.ads.android.CAS;
import com.example.escapingbird.BuildConfig;



import org.jetbrains.annotations.NotNull;








public class App extends Application implements Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {
    public static boolean isStart;
    public static int connection_status = 0;
    public static boolean hasFile = false;
    public static boolean abortConnection = false;
    public static long CountDown;
    public static boolean ShowDailyUsage = true;
    public static String device_id;
    public static long device_created;
    public static final String CHANNEL_ID = "COM.FREEAPP.ESCAPINGBIRD";
    NotificationManager manager;

    private AppOpenAdManager appOpenAdManager;
    public static final String TAG = "CAS Sample";
    private Activity currentActivity;
    private static Context context;
    public static MediationManager adManager;
    public static Context getAppContext() {
        return context;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();


/*
        SharedPreferences sp_settings = getSharedPreferences("settings_data", 0);
        device_id = sp_settings.getString("device_id", "NULL");

        if(device_id.equals("NULL")){
            device_id = getUniqueKey();
            SharedPreferences.Editor Editor = sp_settings.edit();
            Editor.putString("device_id", device_id);
            Editor.putString("device_created", String.valueOf(System.currentTimeMillis()));
            Editor.apply();

        }
*/

        context = getApplicationContext();
        //load google ad from config file.
      //  loadGooglePlaceIds();

        //SPUtils.getInstance().put(BaseConstants.Settings.KEY_ENABLE_ADS_DEBUG_MODE, true);
        //SPUtils.getInstance().put(BaseConstants.PrefKeys.KEY_ADS_GLOBAL_DEBUG, true);

        this.registerActivityLifecycleCallbacks(this);

        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);


        // Set Ads Settings
        CAS.settings.setDebugMode(false);
        CAS.settings.setTaggedAudience(Audience.NOT_CHILDREN);

        // Set Manual loading mode to disable auto requests
        //CAS.settings.setLoadingMode(LoadingManagerMode.Manual);

        // Initialize SDK
        adManager = CAS.buildManager()
                .withManagerId(BuildConfig.APPLICATION_ID)
                .withAdTypes(AdType.Banner, AdType.Interstitial, AdType.Rewarded)
                .withTestAdMode(false)
                .withConsentFlow(
                        new ConsentFlow(true)
                                .withDismissListener(status -> {
                                    Log.d(TAG, "Consent Flow dismissed");
                                })
                )
                .withCompletionListener(config -> {
                    if (config.getError() == null) {
                        Log.d(TAG, "Ad manager initialized");
                    } else {
                        Log.d(TAG, "Ad manager initialization failed: " + config.getError());
                    }
                })
                .initialize(this);

/*
    // Try get last initialized MediationManager
    MediationManager initializedManager = CAS.getManager();
    if (initializedManager == null)
    // Replace demo to own identifier of MediationManager
    appOpenAd = CASAppOpen.create("demo");
        else
    appOpenAd = CASAppOpen.create(initializedManager);
*/
        appOpenAdManager = new AppOpenAdManager();



    }

    public void loadAppOpenAd(Activity activity)
    {
        appOpenAdManager.AppOpenAdInit();
        appOpenAdManager.loadAd(activity);

    }
    private void createNotificationChannel() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel serviceChannel = new NotificationChannel(
                        CHANNEL_ID,
                        "COMFREEAPPVPN",
                        NotificationManager.IMPORTANCE_LOW
                );

                serviceChannel.setSound(null, null);
                manager = getSystemService(NotificationManager.class);
                manager.createNotificationChannel(serviceChannel);
            }
        } catch (Exception e){
            //Log.e("error", e.getStackTrace()[0].getMethodName());
        }
    }
/*
    private String getUniqueKey() {
        Calendar now = Calendar.getInstance();
        int year = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH);
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);
        int second = now.get(Calendar.SECOND);
        int millis = now.get(Calendar.MILLISECOND);
        String Time = String.format("%d%02d%02d%02d%02d%02d%03d", year, month, day, hour, minute, second, millis);
       // String Time = getResources().getString(R.string.get_time, year, month, day, hour, minute, second, millis);

        String str_api = String.valueOf(android.os.Build.VERSION.SDK_INT); // API
        String str_model=  String.valueOf(Build.MODEL); // Model
        String str_manufacturer = String.valueOf(Build.MANUFACTURER); // Manufacturer
        String version;
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            version = pInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            version = "00";
        }

        Log.e("key", Time + str_manufacturer+str_api+str_model+version);
        return Time + str_manufacturer+str_api+str_model+version;
    }
*/
    /** ActivityLifecycleCallback methods. */
    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        // An ad activity is started when an ad is showing, which could be AdActivity class from Google
        // SDK or another activity class implemented by a third party mediation partner. Updating the
        // currentActivity only when an ad is not showing will ensure it is not an ad activity, but the
        // one that shows the ad.
        if (!appOpenAdManager.isShowingAd) {
           currentActivity = activity;
        }
    }


    /** LifecycleObserver method that shows the app open ad when the app moves to foreground. */
    /*
    @OnLifecycleEvent(Event.ON_START)
    protected void onMoveToForeground() {
        // Show the ad (if available) when the app moves to foreground.
        appOpenAdManager.showAdIfAvailable(currentActivity);
    }
*/
    @Override
    public void onStart(LifecycleOwner owner) {
        // Your code to be executed when the onStart lifecycle event is triggered
        // This method will be called when the associated LifecycleOwner (Activity or Fragment) reaches the onStart state.
        // Show the ad (if available) when the app moves to foreground.
        appOpenAdManager.showAdIfAvailable(currentActivity);
    }



    @Override
    public void onActivityResumed(@NonNull Activity activity) {}

    @Override
    public void onActivityPaused(@NonNull Activity activity) {}

    @Override
    public void onActivityStopped(@NonNull Activity activity) {}

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {}



    /**
     * Shows an app open ad.
     *
     * @param activity the activity that shows the app open ad
     * @param onShowAdCompleteListener the listener to be notified when an app open ad is complete
     */
    public void showAdIfAvailable(
            @NonNull Activity activity,
            @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
        // We wrap the showAdIfAvailable to enforce that other classes only interact with MyApplication
        // class.
        appOpenAdManager.showAdIfAvailable(activity, onShowAdCompleteListener);
    }

    public boolean isAdAvailable()
    {
       // return false;
        return appOpenAdManager.isAdAvailable();
    }

    /**
     * Interface definition for a callback to be invoked when an app open ad is complete
     * (i.e. dismissed or fails to show).
     */
    public interface OnShowAdCompleteListener {
        void onShowAdComplete();
    }

    /** Inner class that loads and shows app open ads. */
    private class AppOpenAdManager {

        private static final String LOG_TAG = "AppOpenAdManager";
        private static final String AD_UNIT_ID = "ca-app-pub-3082674050515622/1237427726";
        //private AppOpenAd appOpenAd = null;
        CASAppOpen appOpenAd = null;
        private boolean isShowingAd = false;
        private boolean appOpenAdVisible = false;
       // private boolean loadingAppResInProgress = false;
        /** Keep track of the time an app open ad is loaded to ensure you don't show an expired ad. */
       // private long loadTime = 0;

        private int adLoadRetryCount = 0; // Counter to keep track of retries
        private int maxAdLoadRetries = 1; // Maximum number of retries allowed
        /** Constructor. */
        public AppOpenAdManager() {
/*
            // Try get last initialized MediationManager
            MediationManager initializedManager = CAS.getManager();


            if (initializedManager == null)
                // Replace demo to own identifier of MediationManager
                appOpenAd = CASAppOpen.create(BuildConfig.APPLICATION_ID);
            else
                appOpenAd = CASAppOpen.create(initializedManager);
*/
        }

        public void AppOpenAdInit() {
            // Try get last initialized MediationManager
            MediationManager initializedManager = CAS.getManager();


            if (initializedManager == null)
                // Replace demo to own identifier of MediationManager
                appOpenAd = CASAppOpen.create(BuildConfig.APPLICATION_ID);
            else
                appOpenAd = CASAppOpen.create(initializedManager);

        }

        /**
         * Load an ad.
         *
         * @param context the context of the activity that loads the ad
         */
        private void loadAd(Context context) {
            // Have unused ad, no need to fetch another.
            if (appOpenAd == null || isAdAvailable()) {
                return;
            }

            // Load the Ad
            appOpenAd.loadAd(
                    context,
                    getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE,
                    new LoadAdCallback() {
                        @Override
                        public void onAdLoaded() {
                           // if (!loadingAppResInProgress)
                            //    return;

                           // Log.d(SampleApplication.TAG, "App Open Ad loaded");

                            appOpenAdVisible = true;
                            //appOpenAd.show(SampleAppOpenAd.this);
                        }

                        @Override
                        public void onAdFailedToLoad(@NotNull com.cleversolutions.ads.AdError adError) {
                           // if (!loadingAppResInProgress)
                            //    return;

                            Log.e("YANBO", "App Open Ad failed to load: " + adError.getMessage());

                          //  startNextActivity();
                        }
                    }
            );
        }

        /** Check if ad was loaded more than n hours ago. */
        /*
        private boolean wasLoadTimeLessThanNHoursAgo(long numHours) {
            long dateDifference = (new Date()).getTime() - loadTime;
            long numMilliSecondsPerHour = 3600000;
            return (dateDifference < (numMilliSecondsPerHour * numHours));
        }
*/
        /** Check if ad exists and can be shown. */
        private boolean isAdAvailable() {
            // Ad references in the app open beta will time out after four hours, but this time limit
            // may change in future beta versions. For details, see:
            // https://support.google.com/admob/answer/9341964?hl=en
            return appOpenAdVisible /* && wasLoadTimeLessThanNHoursAgo(4)*/;
        }

        /**
         * Show the ad if one isn't already showing. Call this method if you want to go back to the
         * activity that shows the ad upon its completion.
         *
         * @param activity the activity that shows the app open ad
         */
        private void showAdIfAvailable(@NonNull final Activity activity) {
            showAdIfAvailable(
                    activity,
                    new OnShowAdCompleteListener() {
                        @Override
                        public void onShowAdComplete() {
                            // Empty because the user will go back to the activity that shows the ad.
                        }
                    });
        }

        /**
         * Show the ad if one isn't already showing.
         *
         * @param activity the activity that shows the app open ad
         * @param onShowAdCompleteListener the listener to be notified when an app open ad is complete
         */
        private void showAdIfAvailable(
                @NonNull final Activity activity,
                @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
            // If the app open ad is already showing, do not show the ad again.
            if (isShowingAd) {
                Log.d(LOG_TAG, "The app open ad is already showing.");
                onShowAdCompleteListener.onShowAdComplete();
                return;
            }

            // If the app open ad is not available yet, invoke the callback then load the ad.
            if (!isAdAvailable()) {
                Log.d(LOG_TAG, "The app open ad is not ready yet.");
                onShowAdCompleteListener.onShowAdComplete();
                loadAd(activity);
                return;
            }

            Log.d(LOG_TAG, "Will show ad.");

            // Handle fullscreen callback events
            appOpenAd.setContentCallback(new AdCallback() {
                @Override
                public void onShown(@NotNull AdStatusHandler adStatusHandler) {
                   // Log.d(SampleApplication.TAG, "App Open Ad shown");
                }

                @Override
                public void onShowFailed(@NotNull String message) {
                   // Log.d(SampleApplication.TAG, "App Open Ad show failed: " + message);
                    isShowingAd = false;

                    onShowAdCompleteListener.onShowAdComplete();
                    loadAd(activity);
                    appOpenAdVisible = false;

                }

                @Override
                public void onClosed() {
                   // Log.d(SampleApplication.TAG, "App Open Ad closed");
                    isShowingAd = false;
                    appOpenAdVisible = false;
                   // startNextActivity();
                    onShowAdCompleteListener.onShowAdComplete();
                    loadAd(activity);
                }

                @Override
                public void onClicked() {
                    // Not used
                }

                @Override
                public void onComplete() {
                    // Not used
                }
            });


            isShowingAd = true;
            appOpenAd.show(activity);
        }
    }
}
