package currency.converter.all.currency.exchange.rate.EpicCommon;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefManager {
    SharedPreferences pref;
    SharedPreferences.Editor editor;
    Context _context;
    public static String REMOVE_ADS_PRODUCT_ID = "currencyconverter.remove.ads";
    // shared pref mode
    int PRIVATE_MODE = 0;

    // Shared preferences file name
    private static final String PREF_NAME = "epic_prefname_cc";

    private static final String IS_FIRST_TIME_LAUNCH = "IsFirstTimeLaunch";
    private static final String REMOVE_ADS = "remove_ads";
    private static final String LOCK_SCAN = "lock_scan";

    public PrefManager(Context context) {
        this._context = context;
        pref = _context.getSharedPreferences(PREF_NAME, PRIVATE_MODE);
        editor = pref.edit();
    }

    public void setFirstTimeLaunch(boolean isFirstTime) {
        editor.putBoolean(IS_FIRST_TIME_LAUNCH, isFirstTime);
        editor.commit();
    }

    public boolean isFirstTimeLaunch() {
        return pref.getBoolean(IS_FIRST_TIME_LAUNCH, true);
    }


    public void setvalue(boolean value) {
        editor.putBoolean(REMOVE_ADS, value);
        editor.commit();
    }

    public boolean getvalue() {
        return pref.getBoolean(REMOVE_ADS, false);
    }

    public void setLockvalue(boolean value) {
        editor.putBoolean(LOCK_SCAN, value);
        editor.commit();
    }

    public boolean getLockvalue() {
        return pref.getBoolean(LOCK_SCAN, false);
    }
}
