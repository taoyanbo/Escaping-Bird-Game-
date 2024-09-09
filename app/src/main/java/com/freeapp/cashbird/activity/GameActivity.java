package com.freeapp.cashbird.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.cleversolutions.ads.AdCallback;
import com.cleversolutions.ads.MediationManager;
import com.freeapp.cashbird.App;
import com.freeapp.cashbird.R;
import com.freeapp.cashbird.game.GameView;
import com.freeapp.cashbird.utils.Constants;

import java.util.Objects;

public class GameActivity extends AppCompatActivity {
    MediationManager adManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        DisplayMetrics dm = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(dm);
        Constants.SCREEN_WIDTH = dm.widthPixels;
        Constants.SCREEN_HEIGHT = dm.heightPixels;
        setContentView(R.layout.activity_game);

        // init game view
        GameView gameView =new GameView(this);
        setContentView(gameView);

        adManager = Objects.requireNonNull(App.adManager);
    }


    public boolean  showInterstitial(AdCallback contentCallback)
    {

    /*
        AdCallback contentCallback = new AdPaidCallback() {
            @Override
            public void onShown(@NonNull AdStatusHandler adStatusHandler) {

            }

            @Override
            public void onAdRevenuePaid(@NonNull AdStatusHandler adStatusHandler) {

            }

            @Override
            public void onShowFailed(@NonNull String s) {
               // Toast.makeText(MainActivity.this, getString(R.string.no_ad_available),Toast.LENGTH_LONG).show();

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
               // startActivity(intent);
               // finish();
            }
        };
*/
        if (adManager.isInterstitialReady()) {
            adManager.showInterstitial(this, contentCallback);
        }
        else {
            //  Toast.makeText(MainActivity.this, getString(R.string.no_ad_available),Toast.LENGTH_LONG).show();
            return false;
        }
        return true;
    }

}
