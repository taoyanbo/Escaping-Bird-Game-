package com.example.escapingbird.activity;

import static com.example.escapingbird.Config.adsNetwork;
import static com.example.escapingbird.Config.setUserBestScore;
import static com.example.escapingbird.Config.userAchievementsUrl;
import static com.example.escapingbird.Config.userPointsUrl;
import static com.example.escapingbird.Config.userProfile;
import static com.example.escapingbird.utils.Tools.closeProgressBar;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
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
import com.example.escapingbird.App;
import com.example.escapingbird.BuildConfig;
import com.example.escapingbird.MainActivity;
import com.example.escapingbird.R;
import com.example.escapingbird.utils.Constants;
import com.example.escapingbird.utils.DecodeUtils;
import com.example.escapingbird.utils.Tools;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;

public class GameOverActivity extends AppCompatActivity  {
    TextView txtScoreOver, txtBestScore;
    Button playAgain, goHome;
    SharedPreferences sharedPreferences;
    int bestScore, points;
  //  private RewardedAd mRewardedAd;
    private String email, password;
    SharedPreferences prefs;
   // private InterstitialAd mInterstitialAd;
   // private MaxInterstitialAd maxInterstitialAd;
   // private int retryAttempt;
    MediationManager adManager;
    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        DisplayMetrics dm = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(dm);
        Constants.SCREEN_WIDTH = dm.widthPixels;
        Constants.SCREEN_HEIGHT = dm.heightPixels;
        setContentView(R.layout.activity_game_over);

        // init views
        initViews();

        adManager = Objects.requireNonNull(App.adManager);
            // Init Admob Ads
          //  initAdmobAds();
            setBannerAds();
          //  setInterAds();
           // setRewardedAd();



        prefs = this.getSharedPreferences("User", Context.MODE_PRIVATE);
        email = prefs.getString("userEmail", "");
        password = prefs.getString("userPassword", "");

        // get points from intent
        points = getIntent().getExtras().getInt("points");
        txtScoreOver.setText(getString(R.string.score) + " " + points); // set points to text view

        Tools.setAnimationBtn(getApplicationContext(), playAgain, 1);

        playAgain.setOnClickListener(v -> {
            Tools.goToActivity(getApplicationContext(), MainActivity.class);
        });

        goHome.setOnClickListener(v ->{
          //  Tools.goToActivity(getApplicationContext(), MainActivity.class);

           // if (adsNetwork.equals("admob")) {
                showInterstitial();
          //  }
        });

       // checkAchievements();

       // Tools.openProgressBar(GameOverActivity.this);


