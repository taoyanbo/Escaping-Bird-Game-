package com.freeapp.cashbird.activity;

import static com.freeapp.cashbird.Config.googleSignInUrl;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.freeapp.cashbird.BuildConfig;
import com.freeapp.cashbird.MainActivity;
import com.freeapp.cashbird.R;
import com.freeapp.cashbird.utils.Constants;

import com.freeapp.cashbird.utils.DecodeUtils;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;

import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;

public class WelcomeActivity extends AppCompatActivity {

    Button loginBtn, signupBtn;
    TextView tvWelcome;

    SignInButton signInButton;
    GoogleSignInClient mGoogleSignInClient;
    private static final int RC_SIGN_IN = 1;
    private static String email, password;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        DisplayMetrics dm = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(dm);
        Constants.SCREEN_WIDTH = dm.widthPixels;
        Constants.SCREEN_HEIGHT = dm.heightPixels;
        setContentView(R.layout.activity_welcome);

        @SuppressLint("HardwareIds")
        String android_id = Settings.Secure.getString(getApplicationContext().getContentResolver(),
                Settings.Secure.ANDROID_ID);
        Constants.AndroidId = android_id;

        loginBtn = findViewById(R.id.loginBtn);
        signupBtn = findViewById(R.id.signupBtn);
        tvWelcome = findViewById(R.id.tv_welcome);

        tvWelcome.setText(getString(R.string.welcome_to) + " " + getString(R.string.app_name));

        loginBtn.setOnClickListener(v->
        {
            Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
            startActivity(intent);
        });

        signupBtn.setOnClickListener(v->
        {
            Intent intent = new Intent(getApplicationContext(), SignUpActivity.class);
            startActivity(intent);
        });

        //for google sign in
        GoogleSignInOptions gso =  new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        signInButton=(SignInButton)findViewById(R.id.sign_in_button);


        signInButton.setOnClickListener(view -> {
            // Intent intent = Auth.GoogleSignInApi.getSignInIntent(googleApiClient);
            // startActivityForResult(intent,RC_SIGN_IN);
            // if (!checkSignInStatus()) {
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);

        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleSignInResult(task);
        }
    }

    //
    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            String userEmail = account.getEmail();
            String userName = account.getDisplayName();
            String userId = account.getId();

            // Now you can use the user's email, name, and ID as needed

            Log.d("YANBO", "User Email: " + userEmail);
            Log.d("YANBO", "User Name: " + userName);
            Log.d("YANBO", "User ID: " + userId);

            // Signed in successfully, show authenticated UI.
            new SignInRequest().execute(userEmail,userName);
            // You can access the user's information using account.getEmail(), account.getDisplayName(), etc.
            //Here to sent account number to backend.. use googleSignIn.
            Toast.makeText(getApplicationContext(), userEmail + " signed in successfully", Toast.LENGTH_SHORT).show();
            //signInButton.setVisibility(View.GONE);

        } catch (ApiException e) {
            Log.w("YANBO", "signInResult:failed code=" + e.getStatusCode());
        }



    }

    public class SignInRequest extends AsyncTask<String, Void, String> {

        protected void onPreExecute() {
        }

        protected String doInBackground(String... arg0) {

            try {
                email = arg0[0];
                String name = arg0[1];
                StringBuilder sb2 = new StringBuilder();
                // sb.append(extras);
                sb2.append(TextUtils.concat("deviceinfo=", Constants.AndroidId));
                String encodedEmailAddress = URLEncoder.encode(email, "UTF-8");
                String encodedName = URLEncoder.encode(name, "UTF-8");
                sb2.append(TextUtils.concat("&email=", encodedEmailAddress));
                sb2.append(TextUtils.concat("&name=", encodedName));
                sb2.append(TextUtils.concat("&ver=",  String.valueOf(BuildConfig.VERSION_CODE)));
                String registerUrl = googleSignInUrl  + "?v=" + DecodeUtils.xCode(sb2.toString());

                // String registerUrl = jackpotPointsUrl + "?" + sb2.toString();
                URL url = new URL(registerUrl);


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
            Pattern pattern = Pattern.compile("M1(.*?)M2");
            Matcher matcher = pattern.matcher(result);
            SharedPreferences prefs = getSharedPreferences("User", Context.MODE_PRIVATE);
            prefs.edit().putString("userEmail", email).apply();
            prefs.edit().putString("userPassword", Constants.AndroidId).apply();

            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish();


        }
    }

}