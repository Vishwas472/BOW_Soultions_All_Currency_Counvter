package currency.converter.all.currency.exchange.rate.OtherClass;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;

import androidx.multidex.MultiDex;
import androidx.multidex.MultiDexApplication;

import com.google.firebase.FirebaseApp;

import java.util.Locale;

import currency.converter.all.currency.exchange.rate.EpicCommon.AppOpenManager;
import currency.converter.all.currency.exchange.rate.EpicCommon.PrefManager;

public class MyApplication extends MultiDexApplication {
    public static final String NIGHT_MODE = "NIGHT_MODE";
    private static MyApplication instance;

    public static Context getContext() {
        return instance;
    }
    public static MyApplication getInstance() {
        return instance;
    }

    public static AppOpenManager appOpenManager;
    PrefManager prefManager;

    public static MyApplication get(Context context) {
        return (MyApplication) context.getApplicationContext();
    }

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(LocaleHelper.onAttach(context, Locale.getDefault().getLanguage()));
    }



    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseApp.initializeApp(this);
        MultiDex.install(this);

        prefManager = new PrefManager(this);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!prefManager.getvalue()) {
                    appOpenManager = new AppOpenManager(MyApplication.this);
                }
            }
        }, 2500);

    }

    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }


}
