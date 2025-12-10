package currency.converter.all.currency.exchange.rate.EpicCommon;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;
import com.microsoft.clarity.Clarity;
import com.microsoft.clarity.ClarityConfig;
import com.microsoft.clarity.models.LogLevel;

import currency.converter.all.currency.exchange.rate.Activity.LangugesActivity;
import currency.converter.all.currency.exchange.rate.HomeActivity;
import currency.converter.all.currency.exchange.rate.R;


@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    int waiting_second = 3;
    public boolean Ad_Show = false;
    PrefManager prefManager;
    ConsentForm mConsentForm;
    ConsentInformation mConsentInformation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        setContentView(R.layout.activity_splash);

        ClarityConfig config = new ClarityConfig("trx60ecqpl");
        config.setLogLevel(LogLevel.None);
        Clarity.initialize(getApplicationContext(), config);

        Epic_const.is_show_open_ad = 0;
        prefManager = new PrefManager(SplashActivity.this);
        if (isOnline()) {
            if (prefManager.isFirstTimeLaunch()) {
                SplashActivity.this.DoConsentProcess();
            } else {
                ContinueAdsProcess();
            }
        } else {
            ContinueWithoutAdsProcess();
        }


    }

    public void DoConsentProcess() {


        ConsentRequestParameters build = new ConsentRequestParameters.Builder().setTagForUnderAgeOfConsent(false).build();
        ConsentInformation consentInformation = UserMessagingPlatform.getConsentInformation(this);
        this.mConsentInformation = consentInformation;
        consentInformation.requestConsentInfoUpdate(this, build, new ConsentInformation.OnConsentInfoUpdateSuccessListener() {
            public void onConsentInfoUpdateSuccess() {
                if (mConsentInformation.isConsentFormAvailable()) {
                    Log.e("============", "onConsentInfoUpdateSuccess: ");
                    SplashActivity.this.LoadConsentForm();
                    return;
                } else {
                    ContinueAdsProcess();
                }

            }
        }, new ConsentInformation.OnConsentInfoUpdateFailureListener() {
            public void onConsentInfoUpdateFailure(FormError formError) {
                SplashActivity.this.ErrorProcess();
            }
        });
    }

    public void LoadConsentForm() {
        UserMessagingPlatform.loadConsentForm(this, new UserMessagingPlatform.OnConsentFormLoadSuccessListener() {
            public void onConsentFormLoadSuccess(ConsentForm consentForm) {
                SplashActivity.this.mConsentForm = consentForm;
                if (SplashActivity.this.mConsentInformation.getConsentStatus() == 2) {
                    consentForm.show(SplashActivity.this, new ConsentForm.OnConsentFormDismissedListener() {
                        public void onConsentFormDismissed(FormError formError) {
                            if (mConsentInformation.getConsentStatus() == 3) {
                                prefManager.setFirstTimeLaunch(false);
                                if (mConsentInformation.canRequestAds()) {
                                    SplashActivity.this.ContinueAdsProcess();
                                }
                            }
                            SplashActivity.this.LoadConsentForm();

                        }
                    });
                }
            }
        }, new UserMessagingPlatform.OnConsentFormLoadFailureListener() {
            public void onConsentFormLoadFailure(FormError formError) {
                SplashActivity.this.ErrorProcess();
            }
        });
    }

    public void ErrorProcess() {
        HomeScreen();
    }


    public boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()) {
            return true;
        }
        return false;
    }


    public void ContinueAdsProcess() {
        if (!prefManager.getvalue()) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                public void run() {
                    if (SplashActivity.this.Ad_Show) {
                        SplashActivity.this.HomeScreen();
                    }
                }
            }, 8000);
            LoadAdMobInterstitialAd();
            return;
        }
        ContinueWithoutAdsProcess();
    }

    public void ContinueWithoutAdsProcess() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            public void run() {
                SplashActivity.this.HomeScreen();
            }
        }, (long) (this.waiting_second * 1000));
    }

    private void LoadAdMobInterstitialAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, Epic_const.SPLASH_INTRESTITIAL_AD_PUB_ID, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                HomeScreen();
                interstitialAd.show(SplashActivity.this);

            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                Ad_Show = true;
                HomeScreen();
            }
        });
    }


    public void HomeScreen() {
        this.Ad_Show = false;
        if (prefManager.isFirstTimeLaunch()) {
            prefManager.setFirstTimeLaunch(false);
            Intent i = new Intent(SplashActivity.this, LangugesActivity.class);
            i.putExtra("from_splash", true);
            startActivity(i);
        } else {
            Intent i = new Intent(SplashActivity.this, HomeActivity.class);
            startActivity(i);
        }

        finish();
        Epic_const.is_show_open_ad = 1;
        finish();
    }

    public void onBackPressed() {
        super.onBackPressed();
        ExitApp();
    }

    public void ExitApp() {
        moveTaskToBack(true);
        finish();
        Process.killProcess(Process.myPid());
        System.exit(0);
    }

}