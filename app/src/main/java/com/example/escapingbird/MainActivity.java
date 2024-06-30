package com.example.escapingbird;

import static com.example.escapingbird.Config.adsNetwork;
import static com.example.escapingbird.Config.userProfile;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
//import com.applovin.mediation.MaxAd;
//import com.applovin.mediation.MaxAdListener;
//import com.applovin.mediation.MaxError;
//import com.applovin.mediation.ads.MaxAdView;
//import com.applovin.mediation.ads.MaxInterstitialAd;
//import com.applovin.sdk.AppLovinSdk;
//import com.applovin.sdk.AppLovinSdkConfiguration;
import com.cleversolutions.ads.AdCallback;
import com.cleversolutions.ads.AdPaidCallback;
import com.cleversolutions.ads.AdStatusHandler;
import com.cleversolutions.ads.MediationManager;
import com.cleversolutions.ads.android.CASBannerView;
import com.example.escapingbird.activity.AboutActivity;
import com.example.escapingbird.activity.AchievementsActivity;
import com.example.escapingbird.activity.FeedbackActivity;
import com.example.escapingbird.activity.GameActivity;
import com.example.escapingbird.activity.LatestWithActivity;
import com.example.escapingbird.activity.LeaderboardActivity;
import com.example.escapingbird.activity.MyWalletActivity;
import com.example.escapingbird.activity.SplashActivity;
import com.example.escapingbird.game.GameView;
import com.example.escapingbird.utils.Constants;
import com.example.escapingbird.utils.Tools;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.tasks.Task;
import com.ibrahimodeh.entextlib.enText;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.UpdateAvailability;


public class MainActivity extends AppCompatActivity  {

    private Button shareBtn, rateBtn, aboutBtn, playBtn, withdrawalBtn, latestWithdrawalBtn, feedbackBtn, achievementsBtn, btnLeaderboard;
    private TextView pointsTxt;
    String email ,password;
    SharedPreferences prefs;
  //  private InterstitialAd mInterstitialAd;
    private ActivityResultLauncher<Intent> activityLauncher;
    private static final int REQUEST_CODE = 1;
    private static final int IMMEDIATE_UPDATE_REQUEST_CODE = 123;
    MediationManager adManager;
    private AppUpdateManager appUpdateManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        DisplayMetrics dm = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(dm);
        Constants.SCREEN_WIDTH = dm.widthPixels;
        Constants.SCREEN_HEIGHT = dm.heightPixels;
        setContentView(R.layout.activity_main);

        initViews(); // Initialize Views

        appUpdateManager = AppUpdateManagerFactory.create(this);

        // Check for an update
        checkForAppUpdate();

        // Init Admob Ads
        adManager = Objects.requireNonNull(App.adManager);
        initAdmobAds();
        setInterAds(); // Interstitial Ads

