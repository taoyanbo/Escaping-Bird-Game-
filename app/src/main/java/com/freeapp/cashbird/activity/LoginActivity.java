package com.freeapp.cashbird.activity;

import static com.freeapp.cashbird.Config.userLogin;

import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.freeapp.cashbird.BuildConfig;
import com.freeapp.cashbird.MainActivity;
import com.freeapp.cashbird.R;
import com.freeapp.cashbird.utils.Constants;
import com.freeapp.cashbird.utils.DecodeUtils;
import com.freeapp.cashbird.utils.Tools;
import com.google.android.material.textfield.TextInputEditText;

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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;

import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailEdtTxt, passwordEdtTxt;
    private static String email, password;
    private TextView forgotPasswordTxt, signUp;
    private Button loginBtn;
    SignInButton signInButton;
    GoogleSignInClient mGoogleSignInClient;
    private static final int RC_SIGN_IN = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        DisplayMetrics dm = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(dm);
        Constants.SCREEN_WIDTH = dm.widthPixels;
        Constants.SCREEN_HEIGHT = dm.heightPixels;
        setContentView(R.layout.activity_login);

        setToolbar();
        iniViews();

        loginBtn.setOnClickListener(view -> {
            email = emailEdtTxt.getText().toString();
            password = passwordEdtTxt.getText().toString();

            if (email.isEmpty())
            {
                emailEdtTxt.setError(getString(R.string.enter_your_email));
                return;
            }
            else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            {
                emailEdtTxt.setError(getString(R.string.invalid_email_address));
                return;
            }
            else if (password.isEmpty())
            {
                passwordEdtTxt.setError(getString(R.string.enter_your_password));
                return;
            }

            Tools.openProgressBar(LoginActivity.this);
            new SendRequest().execute();
        });

        signUp.setOnClickListener(view -> {
            Tools.goToActivity(LoginActivity.this, SignUpActivity.class);
        });

        //for google sign in
        GoogleSignInOptions gso =  new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        /*
        googleApiClient=new GoogleApiClient.Builder(this)
                .enableAutoManage(this,this)
                .addApi(Auth.GOOGLE_SIGN_IN_API,gso)
                .build();
        */
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        signInButton=(SignInButton)findViewById(R.id.sign_in_button);

/*
        if (checkSignInStatus()) {
            signInButton.setVisibility(View.VISIBLE);
            signOutButton.setVisibility(View.GONE);
        }else {
            signInButton.setVisibility(View.GONE);
            signOutButton.setVisibility(View.VISIBLE);
        }

 */
        signInButton.setOnClickListener(view -> {
            // Intent intent = Auth.GoogleSignInApi.getSignInIntent(googleApiClient);
            // startActivityForResult(intent,RC_SIGN_IN);
            // if (!checkSignInStatus()) {
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);

        });



    }

    private void setToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        TextView toolbarTitle = findViewById(R.id.toolbar_title);
        toolbarTitle.setText(R.string.toolbar_login);
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(false);
        actionBar.setHomeButtonEnabled(false);
        actionBar.setDisplayShowTitleEnabled(false);
    }

    private void iniViews()
    {
        emailEdtTxt = findViewById(R.id.UserName_EdtTxt);
        passwordEdtTxt = findViewById(R.id.Password_EdtTxt);
        forgotPasswordTxt = findViewById(R.id.forgot_password);
        signUp = findViewById(R.id.sign_up);
        loginBtn = findViewById(R.id.Login_Btn);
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
            new SignInRequest().execute(userEmail);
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
                String email = arg0[0];

                StringBuilder sb2 = new StringBuilder();
                // sb.append(extras);
                sb2.append(TextUtils.concat("deviceinfo=", AndroidId));
                String encodedEmailAddress = URLEncoder.encode(email, "UTF-8");
                sb2.append(TextUtils.concat("&email=", encodedEmailAddress));
                sb2.append(TextUtils.concat("&ver=",  String.valueOf(BuildConfig.VERSION_CODE)));
                String registerUrl = signInUrl  + "?v=" + DecodeUtils.xCode(sb2.toString());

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
            Pattern pattern2 = Pattern.compile("J1(.*?)J2");
            Matcher matcher = pattern.matcher(result);
            Matcher matcher2 = pattern2.matcher(result);


        }
    }
    public class SendRequest extends AsyncTask<String, Void, String> {

        protected void onPreExecute(){}

        protected String doInBackground(String... arg0) {

            try{

                URL url = new URL(userLogin);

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

                if (responseCode == HttpsURLConnection.HTTP_OK) {

                    BufferedReader in=new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuffer sb = new StringBuffer("");
                    String line="";

                    while((line = in.readLine()) != null) {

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

            if (result.contains("Success"))
            {
                SharedPreferences prefs = getSharedPreferences("User", Context.MODE_PRIVATE);
                prefs.edit().putString("userEmail", email).apply();
                prefs.edit().putString("userPassword", password).apply();

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
            else {
                Toast.makeText(getApplicationContext(), result,
                        Toast.LENGTH_LONG).show();
            }
            Tools.closeProgressBar();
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