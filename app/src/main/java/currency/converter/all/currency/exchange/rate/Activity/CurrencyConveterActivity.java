package currency.converter.all.currency.exchange.rate.Activity;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import java.util.Currency;

import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import currency.converter.all.currency.exchange.rate.Adpter.CurrencyAdapter;
import currency.converter.all.currency.exchange.rate.EpicCommon.Epic_const;
import currency.converter.all.currency.exchange.rate.EpicCommon.PrefManager;
import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.OtherClass.Utils;
import currency.converter.all.currency.exchange.rate.R;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CurrencyConveterActivity extends BaseActivity {
    private Toolbar toolbar;
    private PopupWindow popupWindow;
    private ImageView imgFromdown,
            imgFrom,
            imgTodown,
            imgTo,
            imgBack,
            imgSwap;
    private TextView tvFromCurrency,
            tvToCurrency,
            tvFromSymbol,
            tvToSymbol,
            tvFromValue,
            tvToValue;
    private RelativeLayout relCheckRate, relTryagain;
    private ArrayList<CountryCurrency> Currency_List = new ArrayList<>();

    PrefManager prefManager;
    InterstitialAd mInterstitialAd;

    void LoadAD() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, Epic_const.INTRESTITIAL_AD_PUB_ID, adRequest, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                mInterstitialAd = interstitialAd;


                mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                    @Override
                    public void onAdDismissedFullScreenContent() {
                        Log.d("TAG", "The ad was dismissed.");

                        finish();

                    }

                    @Override
                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                        Log.d("TAG", "The ad failed to show.");


                    }

                    @Override
                    public void onAdShowedFullScreenContent() {
                        mInterstitialAd = null;
                        Log.d("TAG", "The ad was shown.");
                    }
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                mInterstitialAd = null;
            }
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currencyconveter);

        prefManager = new PrefManager(CurrencyConveterActivity.this);
        if (!prefManager.getvalue()) {
            if (Epic_const.isActive_adMob) {
                LoadAD();

            }
        }


        initViews();
        Currency_List = Utils.getAllCurrency();
        setupListeners();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE}, 2001);
        } else {
            setDefaultCurrencyBasedOnLocation();
        }

    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        imgFromdown = findViewById(R.id.imgFromdown);
        imgSwap = findViewById(R.id.imgSwap);
        imgTodown = findViewById(R.id.imgTodown);
        imgFrom = findViewById(R.id.imgFrom);
        imgTo = findViewById(R.id.imgTo);
        imgBack = findViewById(R.id.imgBack);
        tvFromCurrency = findViewById(R.id.tvFromCurrency);
        tvFromSymbol = findViewById(R.id.tvFromSymbol);
        tvToSymbol = findViewById(R.id.tvToSymbol);
        tvToCurrency = findViewById(R.id.tvToCurrency);
        tvFromValue = findViewById(R.id.tvFromValue);
        tvToValue = findViewById(R.id.tvToValue);
        relCheckRate = findViewById(R.id.relCheckRate);
        relTryagain = findViewById(R.id.relTryagain);

    }

    private void setupListeners() {
        imgFromdown.setOnClickListener(v -> {
            toggleArrow(imgFromdown);
            showCurrencyDropdown(v, true);
        });

        imgTodown.setOnClickListener(v -> {
            toggleArrow(imgTodown);
            showCurrencyDropdown(v, false);
        });

        relCheckRate.setOnClickListener(v -> {
            animateButtonPress(v);

            String fromCurrency = tvFromCurrency.getText().toString().trim().toUpperCase();
            String toCurrency = tvToCurrency.getText().toString().trim().toUpperCase();
            String fromValueStr = tvFromValue.getText().toString().trim();

            if (fromCurrency.isEmpty() || toCurrency.isEmpty()) {
                Toast.makeText(this, "Please select both currencies", Toast.LENGTH_SHORT).show();
                return;
            }

            if (fromValueStr.isEmpty()) {
                Toast.makeText(this, "Please enter amount to convert", Toast.LENGTH_SHORT).show();
                return;
            }

            double fromValue;
            try {
                fromValue = Double.parseDouble(fromValueStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount entered", Toast.LENGTH_SHORT).show();
                return;
            }

            relTryagain.setVisibility(View.GONE);
            Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
            fetchConversionRate(fromCurrency, toCurrency, fromValue, progressDialog);
        });

        relTryagain.setOnClickListener(v -> {
            v.setVisibility(View.GONE);

            String fromCurrency = tvFromCurrency.getText().toString().trim().toUpperCase();
            String toCurrency = tvToCurrency.getText().toString().trim().toUpperCase();
            double fromValue = 0;
            try {
                fromValue = Double.parseDouble(tvFromValue.getText().toString().trim());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                return;
            }

            Dialog progressDialog = showLoadingDialog("Fetching conversion rate...");
            fetchConversionRate(fromCurrency, toCurrency, fromValue, progressDialog);
        });


        imgSwap.setOnClickListener(v -> {
            animateButtonPress(v);
            CharSequence fromCurrency = tvFromCurrency.getText();
            CharSequence toCurrency = tvToCurrency.getText();
            tvFromCurrency.setText(toCurrency);
            tvToCurrency.setText(fromCurrency);
            CharSequence fromSymbol = tvFromSymbol.getText();
            CharSequence toSymbol = tvToSymbol.getText();
            tvFromSymbol.setText(toSymbol);
            tvToSymbol.setText(fromSymbol);
            Drawable fromDrawable = imgFrom.getDrawable();
            Drawable toDrawable = imgTo.getDrawable();
            imgFrom.setImageDrawable(toDrawable);
            imgTo.setImageDrawable(fromDrawable);
            tvToValue.setText("0");
        });

        imgBack.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                onBackPressed();
            }).start();
        });
    }

    private void fetchConversionRate(String fromCurrency, String toCurrency, double fromValue, Dialog progressDialog) {
        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(15, TimeUnit.SECONDS)
                        .readTimeout(15, TimeUnit.SECONDS)
                        .writeTimeout(15, TimeUnit.SECONDS)
                        .build();

                String url = "https://api.currencyapi.com/v3/latest?base_currency=" + fromCurrency + "&currencies=" + toCurrency;
                String apiKey = getString(R.string.currency_scan_api);
                Request request = new Request.Builder()
                        .url(url)
                        .get()
                        .addHeader("apikey", apiKey)
                        .build();

                Response response = client.newCall(request).execute();

                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "No response body";
                    runOnUiThread(() -> {
                        progressDialog.dismiss();
                        relTryagain.setVisibility(View.VISIBLE);
                        Toast.makeText(CurrencyConveterActivity.this, "Error get Data Try Again ", Toast.LENGTH_LONG).show();
                    });
                    return;
                }

                String jsonResponse = response.body().string();
                JSONObject jsonObject = new JSONObject(jsonResponse);

                if (jsonObject.has("data")) {
                    JSONObject dataObject = jsonObject.getJSONObject("data");

                    if (dataObject.has(toCurrency)) {
                        double rate = dataObject.getJSONObject(toCurrency).getDouble("value");
                        double convertedValue = fromValue * rate;

                        runOnUiThread(() -> {
                            tvToValue.setText(String.format(Locale.getDefault(), "%.2f", convertedValue));
                            progressDialog.dismiss();
                        });

                    } else {
                        runOnUiThread(() -> {
                            progressDialog.dismiss();
                            relTryagain.setVisibility(View.VISIBLE);
                            Toast.makeText(CurrencyConveterActivity.this, "Currency not found in response", Toast.LENGTH_LONG).show();
                        });
                    }

                } else {
                    runOnUiThread(() -> {
                        progressDialog.dismiss();
                        relTryagain.setVisibility(View.VISIBLE);
                        Toast.makeText(CurrencyConveterActivity.this, "Unexpected API response structure", Toast.LENGTH_LONG).show();
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    relTryagain.setVisibility(View.VISIBLE);
                    Toast.makeText(CurrencyConveterActivity.this, "Failed to fetch conversion rate: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void showCurrencyDropdown(View anchorView, boolean isFromDropdown) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.currency_popup, null);
        RecyclerView recyclerView = popupView.findViewById(R.id.currencyRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        CurrencyAdapter adapter = new CurrencyAdapter(Currency_List, currency -> {
            if (isFromDropdown) {
                imgFrom.setImageResource(currency.getCountryImage());
                tvFromCurrency.setText(currency.getCountryCode());
                tvFromSymbol.setText(currency.getCountryCurrencySign());
                tvToValue.setText("0");
            } else {
                imgTo.setImageResource(currency.getCountryImage());
                tvToCurrency.setText(currency.getCountryCode());
                tvToSymbol.setText(currency.getCountryCurrencySign());
                tvToValue.setText("0");
            }
            popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_out));
            popupView.postDelayed(() -> popupWindow.dismiss(), 150);
        });

        recyclerView.setAdapter(adapter);

        popupWindow = new PopupWindow(
                popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true
        );
        popupWindow.setElevation(10f);
        popupWindow.setOutsideTouchable(true);

        int yOffset = -anchorView.getHeight() - dpToPx(2);

        popupWindow.showAsDropDown(anchorView, -60, yOffset);


        popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_in));

        popupWindow.setOnDismissListener(() -> {
            if (isFromDropdown) {
                imgFromdown.setRotation(0f);
            } else {
                imgTodown.setRotation(0f);
            }
        });
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void animateButtonPress(View view) {
        view.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(100)
                .withEndAction(() ->
                        view.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(100)
                                .start()
                )
                .start();
    }

    private void toggleArrow(ImageView arrow) {
        float currentRotation = arrow.getRotation();
        if (currentRotation == 0f) {
            arrow.setRotation(180f);
        } else {
            arrow.setRotation(0f);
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

    private void setDefaultCurrencyBasedOnLocation() {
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

            if (countryCode == null || countryCode.isEmpty()) {
                countryCode = "US";
            }

            countryCode = countryCode.toUpperCase();


            Currency currency = Currency.getInstance(new Locale("", countryCode));
            String currencyCode = currency.getCurrencyCode();


            for (CountryCurrency item : Currency_List) {
                if (item.getCountryCode().equalsIgnoreCase(currencyCode)) {


                    imgFrom.setImageResource(item.getCountryImage());
                    tvFromCurrency.setText(item.getCountryCode());
                    tvFromSymbol.setText(item.getCountryCurrencySign());


                    CountryCurrency usdCurrency = getCurrencyByCode("USD");
                    if (usdCurrency != null) {
                        imgTo.setImageResource(usdCurrency.getCountryImage());
                        tvToCurrency.setText(usdCurrency.getCountryCode());
                        tvToSymbol.setText(usdCurrency.getCountryCurrencySign());
                    }

                    break;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to detect country: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private CountryCurrency getCurrencyByCode(String code) {
        for (CountryCurrency c : Currency_List) {
            if (c.getCountryCode().equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    private void setDefaultCurrenciesUSDToINR() {
        CountryCurrency usdCurrency = getCurrencyByCode("USD");
        CountryCurrency inrCurrency = getCurrencyByCode("INR");

        if (usdCurrency != null && inrCurrency != null) {
            imgFrom.setImageResource(usdCurrency.getCountryImage());
            tvFromCurrency.setText(usdCurrency.getCountryCode());
            tvFromSymbol.setText(usdCurrency.getCountryCurrencySign());

            imgTo.setImageResource(inrCurrency.getCountryImage());
            tvToCurrency.setText(inrCurrency.getCountryCode());
            tvToSymbol.setText(inrCurrency.getCountryCurrencySign());
        }

        tvFromValue.setText("1");
        tvToValue.setText("0");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 2001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                setDefaultCurrencyBasedOnLocation();
            } else {

                setDefaultCurrenciesUSDToINR();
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
        super.onBackPressed();
        if (mInterstitialAd != null) {
            if (ProcessLifecycleOwner.get().getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.STARTED)) {
                mInterstitialAd.show(CurrencyConveterActivity.this);
            }
        } else {
            finish();
        }
    }
}