        if (ContextCompat.checkSelfPermission(this,
                android.Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            // No explanation needed, we can request the permission.
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION},
                    100);
        }

        // Initialize ActivityResultLauncher
        activityLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK) {
                            Intent data = result.getData();
                            if (data != null) {
                                String resultValue = data.getStringExtra("result_key");
                                // Do something with the resultValue
                                pointsTxt.setText(resultValue);
                                try {
                                    Constants.totalPoints = Integer.valueOf(resultValue);

                                } catch (NumberFormatException e) {
                                    System.out.println("Invalid integer input");
                                }
                            }
                        }
                    }
                });


        prefs = getSharedPreferences("User", Context.MODE_PRIVATE);
        email = prefs.getString("userEmail", "");
        password = prefs.getString("userPassword", "");

        // Start Button Animation
        Tools.setAnimationBtn(this, playBtn, 1);
        Tools.setAnimationBtn(this, rateBtn, 2);
        Tools.setAnimationBtn(this,shareBtn, 2);
        Tools.setAnimationBtn(this,aboutBtn, 2);


        playBtn.setOnClickListener(v -> {
            // show interstitial ads

                showInterstitial();


        });

        btnLeaderboard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DeluxeSlotActivity.class);
            //Intent intent = new Intent(MainActivity.this, LeaderboardActivity.class);
            //startActivity(intent);
            activityLauncher.launch(intent);
        });

        withdrawalBtn.setOnClickListener(v->
        {
            Intent intent = new Intent(MainActivity.this, MyWalletActivity.class);
            startActivity(intent);
        });

        latestWithdrawalBtn.setOnClickListener(v->
        {
            Intent intent = new Intent(MainActivity.this, LatestWithActivity.class);
            startActivity(intent);
        });

        achievementsBtn.setOnClickListener(v->
        {
            Intent intent = new Intent(MainActivity.this, AchievementsActivity.class);
            startActivity(intent);
        });

        feedbackBtn.setOnClickListener(v->
        {

            Intent intent = new Intent(MainActivity.this, FeedbackActivity.class);
            startActivity(intent);
        });

        aboutBtn.setOnClickListener(v->
        {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        rateBtn.setOnClickListener(v->
        {
            Tools.rateAction(this);
        });

        shareBtn.setOnClickListener(v->
        {
            Tools.shareAction(this);
        });

        setVolley();
    }

    private void initViews()
    {
        shareBtn = findViewById(R.id.share_btn);
        rateBtn = findViewById(R.id.rate_btn);
        aboutBtn = findViewById(R.id.about_btn);
        pointsTxt = findViewById(R.id.points_txt);
        playBtn = findViewById(R.id.btn_play);
        withdrawalBtn = findViewById(R.id.withdrawal_btn);
        latestWithdrawalBtn = findViewById(R.id.latestWithdrawal_btn);
        feedbackBtn = findViewById(R.id.feedback_btn);
        achievementsBtn = findViewById(R.id.achievements_btn);
        btnLeaderboard = findViewById(R.id.btn_leaderboard);
    }

    public void setVolley()
    {
        RequestQueue MyRequestQueue = Volley.newRequestQueue(this);
        StringRequest MyStringRequest = new StringRequest(Request.Method.POST, userProfile, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Pattern pattern = Pattern.compile("M1(.*?)M2");
                Matcher matcher = pattern.matcher(response);

                if (matcher.find())
                {
                    String strPoints = String.valueOf(matcher.group(1));
                    pointsTxt.setText(strPoints);
                    try {
                        Constants.totalPoints = Integer.valueOf(strPoints);

                    } catch (NumberFormatException e) {
                        System.out.println("Invalid integer input");
                    }
                }
                if (response.contains(enText.encText("3-81-80-86-67-69-86-93-79-71")))
                {
                    finish();
                    Toast.makeText(MainActivity.this, enText.encText("-82-78-71-67-85-71-93-69-81-80-86-67-69-86-93-79-71-93-72-81-84-93-86-74-75-85-93-71-84-84-81-84"), Toast.LENGTH_LONG).show();
                }
                if (response.equals("0"))
                {
                    Tools.customDialog(MainActivity.this, getString(R.string.account_blocked), getString(R.string.account_blocked_msg));
                }
                if (response.equals(enText.encText("-14-81-86-93-22-71-84-75-72-75-71-70")))
                {
                    Tools.customDialog(MainActivity.this, enText.encText("-14-81-86-93-22-71-84-75-72-75-71-70"), enText.encText("-25-81-87-84-93-1-82-82-93-75-85-93-14-81-86-93-22-71-84-75-72-75-71-70-29-93-91-81-87-93-79-87-85-86-93-88-71-84-75-72-91-93-75-86-93-72-84-81-79-93-91-81-87-84-93-67-70-79-75-80-93-82-67-80-71-78-30"));
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                //This code is executed if there is an error.
                Toast.makeText(MainActivity.this, "error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        }) {
            protected Map<String, String> getParams() {
                Map<String, String> MyData = new HashMap<String, String>();
                MyData.put("email", email);
                MyData.put("password", password);
                return MyData;
            }
        };

        MyRequestQueue.add(MyStringRequest);
    }


    boolean doubleBackToExitPressedOnce = false;

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();

            finishAffinity();
            System.exit(0);
            return;
        }

        this.doubleBackToExitPressedOnce = true;
        Toast.makeText(this, getString(R.string.press_back_exit), Toast.LENGTH_SHORT).show();

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {

            @Override
            public void run() {
                doubleBackToExitPressedOnce = false;
            }
        }, 2000);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // If the update is downloaded but not installed, restart the update
        appUpdateManager.getAppUpdateInfo().addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                try {
                    appUpdateManager.startUpdateFlowForResult(
                            appUpdateInfo,
                            this,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                            IMMEDIATE_UPDATE_REQUEST_CODE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                }
            }
        });
     }

    private void checkForAppUpdate() {
        Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();

        appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                // Request the update
                try {
                    appUpdateManager.startUpdateFlowForResult(
                            appUpdateInfo,
                            this,
                            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                            IMMEDIATE_UPDATE_REQUEST_CODE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                }
            }
        });
    }
    private void initAdmobAds()
    {
        /*
        MobileAds.initialize(this, initializationStatus -> {
        });
        AdView mAdView = findViewById(R.id.adView);
        @SuppressLint("VisibleForTests")
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);
        */
        CASBannerView bannerView = findViewById(R.id.bannerView);
        bannerView.setManager(adManager);
    }

    private void setInterAds()
    {
        /*
        AdRequest adRequest = new AdRequest.Builder().build();

        InterstitialAd.load(this,getString(R.string.admob_interstitial_id), adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        mInterstitialAd = interstitialAd;
                        Log.i("TAG", "onAdLoaded");

                        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback(){
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                // Called when fullscreen content is dismissed.
                                Log.d("TAG", "The ad was dismissed.");
                                Intent intent = new Intent(MainActivity.this, GameActivity.class);
                                startActivity(intent);
                                finish();
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError adError) {
                                // Called when fullscreen content failed to show.
                                Log.d("TAG", "The ad failed to show.");
                            }

                            @Override
                            public void onAdShowedFullScreenContent() {
                                mInterstitialAd = null;
                                Log.d("TAG", "The ad was shown.");
                            }
                        });
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        Log.i("TAG", loadAdError.getMessage());
                        mInterstitialAd = null;
                    }
                });

        */
    }


    private void showInterstitial() {
        AdCallback contentCallback = new AdPaidCallback() {
            @Override
            public void onShown(@NonNull AdStatusHandler adStatusHandler) {

            }

            @Override
            public void onAdRevenuePaid(@NonNull AdStatusHandler adStatusHandler) {

            }

            @Override
            public void onShowFailed(@NonNull String s) {
                Toast.makeText(MainActivity.this, getString(R.string.no_ad_available),Toast.LENGTH_LONG).show();
                //Intent intent = new Intent(MainActivity.this , GameActivity.class);
               // startActivity(intent);
                //finish();
            }

            @Override
            public void onClicked() {

            }

            @Override
            public void onComplete() {

            }

            @Override
            public void onClosed() {
                 Intent intent = new Intent(MainActivity.this , GameActivity.class);
                 startActivity(intent);
                 finish();
            }
        };

        if (adManager.isInterstitialReady())
            adManager.showInterstitial(this, contentCallback);
       else {
            Toast.makeText(MainActivity.this, getString(R.string.no_ad_available),Toast.LENGTH_LONG).show();
            // Intent intent = new Intent(MainActivity.this , GameActivity.class);
            //  startActivity(intent);
            //finish();
        }
    }






    private void showDialogNewUpdate()
    {
        AlertDialog.Builder build = new AlertDialog.Builder(MainActivity.this);
        //build.setIcon(R.drawable.ic_update);
        build.setTitle(getString(R.string.new_version));
        build.setMessage(getString(R.string.new_update_msg));

        build.setCancelable(false);

        build.setPositiveButton(getString(R.string.close), new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which){
                dialog.cancel();
                finish();
                System.exit(0);
            }
        });

        build.setNegativeButton(getString(R.string.update), new DialogInterface.OnClickListener(){
            @Override
            public void onClick(DialogInterface dialog, int which){
                dialog.cancel();
                finish();
                try {
                    Uri uri = Uri.parse("market://details?id=" + getPackageName());
                    Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(goToMarket);
                } catch (ActivityNotFoundException e) {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName())));
                }
            }
        });

        AlertDialog olustur = build.create();
        olustur.show();
    }

}