            showRewardsAs();




    }

    public void restart(View view){
        Intent intent=new Intent(GameOverActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    public void exit(View view){
        finish(); // exit
    }

    private void initViews(){
        playAgain = findViewById(R.id.playAgain);
        goHome = findViewById(R.id.goHome);
        txtScoreOver = findViewById(R.id.txt_score_over);
        txtBestScore = findViewById(R.id.txt_best_score);
    }

    private void setBannerAds()
    {
        /*
        AdView mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

         */
        CASBannerView bannerView = findViewById(R.id.bannerView);
        bannerView.setManager(adManager);
    }

    private void showRewardsAs()
    {
        /*
        if (mRewardedAd != null) {
            Activity activityContext = GameOverActivity.this;
            mRewardedAd.show(activityContext, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    // Handle the reward.
                    Log.d("TAG", "The user earned the reward.");
                }
            });
        } else {
            Log.d("TAG", "The rewarded ad wasn't ready yet.");
        }

         */
        AdCallback callback = new AdCallback() {
            @Override
            public void onShown(@NonNull AdStatusHandler ad) {
                // Called when ad is shown.
            }

            @Override
            public void onShowFailed(@NonNull String message) {
                // Called when ad fails to show.
                //new SendRequest().execute();
            }

            @Override
            public void onClicked() {
                // Called when a click is recorded for an ad.
            }

            @Override
            public void onComplete() {
                // Called when ad is completed
                Log.d("Sample", "The user earned the reward.");
                new SendRequest().execute();
            }

            @Override
            public void onClosed() {
                // Called when ad is dismissed
            }
        };

        if (adManager.isRewardedAdReady())
            adManager.showRewardedAd(GameOverActivity.this, callback);
        else {
           // Tools.openProgressBar(GameOverActivity.this);

          //  new SendRequest().execute();
        }
    }

    public static String buildPublicParams(String url, String email, String password,
                                           String points, boolean encode) {
       // String uuid = UUIDUtils.getUUIDFromExternalStorage();
        StringBuilder sb = new StringBuilder();
       // sb.append(extras);
        sb.append(TextUtils.concat("email=", email));
        sb.append(TextUtils.concat("&password=", password));
        sb.append(TextUtils.concat("&points=", points));
        sb.append(TextUtils.concat("&ver=",  String.valueOf(BuildConfig.VERSION_CODE)));

        String s = sb.toString();
        String result;
        if (encode) {
            result = url + "?v=" + DecodeUtils.xCode(s);
           // Logger.i("url encode = " + result + "\nqueryString = " + s);
            return result;
        }
        result = url + "?" + s;
        //Logger.i("url = " + result);
        return result;
    }

    public class SendRequest extends AsyncTask<String, Void, String> {

        protected void onPreExecute() {
        }

        protected String doInBackground(String... arg0) {

            try {
                String strUrl = buildPublicParams(userPointsUrl, email,password, String.valueOf(points),true);
                Log.e("YANBO",strUrl);
                URL url = new URL(strUrl);

/*
                URL url = new URL(userPointsUrl);

                JSONObject postDataParams = new JSONObject();
                postDataParams.put("email", email);
                postDataParams.put("password", password);
                postDataParams.put("points", points);
                Log.e("params", postDataParams.toString());
*/
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(15000 /* milliseconds */);
                conn.setConnectTimeout(15000 /* milliseconds */);
                conn.setRequestMethod("GET");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(os, StandardCharsets.UTF_8));
               // writer.write(getPostDataString(postDataParams));

                writer.flush();
                writer.close();
                os.close();

                int responseCode = conn.getResponseCode();

                if (responseCode == HttpsURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuffer sb = new StringBuffer("");
                    String line = "";

                    while ((line = in.readLine()) != null) {
                        sb.append(line);
                        break;
                    }
                    in.close();
                    return sb.toString();
                } else {
                    Log.e("YANBO", new String("false : " + responseCode));
                    return new String("false : " + responseCode);
                }
            } catch (Exception e) {
                Log.e("YANBO", e.getMessage());
                return new String("Exception: " + e.getMessage());
            }
        }

        @Override
        protected void onPostExecute(String result) {

            Pattern pattern2 = Pattern.compile("M1(.*?)M2");
            Matcher matcher2 = pattern2.matcher(result);

            if (matcher2.find()) {

            }

            if (result.contains("Sorry, your email or password is incorrect")) {
                Intent intent = new Intent(GameOverActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }



           // closeProgressBar();
            new SendRequest3().execute();
        }
    }

    public class SendRequest2 extends AsyncTask<String, Void, String> {

        protected void onPreExecute(){}

        protected String doInBackground(String... arg0) {

            try{
                URL url = new URL(setUserBestScore);

                JSONObject postDataParams = new JSONObject();
                postDataParams.put("email", email);
                postDataParams.put("bestScore", bestScore);
                Log.e("params",postDataParams.toString());

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(15000 /* milliseconds */);
                conn.setConnectTimeout(15000 /* milliseconds */);
                conn.setRequestMethod("POST");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(os, StandardCharsets.UTF_8));
                writer.write(getPostDataString(postDataParams));

                writer.flush();
                writer.close();
                os.close();

                int responseCode=conn.getResponseCode();

                if (responseCode == HttpsURLConnection.HTTP_OK)
                {
                    BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuffer sb = new StringBuffer("");
                    String line = "";

                    while((line = in.readLine()) != null)
                    {
                        sb.append(line);
                        break;
                    }
                    in.close();
                    return sb.toString();
                }
                else {
                    return new String("false : "+responseCode);
                }
            }
            catch(Exception e){
                return new String("Exception: " + e.getMessage());
            }
        }

        @Override
        protected void onPostExecute(String result) {

            //Toast.makeText(getApplicationContext(), "r:" + result, Toast.LENGTH_LONG).show();
        }
    }

    public class SendRequest3 extends AsyncTask<String, Void, String> {

        protected void onPreExecute(){}

        protected String doInBackground(String... arg0) {

            try{
                URL url = new URL(userProfile);

                JSONObject postDataParams = new JSONObject();
                postDataParams.put("email", email);
                postDataParams.put("password", password);
                Log.e("params",postDataParams.toString());

                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(15000 /* milliseconds */);
                conn.setConnectTimeout(15000 /* milliseconds */);
                conn.setRequestMethod("POST");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(os, StandardCharsets.UTF_8));
                writer.write(getPostDataString(postDataParams));

                writer.flush();
                writer.close();
                os.close();

                int responseCode=conn.getResponseCode();

                if (responseCode == HttpsURLConnection.HTTP_OK)
                {
                    BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuffer sb = new StringBuffer("");
                    String line = "";

                    while((line = in.readLine()) != null)
                    {
                        sb.append(line);
                        break;
                    }
                    in.close();
                    return sb.toString();
                }
                else {
                    return new String("false : "+responseCode);
                }
            }
            catch(Exception e){
                return new String("Exception: " + e.getMessage());
            }
        }

        @SuppressLint("SetTextI18n")
        @Override
        protected void onPostExecute(String result) {
            //Toast.makeText(getApplicationContext(), "r:" + result, Toast.LENGTH_LONG).show();

            Pattern pattern = Pattern.compile("B1(.*?)B2");
            Matcher matcher = pattern.matcher(result);

            if (matcher.find())
            {
                int theBestScore = Integer.parseInt(matcher.group(1));

                if (points > theBestScore)
                {
                    bestScore = points;
                    txtBestScore.setText(getString(R.string.best_score) + ": " + bestScore);
                    new SendRequest2().execute();
                }
                else {
                    txtBestScore.setText(getString(R.string.best_score) + ": " + theBestScore);
                }

            }
        }
    }

    public String getPostDataString(JSONObject params) throws Exception {

        StringBuilder result = new StringBuilder();
        boolean first = true;

        Iterator<String> itr = params.keys();

        while (itr.hasNext()) {

            String key = itr.next();
            Object value = params.get(key);

            if (first)
                first = false;
            else
                result.append("&");

            result.append(URLEncoder.encode(key, "UTF-8"));
            result.append("=");
            result.append(URLEncoder.encode(value.toString(), "UTF-8"));

        }
        return result.toString();
    }

    private void checkAchievements()
    {
        if (points >= 1000)
        {
            sendRequest("1");
        }
        if (points >= 3000) {
            sendRequest("2");
        }
        if (points >= 5000) {
            sendRequest("3");
        }
    }
    public void sendRequest(String achID)
    {
        RequestQueue MyRequestQueue = Volley.newRequestQueue(this);
        StringRequest MyStringRequest = new StringRequest(Request.Method.POST, userAchievementsUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response)
            {
                Log.e("SetAchievementsResponse", response);
            }
        }, error -> {
            //This code is executed if there is an error.
            Toast.makeText(getApplicationContext(), "error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            //closeProgressBar();
        }) {
            protected Map<String, String> getParams() {
                Map<String, String> MyData = new HashMap<>();
                MyData.put("email", email);
                MyData.put("action", "Set");
                MyData.put("achID", achID);
                return MyData;
            }
        };

        MyRequestQueue.add(MyStringRequest);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Tools.goToActivity(getApplicationContext(), MainActivity.class);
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
                //Toast.makeText(MainActivity.this, getString(R.string.no_ad_available),Toast.LENGTH_LONG).show();
                Tools.goToActivity(getApplicationContext(), MainActivity.class);
            }

            @Override
            public void onClicked() {

            }

            @Override
            public void onComplete() {

            }

            @Override
            public void onClosed() {
                //Intent intent = new Intent(MainActivity.this , GameActivity.class);
                //startActivity(intent);
                //finish();
                Tools.goToActivity(getApplicationContext(), MainActivity.class);
            }
        };

      //  if (adManager.isInterstitialReady())
       //     adManager.showInterstitial(this, contentCallback);
     //   else {
            Tools.goToActivity(getApplicationContext(), MainActivity.class);
      //  }
    }






}
