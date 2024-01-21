package com.example.escapingbird.activity;

import static com.example.escapingbird.Config.privacyPolicyUrl;
import static com.example.escapingbird.Config.websiteHomeUrl;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.example.escapingbird.BuildConfig;
import com.example.escapingbird.MainActivity;
import com.example.escapingbird.R;
import com.example.escapingbird.utils.Constants;
import com.example.escapingbird.utils.Tools;

public class AboutActivity extends AppCompatActivity {

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        DisplayMetrics dm = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(dm);
        Constants.SCREEN_WIDTH = dm.widthPixels;
        Constants.SCREEN_HEIGHT = dm.heightPixels;
        setContentView(R.layout.activity_about);

        setToolbar();

        TextView appVersion = findViewById(R.id.app_verion);
        appVersion.setText("" + BuildConfig.VERSION_NAME);
    }

    private void setToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        TextView toolbarTitle = findViewById(R.id.toolbar_title);
        toolbarTitle.setText(R.string.toolbar_about);
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(false);
        actionBar.setDisplayShowTitleEnabled(false);
    }

    public void websiteClick(View view)
    {
        Intent pp = new Intent(Intent.ACTION_VIEW);
        pp.setData(Uri.parse(websiteHomeUrl));
        startActivity(pp);
    }

    public void tandClick(View view)
    {
        Intent pp = new Intent(Intent.ACTION_VIEW);
        pp.setData(Uri.parse(privacyPolicyUrl));
        startActivity(pp);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Tools.goToActivity(this, MainActivity.class);
    }
}