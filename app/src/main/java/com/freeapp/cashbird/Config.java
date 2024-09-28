package com.freeapp.cashbird;

public class Config {

    // -----------------------------------------------------------------------------------------------
    // ---------------------------- /#/ APP SETTINGS /#/ ---------------------------------------------
    // -----------------------------------------------------------------------------------------------

    // Type your website url without "/" in the end:
    public static String websiteUrl = "https://srv58077555.ultasrv.net/ebird";
    // Your Email Address for user contact:
    public static final String emailAddress = "sumansusu0923@domain.com";
    // Choose your Ads Network:
    public static final String adsNetwork = "admob"; // "admob" or "applovin"


    // Do Not Change -----------------------------------------------------
    public static final String websiteHomeUrl = websiteUrl + "/index.php";
    public static final String privacyPolicyUrl = websiteUrl + "/privacy-policy.php";
    public static final String userProfile = websiteUrl + "/api/profile.php?app=" + BuildConfig.APPLICATION_ID;
    public static final String userFeedback = websiteUrl + "/api/feedback.php";
    public static final String userLogin = websiteUrl + "/api/login.php";
    public static final String userWithdrawal = websiteUrl + "/api/withdrawal.php";
    public static final String userRegister = websiteUrl + "/api/register.php";
    public static final String userPointsUrl = websiteUrl + "/api/points2.php" ;

    public static final String jackpotUrl = websiteUrl + "/api/jackpot.php" ;
    public static final String jackpotPointsUrl = websiteUrl + "/api/jackpot_points.php";
    public static final String payLatest = websiteUrl + "/api/withdrawHistory.php";
    public static final String appSettingsUrl = websiteUrl + "/api/App-Settings.php";
    public static final String userAchievementsUrl = websiteUrl + "/api/achievements.php";
    public static final String appUpdate = websiteUrl + "/api/appUpdate.php";
    public static final String setUserBestScore = websiteUrl + "/api/setBestScore.php";
    public static final String userLeaderboard = websiteUrl + "/api/leaderboard.php";
    public static final String googleSignInUrl = websiteUrl + "/api/signin.php";
}