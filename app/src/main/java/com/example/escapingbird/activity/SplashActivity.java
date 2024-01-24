package com.example.escapingbird.activity;

import static com.example.escapingbird.Config.appUpdate;

import androidx.appcompat.app.AppCompatActivity;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import androidx.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.escapingbird.App;
import com.example.escapingbird.BuildConfig;
import com.example.escapingbird.MainActivity;
import com.example.escapingbird.R;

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
import java.util.Iterator;

import javax.net.ssl.HttpsURLConnection;
import com.cleveradssolutions.adapters.AudienceNetworkSettings;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private ImageView logo;
    private String userEmail, userPassword;
    SharedPreferences prefs;
    TextView textApp;
    private ProgressBar progressBar;
    private LinearLayout lytNoConnection;
    private static final long COUNTER_TIME = 6;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Full Screen
        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);

        // init Views
        initViews();

        Animation myanim = AnimationUtils.loadAnimation(this, R.anim.floating_up);
        textApp.startAnimation(myanim);

        runAnimation();

        //set for CAS.ai ad
        SharedPreferences sharedPreferences =
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        sharedPreferences.edit().putInt("gad_has_consent_for_cookies", 0).apply();

        AudienceNetworkSettings.setDataProcessingOptions( new String[] {"LDU"}, 1, 1000 );


        prefs = this.getSharedPreferences("User", Context.MODE_PRIVATE);
        userEmail = prefs.getString("userEmail", "");
        userPassword = prefs.getString("userPassword", "");


        Application application = getApplication();
        ((App) application).loadAppOpenAd(this);

        if (isConnectingToInternet(SplashActivity.this)) {

            //start timer to load ad.
            createTimer(COUNTER_TIME);
        } else {
            showNoInterNet();
        }

        /*
        int splashTimeOut = 2500;
        new Handler().postDelayed(() ->
        {
            if (isConnectingToInternet(SplashActivity.this)) {
                //new SendRequest().execute();
                getTheData();
            } else {
                showNoInterNet();
            }

        }, splashTimeOut);
*/

        lytNoConnection.setOnClickListener(v ->
        {
            progressBar.setVisibility(View.VISIBLE);
            lytNoConnection.setVisibility(View.GONE);

            new Handler().postDelayed(() ->
            {
                if (isConnectingToInternet(SplashActivity.this)) {
                    getTheData();
                } else {
                    progressBar.setVisibility(View.GONE);
                    lytNoConnection.setVisibility(View.VISIBLE);
                }
            }, 1000);
        });
    }

    private void initViews() {
        logo = findViewById(R.id.app_logo);
        textApp = findViewById(R.id.textApp);
        progressBar = findViewById(R.id.progress_bar);
        lytNoConnection = findViewById(R.id.lyt_no_connection);
    }

    private void runAnimation(){
        ValueAnimator vAnimator = ObjectAnimator.ofFloat(logo, "translationY", 50f);
        vAnimator.setDuration(1000);
        vAnimator.setRepeatMode(ValueAnimator.REVERSE);
        vAnimator.setRepeatCount(ValueAnimator.INFINITE);

        ValueAnimator vAnimator2 = ObjectAnimator.ofFloat(logo, "translationY", 50f);
        vAnimator2.setDuration(1000);
        vAnimator2.setRepeatMode(ValueAnimator.REVERSE);
        vAnimator2.setRepeatCount(ValueAnimator.INFINITE);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(vAnimator,vAnimator2);
        set.setStartDelay(0);

        set.start();
    }

    private void getTheData() {
        if (userEmail.isEmpty() || userPassword.isEmpty()) {
            Intent intent = new Intent(SplashActivity.this, WelcomeActivity.class);
            startActivity(intent);
            finish();
        } else {
            Intent i = new Intent(SplashActivity.this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        }
    }

    private void showNoInterNet() {
        logo.setVisibility(View.GONE);

        progressBar.setVisibility(View.GONE);
        lytNoConnection.setVisibility(View.VISIBLE);

    }

    private void createTimer(long seconds) {

        CountDownTimer countDownTimer =
                new CountDownTimer(seconds * 1000, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {

                        Application application = getApplication();
                        if ( ((App) application).isAdAvailable())
                        {
                            // if got appdetail and ad available , cancel the time
                            cancel();
                            onFinish();

                        }

                    }

                    @Override
                    public void onFinish() {


                        Application application = getApplication();



                        if (!((App) application).isAdAvailable())
                        {
                            getTheData();
                            return;
                        }
                        // Show the app open ad.
                        ((App) application)
                                .showAdIfAvailable(
                                        SplashActivity.this,
                                        new App.OnShowAdCompleteListener() {
                                            @Override
                                            public void onShowAdComplete() {
                                                getTheData();
                                            }
                                        });
                    }
                };
        countDownTimer.start();
    }

    public static boolean isConnectingToInternet(Context context) {
        ConnectivityManager connectivity =
                (ConnectivityManager) context.getSystemService(
                        Context.CONNECTIVITY_SERVICE);
        if (connectivity != null) {
            NetworkInfo[] info = connectivity.getAllNetworkInfo();
            if (info != null)
                for (int i = 0; i < info.length; i++)
                    if (info[i].getState() == NetworkInfo.State.CONNECTED) {
                        return true;
                    }
        }
        return false;
    }

    @SuppressLint("StaticFieldLeak")
    public class SendRequest extends AsyncTask<String, Void, String> {

        protected void onPreExecute(){}

        protected String doInBackground(String... arg0) {

            try{
                URL url = new URL(appUpdate);

                String versionName = BuildConfig.VERSION_NAME;
                JSONObject postDataParams = new JSONObject();
                postDataParams.put("versionName", versionName);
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

            if (result.equals("No Update"))
            {
                getTheData();
            }
            else {
                //showDialogNewUpdate();
            }
        }
    }

    public String getPostDataString(JSONObject params) throws Exception {
        StringBuilder result = new StringBuilder();
        boolean first = true;

        Iterator<String> itr = params.keys();

        while(itr.hasNext()){

            String key= itr.next();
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


}