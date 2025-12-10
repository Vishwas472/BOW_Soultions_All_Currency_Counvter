package currency.converter.all.currency.exchange.rate;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONObject;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Stack;

import currency.converter.all.currency.exchange.rate.Activity.AllCurrencyListActivity;
import currency.converter.all.currency.exchange.rate.Activity.CurrencyConveterActivity;
import currency.converter.all.currency.exchange.rate.Activity.CurrencyRateActivity;
import currency.converter.all.currency.exchange.rate.Activity.CurrencyScanActivity;
import currency.converter.all.currency.exchange.rate.Activity.SettingActivity;
import currency.converter.all.currency.exchange.rate.Activity.SubscriptionActivity;
import currency.converter.all.currency.exchange.rate.Adpter.CurrencyAdapter;
import currency.converter.all.currency.exchange.rate.EpicCommon.Epic_const;
import currency.converter.all.currency.exchange.rate.EpicCommon.PrefManager;
import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.OtherClass.Utils;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class HomeActivity extends BaseActivity {
    private PopupWindow popupWindow;
    public LinearLayout linCurrencyRate, linallCurrency, linCurrencyconverter, linCurrencyScan;
    public ImageView imgPurchse, imgFromDown, imgFromFlag, imgFromSearch, imgToDown, imgToFlag, imgToSearch, imgSettings;
    public TextView tv_FromValue, tv_ToValue, tv_FromSymbol, tv_ToSymbol, tv_FromCurrency, tv_ToCurrency;
    public RelativeLayout reltryAgian, relClear, relDelete, relSwap, relDivide, relMultiple, relMinus, relPlus, relEqual;
    private ArrayList<CountryCurrency> currencyList = new ArrayList<>();
    private StringBuilder inputBuilder;
    private String fromCurrencyCode = "";
    private String toCurrencyCode = "";
    private static final String PREF_VISIT_COUNT = "visit_count";
    private ImageView[] starImageViews = new ImageView[STAR_COUNT];
    private double conversionRate = 1.0;
    private int apiCallCount = 0;
    private static final int STAR_COUNT = 5;
    private static final int REQUIRED_VISITS = 4;
    private boolean show = false;
    private boolean isUserTyping = false;

    PrefManager prefManager;
    private BillingClient billingClient;
    private ProductDetails productDetails;
    RelativeLayout layout;

    FirebaseAnalytics mFirebaseAnalytics;

    private static final int REQUEST_CODE_UPDATE = 123;
    private AppUpdateManager appUpdateManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        Bundle params = new Bundle();
        params.putInt("CurrencyOpenHomeScreenId", 2);
        mFirebaseAnalytics.logEvent("CurrencyOpenHomeScreen", params);

        prefManager = new PrefManager(HomeActivity.this);
        setupBillingClient();

        layout = (RelativeLayout) findViewById(R.id.adView);
        if (!prefManager.getvalue()) {
            if (Epic_const.isActive_adMob) {
                com.google.android.gms.ads.AdView adView = new com.google.android.gms.ads.AdView(this);
                adView.setAdSize(AdSize.LARGE_BANNER);
                adView.setAdUnitId(Epic_const.RECTANGLE_BANNER_AD_PUB_ID);
                layout.addView(adView);
                AdRequest adRequest = new AdRequest.Builder().build();
                adView.loadAd(adRequest);
            }
        }

        initializeViews();
        setupCurrencyConverter();
        setupClickListner();
        reltryAgian.setVisibility(View.GONE);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE}, 3001);
        } else {
            detectAndSetDefaultCurrency();
        }

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@androidx.annotation.NonNull Task<String> task) {
                if (!task.isSuccessful()) {
                    Log.w("Home", "Fetching FCM registration token failed", task.getException());
                    return;
                }

                // Get new FCM registration token
                String token = task.getResult();

                // Log and toast
                String msg = getString(R.string.msg_token_fmt, token);
                Log.d("Home", msg);
            }
        });

        appUpdateManager = AppUpdateManagerFactory.create(this);
        Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();
        appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                try {
                    appUpdateManager.startUpdateFlowForResult(appUpdateInfo, AppUpdateType.FLEXIBLE, this, REQUEST_CODE_UPDATE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                }
            }
        });


    }


    private void initializeViews() {
        linCurrencyRate = findViewById(R.id.linCurrencyRate);
        linCurrencyconverter = findViewById(R.id.linCurrencyconverter);
        linallCurrency = findViewById(R.id.linallCurrency);
        linCurrencyScan = findViewById(R.id.linCurrencyScan);
        imgSettings = findViewById(R.id.imgSettings);
        imgFromDown = findViewById(R.id.imgFromDown);
        imgPurchse = findViewById(R.id.imgPurchse);
        imgToDown = findViewById(R.id.imgToDown);
        imgFromFlag = findViewById(R.id.imgFromFlag);
        imgToFlag = findViewById(R.id.imgToFlag);
        imgFromSearch = findViewById(R.id.imgFromSearch);
        imgToSearch = findViewById(R.id.imgToSearch);
        tv_FromValue = findViewById(R.id.tv_FromValue);
        tv_FromSymbol = findViewById(R.id.tv_FromSymbol);
        tv_ToSymbol = findViewById(R.id.tv_ToSymbol);
        tv_FromCurrency = findViewById(R.id.tv_FromCurrency);
        tv_ToCurrency = findViewById(R.id.tv_ToCurrency);
        tv_ToValue = findViewById(R.id.tv_ToValue);
        relClear = findViewById(R.id.relClear);
        reltryAgian = findViewById(R.id.reltryAgian);
        relDelete = findViewById(R.id.relDelete);
        relSwap = findViewById(R.id.relSwap);
        relDivide = findViewById(R.id.relDivide);
        relMultiple = findViewById(R.id.relMultiple);
        relMinus = findViewById(R.id.relMinus);
        relPlus = findViewById(R.id.relPlus);
        relEqual = findViewById(R.id.relEqual);
    }

    private void setupCurrencyConverter() {
        inputBuilder = new StringBuilder();

        currencyList = Utils.getAllCurrency();


        for (CountryCurrency currency : currencyList) {
            if (currency.getCountryCode().equalsIgnoreCase(fromCurrencyCode)) {
                tv_FromCurrency.setText(currency.getCountryCode());
                tv_FromSymbol.setText(currency.getCountryCurrencySign());
                imgFromFlag.setImageResource(currency.getCountryImage());
                break;
            }
        }

        for (CountryCurrency currency : currencyList) {
            if (currency.getCountryCode().equalsIgnoreCase(toCurrencyCode)) {
                tv_ToCurrency.setText(currency.getCountryCode());
                tv_ToSymbol.setText(currency.getCountryCurrencySign());
                imgToFlag.setImageResource(currency.getCountryImage());
                break;
            }
        }

        tv_FromValue.setText("1");
        updateFromValue();

        int[] numberButtonIds = {R.id.rel_0, R.id.rel_1, R.id.rel_2, R.id.rel_3, R.id.rel_4, R.id.rel_5, R.id.rel_6, R.id.rel_7, R.id.rel_8, R.id.rel_9};


        imgFromDown.setOnClickListener(v -> {
            toggleArrow(imgFromDown);
            showCurrencyDropdown(v, true);
        });
        imgToDown.setOnClickListener(v -> {
            toggleArrow(imgToDown);
            showCurrencyDropdown(v, false);
        });

        imgFromSearch.setOnClickListener(v -> {
            v.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100).withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).withEndAction(() -> showCurrencySearchDropdown(v, true)).start()).start();
        });

        imgToSearch.setOnClickListener(v -> {
            v.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100).withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).withEndAction(() -> showCurrencySearchDropdown(v, false)).start()).start();
        });


        findViewById(R.id.relDot).setOnClickListener(keypadClickListener);
        findViewById(R.id.relPlus).setOnClickListener(keypadClickListener);
        findViewById(R.id.relMinus).setOnClickListener(keypadClickListener);
        findViewById(R.id.relMultiple).setOnClickListener(keypadClickListener);
        findViewById(R.id.relDivide).setOnClickListener(keypadClickListener);
        findViewById(R.id.rel_Percent).setOnClickListener(keypadClickListener);
        relEqual.setOnClickListener(v -> {
            String inputStr = inputBuilder.toString();
            if (inputStr.isEmpty()) return;

            double result = evaluateExpression(inputStr);
            String resultStr = String.format(Locale.getDefault(), "%.2f", result);
            tv_FromValue.setText(resultStr);
            inputBuilder.setLength(0);
            inputBuilder.append(resultStr);
            convertCurrency(resultStr);
        });

        for (int id : numberButtonIds) findViewById(id).setOnClickListener(keypadClickListener);

        relClear.setOnClickListener(v -> {
            animateButtonPress(v);
            inputBuilder.setLength(0);
            inputBuilder.append("1");
            tv_FromValue.setText(inputBuilder.toString());
            updateFromValue();
            convertCurrency(inputBuilder.toString());
            isUserTyping = false;

        });


        relDelete.setOnClickListener(v -> {
            animateButtonPress(v);
            if (inputBuilder.length() > 0) inputBuilder.deleteCharAt(inputBuilder.length() - 1);
            if (inputBuilder.length() == 0) inputBuilder.append("1");
            tv_FromValue.setText(inputBuilder.toString());
            updateFromValue();
            convertCurrency(inputBuilder.toString());
        });

        relSwap.setOnClickListener(v -> {
            animateButtonPress(v);
            String tempCode = fromCurrencyCode;
            fromCurrencyCode = toCurrencyCode;
            toCurrencyCode = tempCode;


            String tempSymbol = tv_FromSymbol.getText().toString();
            tv_FromSymbol.setText(tv_ToSymbol.getText().toString());
            tv_ToSymbol.setText(tempSymbol);


            String tempCurrency = tv_FromCurrency.getText().toString();
            tv_FromCurrency.setText(tv_ToCurrency.getText().toString());
            tv_ToCurrency.setText(tempCurrency);

            Drawable tempFlag = imgFromFlag.getDrawable();
            imgFromFlag.setImageDrawable(imgToFlag.getDrawable());
            imgToFlag.setImageDrawable(tempFlag);

            String tempValue = tv_FromValue.getText().toString();
            tv_FromValue.setText(tv_ToValue.getText().toString());
            tv_ToValue.setText(tempValue);

            updateFromValue();
            updateToValue();
            Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
            fetchConversionRate(fromCurrencyCode, toCurrencyCode, progressDialog);
            isUserTyping = false;

        });


        Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
        fetchConversionRate(fromCurrencyCode, toCurrencyCode, progressDialog);

    }

    private void setupClickListner() {

        linCurrencyRate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                    show = true;
                    incrementVisitCount();

                    Bundle params = new Bundle();
                    params.putInt("CurrencyHomeCurrencyRateBtnClickId", view.getId());
                    mFirebaseAnalytics.logEvent("CurrencyHomeCurrencyRateBtnClick", params);


                    Intent intent = new Intent(HomeActivity.this, CurrencyRateActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                }).start();
            }
        });

        imgSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();

                    Bundle params = new Bundle();
                    params.putInt("CurrencyHomeSettingsBtnClickId", view.getId());
                    mFirebaseAnalytics.logEvent("CurrencyHomeSettingsBtnClick", params);

                    Intent intent = new Intent(HomeActivity.this, SettingActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                }).start();
            }
        });


        linCurrencyconverter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                    show = true;
                    incrementVisitCount();

                    Bundle params = new Bundle();
                    params.putInt("CurrencyHomeCurrencyConverterClickId", view.getId());
                    mFirebaseAnalytics.logEvent("CurrencyHomeCurrencyConverterClick", params);

                    Intent intent = new Intent(HomeActivity.this, CurrencyConveterActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                }).start();
            }
        });

        linallCurrency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();

                    Bundle params = new Bundle();
                    params.putInt("CurrencyHomeAllCurrencyBtnClickId", view.getId());
                    mFirebaseAnalytics.logEvent("CurrencyHomeAllCurrencyBtnClick", params);

                    Intent intent = new Intent(HomeActivity.this, AllCurrencyListActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                }).start();
            }
        });

        linCurrencyScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();

                    if (prefManager.getLockvalue()) {
                        Bundle params = new Bundle();
                        params.putInt("CurrencyHomeCurrencyScanBtnClickId", view.getId());
                        mFirebaseAnalytics.logEvent("CurrencyHomeCurrencyScanBtnClick", params);

                        Intent intent = new Intent(HomeActivity.this, CurrencyScanActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);

                    } else {
                        Intent intent = new Intent(HomeActivity.this, SubscriptionActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                    }




                }).start();
            }
        });
        reltryAgian.setOnClickListener(view -> {
            reltryAgian.setVisibility(View.GONE);
            Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
            fetchConversionRate(fromCurrencyCode, toCurrencyCode, progressDialog);
        });

        imgPurchse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                view.animate()
                        .scaleX(0.9f)
                        .scaleY(0.9f)
                        .setDuration(100)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                view.animate()
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(100)
                                        .start();

                                dialogRemoveAds();
                            }
                        }).start();
            }
        });


    }

    public void dialogRemoveAds() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialoge_purchase_premium);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );


        RelativeLayout rel_purchase_now = dialog.findViewById(R.id.rel_purchase_now);
        TextView txt_purachase_now = dialog.findViewById(R.id.txt_purachase_now);

        String text = "<font color='#FFFFFF'>Purchase premium and enjoy<br></font>" +
                "<font color='#FD7642'>Ads-Free Experience!!</font>";


        txt_purachase_now.setText(Html.fromHtml(text));

        ImageView img_close = dialog.findViewById(R.id.img_close);

        rel_purchase_now.setOnClickListener(v -> {
            animateClick(v, () -> dialog.dismiss());
            try {
                launchPurchaseFlow();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        img_close.setOnClickListener(v -> {
            animateClick(v, () -> dialog.dismiss());
        });

        dialog.show();
    }

    private void animateClick(View view, Runnable action) {
        view.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(80)
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(80)
                            .start();

                    if (action != null) action.run();
                }).start();
    }

    private void showCurrencySearchDropdown(View anchorView, boolean isFromDropdown) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.currency_popup_search, null);
        RecyclerView recyclerView = popupView.findViewById(R.id.currencyRecyclerView);
        EditText edt_search = popupView.findViewById(R.id.edt_search);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<CountryCurrency> filteredList = new ArrayList<>(currencyList);
        CurrencyAdapter adapter = new CurrencyAdapter(filteredList, currency -> {
            if (isFromDropdown) {
                imgFromFlag.setImageResource(currency.getCountryImage());
                tv_FromCurrency.setText(currency.getCountryCode());
                tv_FromSymbol.setText(currency.getCountryCurrencySign());
                fromCurrencyCode = currency.getCountryCode();
                tv_ToValue.setText("0");
            } else {
                imgToFlag.setImageResource(currency.getCountryImage());
                tv_ToCurrency.setText(currency.getCountryCode());
                tv_ToSymbol.setText(currency.getCountryCurrencySign());
                toCurrencyCode = currency.getCountryCode();
                tv_ToValue.setText("0");
            }

            popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_out));
            popupView.postDelayed(() -> popupWindow.dismiss(), 150);

            Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
            fetchConversionRate(fromCurrencyCode, toCurrencyCode, progressDialog);
        });

        recyclerView.setAdapter(adapter);

        edt_search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase();
                filteredList.clear();
                for (CountryCurrency currency : currencyList) {
                    if (currency.getCountryCode().toLowerCase().contains(query) || currency.getCountryCurrencySign().toLowerCase().contains(query)) {
                        filteredList.add(currency);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popupWindow.setElevation(10f);
        popupWindow.setOutsideTouchable(true);
        popupWindow.showAsDropDown(anchorView);

        popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_in));

        popupWindow.setOnDismissListener(() -> {
            if (isFromDropdown) imgFromDown.setRotation(0f);
            else imgToDown.setRotation(0f);
        });
    }

    private final View.OnClickListener keypadClickListener = v -> {
        animateButtonPress(v);

        String value = "";

        if (v.getId() == R.id.rel_0) value = "0";
        else if (v.getId() == R.id.rel_1) value = "1";
        else if (v.getId() == R.id.rel_2) value = "2";
        else if (v.getId() == R.id.rel_3) value = "3";
        else if (v.getId() == R.id.rel_4) value = "4";
        else if (v.getId() == R.id.rel_5) value = "5";
        else if (v.getId() == R.id.rel_6) value = "6";
        else if (v.getId() == R.id.rel_7) value = "7";
        else if (v.getId() == R.id.rel_8) value = "8";
        else if (v.getId() == R.id.rel_9) value = "9";
        else if (v.getId() == R.id.relDot) value = ".";
        else if (v.getId() == R.id.relPlus) value = "+";
        else if (v.getId() == R.id.relMinus) value = "-";
        else if (v.getId() == R.id.relMultiple) value = "×";
        else if (v.getId() == R.id.relDivide) value = "÷";
        else if (v.getId() == R.id.rel_Percent) value = "%";
        else return;


        if (!isUserTyping) {
            inputBuilder.setLength(0);
            isUserTyping = true;
        }

        if (isOperator(value.charAt(0))) {
            if (inputBuilder.length() == 0) inputBuilder.append("1");
            else {
                char lastChar = inputBuilder.charAt(inputBuilder.length() - 1);
                if (isOperator(lastChar)) return;
            }
        }

        if (value.equals(".") && inputBuilder.toString().endsWith(".")) return;

        inputBuilder.append(value);
        tv_FromValue.setText(inputBuilder.toString());
        updateFromValue();
        convertCurrency(inputBuilder.toString());
    };


    private void showCurrencyDropdown(View anchorView, boolean isFromDropdown) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.currency_popup, null);
        RecyclerView recyclerView = popupView.findViewById(R.id.currencyRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        CurrencyAdapter adapter = new CurrencyAdapter(currencyList, currency -> {
            if (isFromDropdown) {
                imgFromFlag.setImageResource(currency.getCountryImage());
                tv_FromCurrency.setText(currency.getCountryCode());
                tv_FromSymbol.setText(currency.getCountryCurrencySign());
                fromCurrencyCode = currency.getCountryCode();
                tv_ToValue.setText("0");
            } else {
                imgToFlag.setImageResource(currency.getCountryImage());
                tv_ToCurrency.setText(currency.getCountryCode());
                tv_ToSymbol.setText(currency.getCountryCurrencySign());
                toCurrencyCode = currency.getCountryCode();
                tv_ToValue.setText("0");
            }

            popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_out));
            popupView.postDelayed(() -> popupWindow.dismiss(), 150);

            Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
            fetchConversionRate(fromCurrencyCode, toCurrencyCode, progressDialog);
        });

        recyclerView.setAdapter(adapter);

        popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popupWindow.setElevation(10f);
        popupWindow.setOutsideTouchable(true);
        popupWindow.showAsDropDown(anchorView, -60, -anchorView.getHeight() - dpToPx(2));

        popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_in));

        popupWindow.setOnDismissListener(() -> {
            if (isFromDropdown) imgFromDown.setRotation(0f);
            else imgToDown.setRotation(0f);
        });
    }

    private void fetchConversionRate(String fromCurrency, String toCurrency, Dialog progressDialog) {

        apiCallCount++;
        final int currentCall = apiCallCount;

        String fromValueStr = tv_FromValue.getText().toString().trim();

        if (fromCurrency.isEmpty() || toCurrency.isEmpty()) {
            if (progressDialog != null) progressDialog.dismiss();
            return;
        }

        if (fromValueStr.isEmpty()) {
            if (progressDialog != null) progressDialog.dismiss();
            Toast.makeText(this, "Please enter amount to convert", Toast.LENGTH_SHORT).show();
            return;
        }

        double fromValue;
        try {
            fromValue = Double.parseDouble(fromValueStr);
        } catch (NumberFormatException e) {
            if (progressDialog != null) progressDialog.dismiss();
            Toast.makeText(this, "Invalid amount entered", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient();
                String apiKey = getString(R.string.currency_scan_api);

                String url = "https://api.currencyapi.com/v3/latest?base_currency=" + fromCurrency + "&currencies=" + toCurrency;

                Request request = new Request.Builder().url(url).get()
                        .addHeader("apikey", apiKey)
                        .build();

                Response response = client.newCall(request).execute();

                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "No response body";
                    runOnUiThread(() -> {
                        if (progressDialog != null) progressDialog.dismiss();
                        Toast.makeText(HomeActivity.this, "Error", Toast.LENGTH_LONG).show();
                    });
                    return;
                }

                String jsonResponse = response.body().string();
                Log.d("API_CALL", "API Call #" + currentCall + " Response: " + jsonResponse);

                JSONObject jsonObject = new JSONObject(jsonResponse);

                if (jsonObject.has("data")) {
                    JSONObject dataObject = jsonObject.getJSONObject("data");

                    if (dataObject.has(toCurrency)) {
                        double rate = dataObject.getJSONObject(toCurrency).getDouble("value");
                        conversionRate = rate;

                        double convertedAmount = fromValue * conversionRate;

                        runOnUiThread(() -> {
                            tv_ToValue.setText(String.format("%.2f", convertedAmount));
                            progressDialog.dismiss();
                        });
                    } else {
                        runOnUiThread(() -> {
                            if (progressDialog != null) progressDialog.dismiss();
                            Toast.makeText(HomeActivity.this, "Currency not found in response", Toast.LENGTH_LONG).show();
                            reltryAgian.setVisibility(View.VISIBLE);

                        });
                    }

                } else {
                    runOnUiThread(() -> {
                        if (progressDialog != null) progressDialog.dismiss();
                        Toast.makeText(HomeActivity.this, "Unexpected API response structure", Toast.LENGTH_LONG).show();
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (progressDialog != null) progressDialog.dismiss();
                    Toast.makeText(HomeActivity.this, "Failed to fetch conversion rate: ", Toast.LENGTH_LONG).show();
                    reltryAgian.setVisibility(View.VISIBLE);
                });
            }
        }).start();
    }


    private void convertCurrency(String inputStr) {
        double evaluatedValue = evaluateExpression(inputStr);

        if (Double.isNaN(evaluatedValue)) {
            tv_ToValue.setText("0");
            return;
        }

        double converted = evaluatedValue * conversionRate;
        tv_ToValue.setText(String.format(Locale.getDefault(), "%.2f", converted));
        updateToValue();
    }

    private void toggleArrow(ImageView arrow) {
        arrow.setRotation(arrow.getRotation() == 0f ? 180f : 0f);
    }

    private void updateToValue() {
        String text = tv_ToValue.getText().toString();
        int length = text.length();

        if (length <= 6) tv_ToValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25);
        else if (length <= 10) tv_ToValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        else if (length <= 15) tv_ToValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        else if (length <= 20) tv_ToValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        else tv_ToValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
    }

    private void updateFromValue() {
        String text = tv_FromValue.getText().toString();
        int length = text.length();

        if (length <= 6) tv_FromValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25);
        else if (length <= 10) tv_FromValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        else if (length <= 15) tv_FromValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        else if (length <= 20) tv_FromValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        else tv_FromValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private double evaluateExpression(String expression) {
        try {
            expression = expression.replace("×", "*").replace("÷", "/");
            expression = expression.replaceAll("(\\d+(?:\\.\\d+)?)%", "($1/100)");
            return evaluateMathExpression(expression);
        } catch (Exception e) {
            e.printStackTrace();
            return Double.NaN;
        }
    }

    private double evaluateMathExpression(String expr) {
        Stack<Double> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (Character.isWhitespace(c)) continue;

            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i++));
                }
                i--;
                numbers.push(Double.parseDouble(sb.toString()));
            } else if (c == '(') {
                operators.push(c);
            } else if (c == ')') {
                while (!operators.isEmpty() && operators.peek() != '(') {
                    applyOperator(numbers, operators.pop());
                }
                operators.pop();
            } else if (isOperator(c)) {
                while (!operators.isEmpty() && precedence(operators.peek()) >= precedence(c)) {
                    applyOperator(numbers, operators.pop());
                }
                operators.push(c);
            }
        }

        while (!operators.isEmpty()) {
            applyOperator(numbers, operators.pop());
        }

        return numbers.isEmpty() ? 0 : numbers.pop();
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    private void applyOperator(Stack<Double> numbers, char op) {
        if (numbers.size() < 2) return;
        double b = numbers.pop();
        double a = numbers.pop();
        switch (op) {
            case '+':
                numbers.push(a + b);
                break;
            case '-':
                numbers.push(a - b);
                break;
            case '*':
                numbers.push(a * b);
                break;
            case '/':
                numbers.push(b == 0 ? 0 : a / b);
                break;
        }
    }

    private void detectAndSetDefaultCurrency() {
        try {
            String countryCode = getUserCountryCode();
            if (countryCode == null || countryCode.isEmpty()) {
                countryCode = "US";
            }

            Currency currency = Currency.getInstance(new Locale("", countryCode));
            String detectedCurrency = currency.getCurrencyCode();

            if (fromCurrencyCode != null && !fromCurrencyCode.isEmpty()) return;

            fromCurrencyCode = detectedCurrency;

            if (fromCurrencyCode.equalsIgnoreCase("INR")) {
                toCurrencyCode = "USD";
            } else {
                toCurrencyCode = "INR";
            }

            Log.d("HomeActivity", "Detected Country: " + countryCode + " → From: " + fromCurrencyCode + " To: " + toCurrencyCode);

            for (CountryCurrency currencyItem : currencyList) {
                if (currencyItem.getCountryCode().equalsIgnoreCase(fromCurrencyCode)) {
                    imgFromFlag.setImageResource(currencyItem.getCountryImage());
                    tv_FromCurrency.setText(currencyItem.getCountryCode());
                    tv_FromSymbol.setText(currencyItem.getCountryCurrencySign());
                }
                if (currencyItem.getCountryCode().equalsIgnoreCase(toCurrencyCode)) {
                    imgToFlag.setImageResource(currencyItem.getCountryImage());
                    tv_ToCurrency.setText(currencyItem.getCountryCode());
                    tv_ToSymbol.setText(currencyItem.getCountryCurrencySign());
                }
            }

            tv_FromValue.setText("1");
            inputBuilder.setLength(0);
            inputBuilder.append("1");

            updateFromValue();
            Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
            fetchConversionRate(fromCurrencyCode, toCurrencyCode, progressDialog);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Currency detection failed", Toast.LENGTH_SHORT).show();
        }
    }


    private String getUserCountryCode() {
        try {
            TelephonyManager tm = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
            String countryCode = null;

            if (tm != null) {
                countryCode = tm.getNetworkCountryIso();
                if (countryCode == null || countryCode.isEmpty()) {
                    countryCode = tm.getSimCountryIso();
                }
            }

            if (countryCode == null || countryCode.isEmpty()) {
                countryCode = Locale.getDefault().getCountry();
            }

            return countryCode != null ? countryCode.toUpperCase() : "US";
        } catch (Exception e) {
            e.printStackTrace();
            return "US";
        }
    }

    private void animateButtonPress(View view) {
        view.animate().scaleX(0.9f).scaleY(0.9f).setDuration(50).withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(50).start()).start();
    }

    private void ShowRateDialog() {

        Dialog dialog = new Dialog(HomeActivity.this);
        dialog.setContentView(R.layout.dailoge_rating);

        ImageView img_rate = dialog.findViewById(R.id.img_rate);
        TextView txt_Rate_this = dialog.findViewById(R.id.txt_Rate_this);
        TextView txt_request = dialog.findViewById(R.id.txt_request);
        ImageView img_cancel = dialog.findViewById(R.id.img_cancel);
        RelativeLayout rel_rate = dialog.findViewById(R.id.rel_rate);
        TextView txt_rate = dialog.findViewById(R.id.txt_rate);
        LinearLayout ratingBarLayout = dialog.findViewById(R.id.custom_rating_bar);
        LinearLayout lin_feedback = dialog.findViewById(R.id.lin_feedback);
        EditText edt_feedback = dialog.findViewById(R.id.edt_feedback);

        final float[] currentRating = {0};

        setupCustomRatingBar(currentRating, ratingBarLayout, img_rate, txt_Rate_this, txt_request, img_cancel, rel_rate, txt_rate, lin_feedback);

        dialog.setCancelable(false);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        img_cancel.setOnClickListener(view -> {
            animateClick(view, dialog::dismiss);
        });

        rel_rate.setOnClickListener(v -> {
            animateClick(v, () -> {
                if (currentRating[0] == 0.0f) {
                    Toast.makeText(HomeActivity.this, "Please provide a rating before continuing.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (currentRating[0] <= 3) {
                    String feedback = edt_feedback.getText().toString().trim();
                    if (feedback.isEmpty()) {
                        Toast.makeText(HomeActivity.this, "Please provide feedback", Toast.LENGTH_SHORT).show();
                    } else {
                        String subject = "Feedback " + getString(R.string.app_name);
                        Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));

                        Intent sendIntent = new Intent(Intent.ACTION_SEND);
                        sendIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"epicstudio2017@gmail.com"});
                        sendIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
                        sendIntent.putExtra(Intent.EXTRA_TEXT, feedback);
                        sendIntent.setSelector(emailIntent);

                        try {
                            startActivity(Intent.createChooser(sendIntent, "Send mail..."));
                        } catch (ActivityNotFoundException ex) {
                            ex.printStackTrace();
                        }

                        dialog.dismiss();
                    }
                } else {
                    Log.d("RatingDialog", "Rating: " + currentRating[0] + ", No Feedback Needed");
                    dialog.dismiss();
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("market://details?id=" + getPackageName()));
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    try {
                        startActivity(intent);
                    } catch (ActivityNotFoundException e) {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
                    }
                }
            });
        });

        dialog.show();
    }

    private void setupCustomRatingBar(float[] currentRating, LinearLayout ratingBarLayout, ImageView img_rate, TextView txt_Rate_this, TextView txt_request, ImageView img_cancel, RelativeLayout rel_rate, TextView txt_rate, LinearLayout lin_feedback) {

        int betweenMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 14, getResources().getDisplayMetrics());

        int sideMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, getResources().getDisplayMetrics());

        for (int i = 0; i < STAR_COUNT; i++) {
            final int index = i;
            ImageView star = new ImageView(HomeActivity.this);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);

            if (i == 0) {
                params.setMargins(sideMargin, 0, betweenMargin, 0);
            } else if (i == STAR_COUNT - 1) {
                params.setMargins(betweenMargin, 0, sideMargin, 0);
            } else {
                params.setMargins(betweenMargin, 0, betweenMargin, 0);
            }

            star.setLayoutParams(params);
            star.setImageResource(R.drawable.ic_blank_star);

            ratingBarLayout.addView(star);
            starImageViews[i] = star;

            star.setOnClickListener(v -> {
                int clickedRating = index + 1;
                if (currentRating[0] == clickedRating) {
                    currentRating[0] = clickedRating - 1;
                } else {
                    currentRating[0] = clickedRating;
                }
                updateUI((int) currentRating[0], img_rate, txt_rate, txt_request, rel_rate, txt_Rate_this, lin_feedback);
            });
        }

        ratingBarLayout.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_MOVE || event.getAction() == MotionEvent.ACTION_DOWN) {
                float touchX = event.getX();

                int newRating = 0;
                for (int i = 0; i < STAR_COUNT; i++) {
                    ImageView star = starImageViews[i];
                    int starLeft = star.getLeft();
                    int starRight = star.getRight();

                    if (touchX >= starLeft && touchX < starRight) {
                        newRating = i + 1;
                        break;
                    }
                }


                if (touchX > starImageViews[STAR_COUNT - 1].getRight()) {
                    newRating = STAR_COUNT;
                }

                if (newRating != currentRating[0] && newRating > 0) {
                    currentRating[0] = newRating;
                    updateUI((int) currentRating[0], img_rate, txt_rate, txt_request, rel_rate, txt_Rate_this, lin_feedback);
                }
            }
            return true;
        });
    }

    private void updateUI(int rating, ImageView img_rate, TextView txt_rate, TextView txt_request, RelativeLayout rel_rate, TextView txt_Rate_this, LinearLayout lin_feedback) {

        for (int i = 0; i < STAR_COUNT; i++) {
            if (i < rating - 1) {
                starImageViews[i].setImageResource(R.drawable.filled_star);
            } else if (i == rating - 1) {
                starImageViews[i].setImageResource(R.drawable.filled_star);
            } else {
                starImageViews[i].setImageResource(R.drawable.ic_blank_star);
            }
        }


        if (rating >= 1 && rating <= 3) {
            lin_feedback.setVisibility(View.VISIBLE);
        } else {
            lin_feedback.setVisibility(View.GONE);
        }

        switch (rating) {
            case 0:
                img_rate.setImageResource(R.drawable.ic_rate);
                txt_Rate_this.setText("Please Rate This App");
                txt_request.setText("How Was your experience with us?");
                break;
            case 1:
                img_rate.setImageResource(R.drawable.ic_rate_1);
                txt_Rate_this.setText("Worst");
                txt_request.setText("Your feedback can help us improve.");
                break;
            case 2:
                img_rate.setImageResource(R.drawable.ic_rate_2);
                txt_Rate_this.setText("Not Good");
                txt_request.setText("Your feedback can help us improve.");
                break;
            case 3:
                img_rate.setImageResource(R.drawable.ic_ratr_3);
                txt_Rate_this.setText("Good!");
                txt_request.setText("Feel free to give us your feedback");
                break;
            case 4:
                img_rate.setImageResource(R.drawable.ic_rate_4);
                txt_Rate_this.setText("Excellent!!!");
                txt_request.setText("Your feedback motivate to improve us!");
                break;
            case 5:
                img_rate.setImageResource(R.drawable.ic_rate_5);
                txt_Rate_this.setText("Out Standing!!!!");
                txt_request.setText("Your feedback motivate to improve us!");
                break;
        }


    }

    private Dialog showLoadingDialog(String message) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_loading);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        dialog.show();
        return dialog;
    }

    private void incrementVisitCount() {
        SharedPreferences prefs = getSharedPreferences("home_prefs", MODE_PRIVATE);
        int current = prefs.getInt(PREF_VISIT_COUNT, 0);
        prefs.edit().putInt(PREF_VISIT_COUNT, current + 1).apply();
    }

    private int getVisitCount() {
        SharedPreferences prefs = getSharedPreferences("home_prefs", MODE_PRIVATE);
        return prefs.getInt(PREF_VISIT_COUNT, 0);
    }


    private void clearVisitCount() {
        SharedPreferences prefs = getSharedPreferences("home_prefs", MODE_PRIVATE);
        prefs.edit().putInt(PREF_VISIT_COUNT, 0).apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        int count = getVisitCount();
        if (show == true && count >= REQUIRED_VISITS) {
            ShowRateDialog();
            clearVisitCount();
        }
        appUpdateManager.getAppUpdateInfo().addOnSuccessListener(appUpdateInfo -> {
            if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                showUpdateDownloadedDialog();
            }
        });
    }

    private void showUpdateDownloadedDialog() {
        new AlertDialog.Builder(this).setTitle("Update Ready").setMessage("An update has been downloaded and is ready to install.").setCancelable(false).setPositiveButton("Update Now", (dialog, which) -> {
            appUpdateManager.completeUpdate();
        }).setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        }).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 3001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                detectAndSetDefaultCurrency();
            } else {

                fromCurrencyCode = "USD";
                toCurrencyCode = "INR";


                for (CountryCurrency currencyItem : currencyList) {
                    if (currencyItem.getCountryCode().equalsIgnoreCase(fromCurrencyCode)) {
                        imgFromFlag.setImageResource(currencyItem.getCountryImage());
                        tv_FromCurrency.setText(currencyItem.getCountryCode());
                        tv_FromSymbol.setText(currencyItem.getCountryCurrencySign());
                    }
                    if (currencyItem.getCountryCode().equalsIgnoreCase(toCurrencyCode)) {
                        imgToFlag.setImageResource(currencyItem.getCountryImage());
                        tv_ToCurrency.setText(currencyItem.getCountryCode());
                        tv_ToSymbol.setText(currencyItem.getCountryCurrencySign());
                    }
                }

                tv_FromValue.setText("1");
                inputBuilder.setLength(0);
                inputBuilder.append("1");
                updateFromValue();

                Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
                fetchConversionRate(fromCurrencyCode, toCurrencyCode, progressDialog);
            }
        }
    }


    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onBackPressed() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.diloge_exit);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);


        LinearLayout lin_yes = dialog.findViewById(R.id.lin_yes);
        LinearLayout lin_no = dialog.findViewById(R.id.lin_no);

        lin_yes.setOnClickListener(v -> {
            animateClick(v, () -> {
                dialog.dismiss();
                finish();
                finishAffinity();

            });
        });

        lin_no.setOnClickListener(v -> {
            animateClick(v, () -> dialog.dismiss());
        });


        dialog.show();
    }

    private void setupBillingClient() {
        billingClient = BillingClient.newBuilder(this).setListener(this::onPurchasesUpdated).enablePendingPurchases().build();
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(@androidx.annotation.NonNull BillingResult billingResult) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    Log.d("Home", "Billing client setup finished");
                    queryAvailableProducts();
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                Log.w("Home", "Billing service disconnected");
            }
        });
    }

    private void queryAvailableProducts() {
        List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        productList.add(QueryProductDetailsParams.Product.newBuilder().setProductId(PrefManager.REMOVE_ADS_PRODUCT_ID).setProductType(BillingClient.ProductType.INAPP).build());

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder().setProductList(productList).build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && productDetailsList != null) {
                for (ProductDetails pd : productDetailsList) {
                    if (pd.getProductId().equals(PrefManager.REMOVE_ADS_PRODUCT_ID)) {
                        productDetails = pd;
                        break;
                    }
                }
            } else {
                Log.e("Home", "Product details not found or error: " + billingResult.getDebugMessage());
            }
        });
    }

    private void launchPurchaseFlow() {
        if (productDetails == null) return;

        List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = Collections.singletonList(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(productDetails).build());

        BillingFlowParams billingFlowParams = BillingFlowParams.newBuilder().setProductDetailsParamsList(productDetailsParamsList).build();

        billingClient.launchBillingFlow(this, billingFlowParams);
    }

    private void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                handlePurchase(purchase);
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            Toast.makeText(this, "Purchase canceled", Toast.LENGTH_SHORT).show();
        } else {
            //Toast.makeText(this, "Error: " + billingResult.getDebugMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handlePurchase(Purchase purchase) {
        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged()) {
                AcknowledgePurchaseParams acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.getPurchaseToken()).build();

                billingClient.acknowledgePurchase(acknowledgePurchaseParams, billingResult -> {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        Toast.makeText(this, "Purchase successful!", Toast.LENGTH_LONG).show();
                        prefManager.setvalue(true);
                    }
                });
            }
        }
    }

}
