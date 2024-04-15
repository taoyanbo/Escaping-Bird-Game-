package com.example.escapingbird;

import static com.example.escapingbird.Config.jackpotPointsUrl;
import static com.example.escapingbird.Config.jackpotUrl;
import static com.example.escapingbird.Config.userPointsUrl;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Handler;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.cleversolutions.ads.AdCallback;
import com.cleversolutions.ads.AdPaidCallback;
import com.cleversolutions.ads.AdStatusHandler;
import com.cleversolutions.ads.MediationManager;
import com.example.escapingbird.activity.GameActivity;
import com.example.escapingbird.activity.GameOverActivity;
import com.example.escapingbird.activity.LoginActivity;
import com.example.escapingbird.utils.Constants;
import com.example.escapingbird.utils.DecodeUtils;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.MobileAds;
import com.sanojpunchihewa.updatemanager.UpdateManager;
import com.sanojpunchihewa.updatemanager.UpdateManagerConstant;
import com.google.android.ump.ConsentDebugSettings;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;

public class DeluxeSlotActivity extends AppCompatActivity{
    MediationManager adManager;

    private int comboNumber = 7;
    private int coef1 = 72;
    private int coef2 = 142;
    private int coef3 = 212;
    private int position1 = 5;
    private int position2 = 5;
    private int position3 = 5;
    private int[] slot = {1, 2, 3, 4, 5, 6, 7};

    private RecyclerView rv1;
    private RecyclerView rv2;
    private RecyclerView rv3;
    private SpinnerAdapter adapter;
    private CustomLayoutManager layoutManager1;
    private CustomLayoutManager layoutManager2;
    private CustomLayoutManager layoutManager3;

    private ImageButton spinButton;
    private ImageButton plusButton;
    private ImageButton minusButton;
    private ImageView settingsButton;
    private TextView jackpot;
    private TextView myCoins;
    private TextView lines;
    private TextView bet;

    int myCoins_val;
    int bet_val;
    int jackpot_val;
    int jackpot_count_val;
    int prize_val;
    int spin;

    private boolean firstRun;

    private Game_Logic gameLogic;

    private boolean soundOn, soundOn1;
    private SharedPreferences pref;
    public MediaPlayer mp,win,bgsound;
    private int countads;
    public static final String PREFS_NAME = "FirstRun";

    private InterstitialAd mInterstitialAd;
    private boolean isRewardAdLoading = false;
    private int playmusic, playsound;
    private ImageView music_off, music_on , soundon, soundoff;

    private String email, password;
    SharedPreferences prefs;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);


        DisplayMetrics metrics = new DisplayMetrics();
        ((WindowManager) getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getMetrics(metrics);
        int densityDpi = metrics.densityDpi;

       // Toast.makeText(DeluxeSlotActivity.this, "densityDPI:" + densityDpi, Toast.LENGTH_SHORT).show();
        if (densityDpi >= 640) {
            setContentView(R.layout.activity_main_480);
            ImageView info = (ImageView)findViewById(R.id.info);
            info.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ShowInfo();
                }
            });
        }else if (densityDpi >= 560) {
            setContentView(R.layout.activity_main_560);
        }
        else if (densityDpi >= 320) {
            setContentView(R.layout.activity_main_320);
            ImageView info = (ImageView)findViewById(R.id.info);
            info.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ShowInfo();
                }
            });
        } else {
            setContentView(R.layout.activity_slots);
        }


        adManager = Objects.requireNonNull(App.adManager);
        prefs = this.getSharedPreferences("User", Context.MODE_PRIVATE);
        email = prefs.getString("userEmail", "");
        password = prefs.getString("userPassword", "");


     /*
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                LoadInterstitialAd();
            }
        }, 5000);
*/
        bgsound = MediaPlayer.create(this,R.raw.bg_music);
        bgsound.setLooping(true);
        mp = MediaPlayer.create(this, R.raw.spin);
        win = MediaPlayer.create(this, R.raw.win);

        pref = this.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
       firstRun = pref.getBoolean("firstRun", true);



        if (firstRun) {
            playmusic = 1;
            playsound = 1;

            SharedPreferences.Editor editor = pref.edit();
            editor.putBoolean("firstRun", false);
            jackpot_count_val = 0;
            editor.putInt("JackpotCount", 0);

            editor.apply();
        } else {
            playmusic= pref.getInt("music", 1);
            playsound = pref.getInt("sound", 1);
            checkmusic();
            jackpot_count_val = pref.getInt("JackpotCount", 0);
        }

        Log.d("MUSIC",String.valueOf(playmusic));



        //Initializations
        gameLogic = new Game_Logic();
        gameLogic.setMainActivity(this);
        settingsButton = findViewById(R.id.settings);
        spinButton = findViewById(R.id.spinButton);
        plusButton = findViewById(R.id.plusButton);
        minusButton = findViewById(R.id.minusButton);
        jackpot = findViewById(R.id.jackpot);
        myCoins = findViewById(R.id.myCoins);
        bet = findViewById(R.id.bet);
        adapter = new SpinnerAdapter();

        //RecyclerView settings
        rv1 = findViewById(R.id.spinner1);
        rv2 = findViewById(R.id.spinner2);
        rv3 = findViewById(R.id.spinner3);
        rv1.setHasFixedSize(true);
        rv2.setHasFixedSize(true);
        rv3.setHasFixedSize(true);


        layoutManager1 = new CustomLayoutManager(this);
        layoutManager1.setScrollEnabled(false);
        rv1.setLayoutManager(layoutManager1);
        layoutManager2 = new CustomLayoutManager(this);
        layoutManager2.setScrollEnabled(false);
        rv2.setLayoutManager(layoutManager2);
        layoutManager3 = new CustomLayoutManager(this);
        layoutManager3.setScrollEnabled(false);
        rv3.setLayoutManager(layoutManager3);

        rv1.setAdapter(adapter);
        rv2.setAdapter(adapter);
        rv3.setAdapter(adapter);
        rv1.scrollToPosition(position1);
        rv2.scrollToPosition(position2);
        rv3.scrollToPosition(position3);
        gameLogic.setJackpotWinCount(jackpot_count_val);
        setText();
        updateText();
        getJackpotPoints();

        //RecyclerView listeners
        rv1.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                switch (newState) {
                    case RecyclerView.SCROLL_STATE_IDLE:
                        rv1.scrollToPosition(gameLogic.getPosition(0));
                        layoutManager1.setScrollEnabled(false);
                }
            }
        });

        rv2.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                switch (newState) {
                    case RecyclerView.SCROLL_STATE_IDLE:
                        rv2.scrollToPosition(gameLogic.getPosition(1));
                        layoutManager2.setScrollEnabled(false);
                }
            }
        });

        rv3.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                switch (newState) {
                    case RecyclerView.SCROLL_STATE_IDLE:
                        rv3.scrollToPosition(gameLogic.getPosition(2));
                        layoutManager3.setScrollEnabled(false);
                        gameLogic.setMyCoins(myCoins_val);
                        jackpot.setText(gameLogic.getJackpot());
                        myCoins.setText(gameLogic.getMyCoins());
                        spinButton.setBackground(getResources().getDrawable(R.drawable.spin));
                        spinButton.setEnabled(true);
                        updateText();
                        if (gameLogic.getHasWon()) {
                            if(playsound == 1){
                                win.start();
                            }
                            countads ++;
                            Log.d("ADS",String.valueOf(countads));
                            if (countads == 2){
                                ShowInterstitialAd(true);
                                countads = 0;
                            }else {
                              //  LoadInterstitialAd();
                                LayoutInflater inflater = getLayoutInflater();
                                View layout = inflater.inflate(R.layout.win_splash,
                                        (ViewGroup) findViewById(R.id.win_splash));
                                TextView winCoins = layout.findViewById(R.id.win_coins);
                                winCoins.setText(String.valueOf(prize_val));
                                Toast toast = new Toast(DeluxeSlotActivity.this);
                                toast.setDuration(Toast.LENGTH_SHORT);
                                toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0);
                                toast.setView(layout);
                                toast.show();

                            }

                            gameLogic.setHasWon(false);
                        }
                }
            }
        });


        //Button listeners
        spinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bet_val = Integer.valueOf(gameLogic.getBet());
                if (myCoins_val < bet_val) {
                    Toast.makeText(DeluxeSlotActivity.this, "Your coin is not enough to play the game.", Toast.LENGTH_SHORT).show();
                    return;
                }

                spinButton.setEnabled(false);
                spinButton.setBackground(getResources().getDrawable(R.drawable.spin_disabled));

                if(playsound == 1){
                mp.start();
                }
                layoutManager1.setScrollEnabled(true);
                layoutManager2.setScrollEnabled(true);
                layoutManager3.setScrollEnabled(true);

                spin =  gameLogic.getSpinResults();

                new SendRequest().execute();

                /*
                position1 = gameLogic.getPosition(0) + coef1;
                position2 = gameLogic.getPosition(1) + coef2;
                position3 = gameLogic.getPosition(2) + coef3;
                rv1.smoothScrollToPosition(position1);
                rv2.smoothScrollToPosition(position2);
                rv3.smoothScrollToPosition(position3);

                 */
            }
        });

        plusButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(playsound == 1){
                    mp.start();
                }
                gameLogic.betUp();
                updateText();
            }
        });

        minusButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(playsound == 1){
                    mp.start();
                }
                gameLogic.betDown();
                updateText();
            }
        });

        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(playsound == 1){
                    mp.start();
                }
                ShowSettingsDialog();
            }
        });
    }

    @Override
    public void onBackPressed() {
        // Set the result and finish the activity
        Intent resultIntent = new Intent();
        resultIntent.putExtra("result_key", String.valueOf(myCoins_val));
        setResult(RESULT_OK, resultIntent);
        finish();
    }
    private void getJackpotPoints()
    {
        //here to get JackPot Points.
        new GetJackpotPoints().execute();
    }

    private void setText(){
        if(firstRun){
         myCoins_val = Constants.totalPoints;
         gameLogic.setMyCoins(myCoins_val);
         gameLogic.setBet(10);
        // gameLogic.setJackpot(0);

            SharedPreferences.Editor editor = pref.edit();
            editor.putBoolean("firstRun", false);
            editor.apply();

        }else {
        // String coins = pref.getString("coins","");
            String bet = pref.getString("bet","");
            if (bet.isEmpty())
                bet = "10";
            gameLogic.setBet(10);
           // String jackpot = pref.getString("jackpot","");
            //Log.d("COINS",coins);
            myCoins_val = Constants.totalPoints;//Integer.valueOf(coins);
            bet_val = Integer.valueOf(bet);
           // jackpot_val = Integer.valueOf(jackpot);
            gameLogic.setMyCoins(myCoins_val);
            gameLogic.setBet(bet_val);
           // gameLogic.setJackpot(jackpot_val);
        }
    }


    private void updateText() {
        jackpot.setText(gameLogic.getJackpot());
        myCoins.setText(gameLogic.getMyCoins());

        bet.setText(gameLogic.getBet());
        bet_val = Integer.valueOf(gameLogic.getBet());
        SharedPreferences.Editor editor = pref.edit();
        editor.putString("coins",gameLogic.getMyCoins());
        editor.putString("bet",gameLogic.getBet());
        editor.putString("jackpot",gameLogic.getJackpot());
        editor.apply();
    }


    private class ItemViewHolder extends RecyclerView.ViewHolder {

        ImageView pic;

        public ItemViewHolder(View itemView) {
            super(itemView);
            pic = itemView.findViewById(R.id.spinner_item);
        }
    }

    private class SpinnerAdapter extends RecyclerView.Adapter<ItemViewHolder> {

        @NonNull
        @Override
        public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater layoutInflater = LayoutInflater.from(DeluxeSlotActivity.this);
            View view = layoutInflater.inflate(R.layout.spinner_item, parent, false);
            return new ItemViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
            int i = position < 7 ? position : position % comboNumber;
            switch (slot[i]) {
                case 1:
                    holder.pic.setImageResource(R.drawable.combination_1);
                    break;
                case 2:
                    holder.pic.setImageResource(R.drawable.combination_2);
                    break;
                case 3:
                    holder.pic.setImageResource(R.drawable.combination_3);
                    break;
                case 4:
                    holder.pic.setImageResource(R.drawable.combination_4);
                    break;
                case 5:
                    holder.pic.setImageResource(R.drawable.combination_5);
                    break;
                case 6:
                    holder.pic.setImageResource(R.drawable.combination_6);
                    break;
                case 7:
                    holder.pic.setImageResource(R.drawable.combination_7);
                    break;
            }

        }

        @Override
        public int getItemCount() {
            return Integer.MAX_VALUE;
        }
    }

    private void ShowSettingsDialog() {
        final Dialog dialog;


        dialog = new Dialog(this, R.style.WinDialog);
        dialog.getWindow().setContentView(R.layout.settings);

        dialog.getWindow().setGravity(Gravity.CENTER_HORIZONTAL);
        dialog.getWindow().setBackgroundDrawableResource(R.color.transparent);



        ImageView close = (ImageView) dialog.findViewById(R.id.close);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                ShowInterstitialAd(false);
            }
        });

       music_on = (ImageView)dialog.findViewById(R.id.music_on);
        music_on.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                playmusic = 0;
                checkmusic();
                music_on.setVisibility(View.INVISIBLE);
                music_off.setVisibility(View.VISIBLE);
                SharedPreferences.Editor editor = pref.edit();
                editor.putInt("music", playmusic);
                editor.apply();
            }
        });

        music_off = (ImageView)dialog.findViewById(R.id.music_off);
        music_off.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                playmusic = 1;
                bgsound.start();
               recreate();
                dialog.show();
                music_on.setVisibility(View.VISIBLE);
                music_off.setVisibility(View.INVISIBLE);
                SharedPreferences.Editor editor = pref.edit();
                editor.putInt("music", playmusic);
                editor.apply();
            }
        });

         soundon = (ImageView)dialog.findViewById(R.id.sounds_on);
         soundon.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                playsound = 0;
                soundon.setVisibility(View.INVISIBLE);
                soundoff.setVisibility(View.VISIBLE);
                SharedPreferences.Editor editor = pref.edit();
                editor.putInt("sound", playsound);
                editor.apply();
            }
        });

        soundoff = (ImageView)dialog.findViewById(R.id.sounds_off);
        soundoff.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                playsound = 1;
                recreate();
                dialog.show();
                soundon.setVisibility(View.INVISIBLE);
                soundoff.setVisibility(View.VISIBLE);
                SharedPreferences.Editor editor = pref.edit();
                editor.putInt("sound", playsound);
                editor.apply();
            }
        });

        checkmusicdraw();
        checksounddraw();

        dialog.show();
    }

    @Override
    public void onPause() {
        super.onPause();
        bgsound.pause();
    }

    @Override
    public void onResume() {
        super.onResume();
        checkmusic();

    }


    private void checkmusic(){
        if (playmusic == 1){
            bgsound.start();
        }
        else {
            bgsound.pause();
        }

    }

    private void checkmusicdraw(){
        if (playmusic == 1){
            music_on.setVisibility(View.VISIBLE);
            music_off.setVisibility(View.INVISIBLE);
        }
        else {
            music_on.setVisibility(View.INVISIBLE);
            music_off.setVisibility(View.VISIBLE);
        }
    }

    private void checksounddraw(){
        if (playsound == 1){
            soundon.setVisibility(View.VISIBLE);
            soundoff.setVisibility(View.INVISIBLE);
        }
        else {
            soundon.setVisibility(View.INVISIBLE);
            soundoff.setVisibility(View.VISIBLE);
        }
    }

    private void ShowInfo() {
        final Dialog dialog;


        dialog = new Dialog(this, R.style.WinDialog);
        dialog.getWindow().setContentView(R.layout.info);

        dialog.getWindow().setGravity(Gravity.CENTER_HORIZONTAL);
        dialog.getWindow().setBackgroundDrawableResource(R.color.transparent);



        ImageView close = (ImageView) dialog.findViewById(R.id.close);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                ShowInterstitialAd(false);

            }
        });

        dialog.show();
    }


    private void ShowWinCoin() {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.win_splash,
                (ViewGroup) findViewById(R.id.win_splash));
        TextView winCoins = layout.findViewById(R.id.win_coins);
        winCoins.setText(gameLogic.getPrize());
        Toast toast = new Toast(DeluxeSlotActivity.this);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.CENTER_VERTICAL, 0, 0);
        toast.setView(layout);
        toast.show();
     }
    private void ShowInterstitialAd(boolean bShowWinCoin) {


        AdCallback contentCallback = new AdPaidCallback() {
            @Override
            public void onShown(@NonNull AdStatusHandler adStatusHandler) {
                if (bShowWinCoin)
                    ShowWinCoin();

            }

            @Override
            public void onAdRevenuePaid(@NonNull AdStatusHandler adStatusHandler) {

            }

            @Override
            public void onShowFailed(@NonNull String s) {
                if (bShowWinCoin)
                    ShowWinCoin();

            }

            @Override
            public void onClicked() {

            }

            @Override
            public void onComplete() {

            }

            @Override
            public void onClosed() {
                //Intent intent = new Intent(DeluxeSlotActivity.this , GameActivity.class);
               // startActivity(intent);
               // finish();
            }
        };


        if (adManager.isInterstitialReady())
            adManager.showInterstitial(this, contentCallback);
        else {
            if (bShowWinCoin)
                ShowWinCoin();
        }
    }

    public static String buildPublicParams(String url, String email, String password,
                                           String bet, String spin, boolean encode) {
        // String uuid = UUIDUtils.getUUIDFromExternalStorage();
        StringBuilder sb = new StringBuilder();
        // sb.append(extras);
        sb.append(TextUtils.concat("email=", email));
        sb.append(TextUtils.concat("&password=", password));
        sb.append(TextUtils.concat("&bet=", bet));
        sb.append(TextUtils.concat("&spin=", spin));
        sb.append(TextUtils.concat("&ver=",  String.valueOf(BuildConfig.VERSION_CODE)));

        String s = sb.toString();
        String result;
        if (encode) {
            result = url + "?v=" + DecodeUtils.xCode(s);
            // Logger.i("url encode = " + result + "\nqueryString = " + s);
            return result;
        }
        result = url + "?" + s;
       // Logger.i("url = " + result);
        return result;
    }

    public class SendRequest extends AsyncTask<String, Void, String> {

        protected void onPreExecute() {
        }

        protected String doInBackground(String... arg0) {

            try {
                String strUrl = buildPublicParams(jackpotUrl, email,password,  gameLogic.getBet(),
                        String.valueOf(spin), true);
                Log.e("YANBO",strUrl);
                URL url = new URL(strUrl);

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
                    spinButton.setBackground(getResources().getDrawable(R.drawable.spin));

                    spinButton.setEnabled(true);
                    return new String("false : " + responseCode);
                }
            } catch (Exception e) {
                spinButton.setBackground(getResources().getDrawable(R.drawable.spin));
                spinButton.setEnabled(true);
                Log.e("YANBO", e.getMessage());
                return new String("Exception: " + e.getMessage());
            }
        }

        @Override
        protected void onPostExecute(String result) {

            //echo "M1".$mocions."M2";
            //echo "W1".$win."W2";
            //echo "J1".$jackpot."J2";

            Pattern pattern = Pattern.compile("M1(.*?)M2");
            Pattern pattern2 = Pattern.compile("W1(.*?)W2");
            Pattern pattern3 = Pattern.compile("J1(.*?)J2");
            Matcher matcher = pattern.matcher(result);
            Matcher matcher2 = pattern2.matcher(result);
            Matcher matcher3 = pattern3.matcher(result);

            if (matcher.find() && matcher2.find() && matcher3.find())
            {
                myCoins_val = Integer.parseInt(matcher.group(1));
                jackpot_val = Integer.parseInt(matcher3.group(1));
                prize_val = Integer.parseInt(matcher2.group(1));
                gameLogic.setJackpot(jackpot_val);
                gameLogic.setPrize(prize_val);
            }



            position1 = gameLogic.getPosition(0) + coef1;
            position2 = gameLogic.getPosition(1) + coef2;
            position3 = gameLogic.getPosition(2) + coef3;
            rv1.smoothScrollToPosition(position1);
            rv2.smoothScrollToPosition(position2);
            rv3.smoothScrollToPosition(position3);

        }
    }








    public class GetJackpotPoints extends AsyncTask<String, Void, String> {

        protected void onPreExecute() {
        }

        protected String doInBackground(String... arg0) {

            try {

                URL url = new URL(jackpotPointsUrl);


                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setReadTimeout(15000 /* milliseconds */);
                conn.setConnectTimeout(15000 /* milliseconds */);
                conn.setRequestMethod("GET");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(os, StandardCharsets.UTF_8));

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

            Pattern pattern2 = Pattern.compile("J1(.*?)J2");
            Matcher matcher2 = pattern2.matcher(result);

            if (matcher2.find()) {

                //update jackpot points.
                jackpot_val = Integer.parseInt(matcher2.group(1));
                gameLogic.setJackpot(jackpot_val);
                jackpot.setText(gameLogic.getJackpot());
            }


        }
    }

    public  void saveJackpotWinCount(int count) {
        SharedPreferences.Editor editor = pref.edit();
        jackpot_count_val = count;
        editor.putInt("JackpotCount", count);
        editor.apply();
    }
}


