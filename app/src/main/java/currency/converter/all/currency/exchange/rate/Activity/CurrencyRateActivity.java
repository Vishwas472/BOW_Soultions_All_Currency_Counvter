package currency.converter.all.currency.exchange.rate.Activity;


import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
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

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.gson.JsonObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Currency;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import currency.converter.all.currency.exchange.rate.Adpter.CurrencyAdapter;
import currency.converter.all.currency.exchange.rate.Adpter.RatesAdapter;
import currency.converter.all.currency.exchange.rate.EpicCommon.Epic_const;
import currency.converter.all.currency.exchange.rate.EpicCommon.PrefManager;
import currency.converter.all.currency.exchange.rate.Interface.FrankfurterApi;
import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.Model.GraphRatesModel;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.OtherClass.Utils;
import currency.converter.all.currency.exchange.rate.R;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CurrencyRateActivity extends BaseActivity {
    private Toolbar toolbar;
    private PopupWindow popupWindow;
    private FrankfurterApi api;
    private LineChart lineChart;
    private ProgressBar progressBar;
    private RecyclerView rcvRates;
    private ImageView imgFromFlag,
            imgToFlag,
            imgFromdropDown,
            imgTodropDown,
            imgBack,
            imgSwap;
    private TextView tvFromCurrency,
            tvToCurrency,
            tvTodayrate,
            tvToSymbol;
    private TextView[] textViews;
    private View[] lines;
    private LinearLayout[] tabs;
    private RatesAdapter Adpterrates;
    private List<CountryCurrency> Currency_list = new ArrayList<>();
    private List<GraphRatesModel> rate_List = new ArrayList<>();
    private String selectedFrom = "";
    private String selectedTo = "";
    private static final String BASE_URL = "https://api.frankfurter.app/";
    private static final String TAG = "CurrencyRateActivity";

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
    RelativeLayout layout;

    private AdSize getAdSize() {
        Display display = getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);
        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;
        int adWidth = (int) (widthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currencyrate);


        prefManager = new PrefManager(CurrencyRateActivity.this);
        layout = (RelativeLayout) findViewById(R.id.adView);
        if (!prefManager.getvalue()) {
            if (Epic_const.isActive_adMob) {
                LoadAD();
                com.google.android.gms.ads.AdView adView = new com.google.android.gms.ads.AdView(this);
                adView.setAdSize(getAdSize());
                adView.setAdUnitId(Epic_const.BANNER_AD_PUB_ID);
                layout.addView(adView);
                AdRequest adRequest = new AdRequest.Builder().build();
                adView.loadAd(adRequest);

            }
        }


        initViews();
        initTabs();
        initRecycler();
        initListeners();
        initGraphDataFlow();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE}, 2001);
        } else {
            detectAndSetDefaultCurrency();
        }


    }
    private void detectAndSetDefaultCurrency() {
        try {
            String countryCode = getUserCountryCode();
            if (countryCode == null || countryCode.isEmpty()) {
                countryCode = "US";
            }

            Currency currency = Currency.getInstance(new Locale("", countryCode));
            String currencyCode = currency.getCurrencyCode();

            selectedFrom = currencyCode;


            if (selectedFrom.equalsIgnoreCase("INR")) {
                selectedTo = "USD";
            } else {
                selectedTo = "INR";
            }

            Log.d(TAG, "Detected Country: " + countryCode + " → Base: " + selectedFrom);

            updateCurrencyUI();
            selectTab(0);
            fetchDataForTab(0);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to detect currency", Toast.LENGTH_SHORT).show();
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
    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);


        lineChart = findViewById(R.id.lineChart);
        progressBar = findViewById(R.id.progressBar);
        imgFromFlag = findViewById(R.id.imgFromFlag);
        imgToFlag = findViewById(R.id.imgToFlag);
        imgFromdropDown = findViewById(R.id.imgFromdropDown);
        imgTodropDown = findViewById(R.id.imgTodropDown);
        imgBack = findViewById(R.id.imgBack);
        imgSwap = findViewById(R.id.imgSwap);
        tvFromCurrency = findViewById(R.id.tvFromCurrency);
        tvTodayrate = findViewById(R.id.tvTodayrate);
        tvToSymbol = findViewById(R.id.tvToSymbol);
        tvToCurrency = findViewById(R.id.tvToCurrency);
    }

    private void initTabs() {
        textViews = new TextView[]{
                findViewById(R.id.text_7d),
                findViewById(R.id.text_14d),
                findViewById(R.id.text_1m),
                findViewById(R.id.text_1y),
                findViewById(R.id.text_2y),
                findViewById(R.id.text_all)
        };

        lines = new View[]{
                findViewById(R.id.line_7d),
                findViewById(R.id.line_14d),
                findViewById(R.id.line_1m),
                findViewById(R.id.line_1y),
                findViewById(R.id.line_2y),
                findViewById(R.id.line_all)
        };

        tabs = new LinearLayout[]{
                findViewById(R.id.tab_7d),
                findViewById(R.id.tab_14d),
                findViewById(R.id.tab_1m),
                findViewById(R.id.tab_1y),
                findViewById(R.id.tab_2y),
                findViewById(R.id.tab_all)
        };

        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(v -> {
                selectTab(index);
                fetchDataForTab(index);
            });
        }
    }

    private void initListeners() {
        imgSwap.setOnClickListener(v -> {
            v.animate()
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(100)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start())
                    .start();

            String temp = selectedFrom;
            selectedFrom = selectedTo;
            selectedTo = temp;
            updateCurrencyUI();
            selectTab(0);
            fetchDataForTab(0);
        });


        imgFromdropDown.setOnClickListener(v -> {
            toggleArrow(imgFromdropDown);
            showCurrencyDropdown(v, true);
        });

        imgTodropDown.setOnClickListener(v -> {
            toggleArrow(imgTodropDown);
            showCurrencyDropdown(v, false);
        });

        imgBack.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                onBackPressed();
            }).start();
        });
    }

    private void initRecycler() {
        rcvRates = findViewById(R.id.rcvRates);
        rcvRates.setLayoutManager(new LinearLayoutManager(this));
        Adpterrates = new RatesAdapter(rate_List);
        rcvRates.setAdapter(Adpterrates);
    }

    private void initGraphDataFlow() {
        Currency_list = Utils.getAllCurrencyGraph();
        setupRetrofit();
        setupChart();
        updateCurrencyUI();
        selectTab(0);
        fetchDataForTab(0);
    }

    private void fetchDataForTab(int index) {
        String startDate;
        String endDate = getTodayDate();

        switch (index) {
            case 0:
                startDate = getDateNDaysAgo(7);
                break;
            case 1:
                startDate = getDateNDaysAgo(14);
                break;
            case 2:
                startDate = getDateNDaysAgo(30);
                break;
            case 3:
                startDate = getDateNDaysAgo(365);
                break;
            case 4:
                startDate = getDateNDaysAgo(730);
                break;
            case 5:
                startDate = getDateNDaysAgo(5 * 365);
                break;
            default:
                startDate = getDateNDaysAgo(7);
                break;
        }

        fetchData(startDate, endDate);
    }

    private void selectTab(int index) {
        for (int i = 0; i < textViews.length; i++) {
            textViews[i].setTextColor(getResources().getColor(i == index ? R.color.oranage : R.color.chart_colour));
            lines[i].setVisibility(i == index ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private void setupRetrofit() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(FrankfurterApi.class);
    }

    private void setupChart() {
        lineChart.getDescription().setEnabled(false);
        lineChart.setNoDataText("Select a range to load data");

        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(ContextCompat.getColor(this, R.color.chart_colour));

        YAxis leftAxis = lineChart.getAxisLeft();
        leftAxis.setDrawGridLines(true);
        leftAxis.setDrawAxisLine(true);
        leftAxis.setTextColor(ContextCompat.getColor(this, R.color.chart_colour));

        lineChart.getAxisRight().setEnabled(false);
    }

    private void showCurrencyDropdown(View anchorView, boolean isFromDropdown) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.currency_popup, null);
        RecyclerView recyclerView = popupView.findViewById(R.id.currencyRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        CurrencyAdapter adapter = new CurrencyAdapter(Currency_list, currency -> {
            if (isFromDropdown) {
                selectedFrom = currency.getCountryCode();
            } else {
                selectedTo = currency.getCountryCode();
            }
            updateCurrencyUI();
            selectTab(0);
            fetchDataForTab(0);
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
            if (isFromDropdown) imgFromdropDown.setRotation(0f);
            else imgTodropDown.setRotation(0f);
        });
    }

    private void toggleArrow(ImageView arrow) {
        float currentRotation = arrow.getRotation();
        arrow.setRotation(currentRotation == 0f ? 180f : 0f);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void updateCurrencyUI() {
        CountryCurrency fromItem = findCurrencyItem(selectedFrom);
        CountryCurrency toItem = findCurrencyItem(selectedTo);

        if (fromItem != null) {
            imgFromFlag.setImageResource(fromItem.getCountryImage());
            tvFromCurrency.setText(fromItem.getCountryCode());
        }
        if (toItem != null) {
            imgToFlag.setImageResource(toItem.getCountryImage());
            tvToCurrency.setText(toItem.getCountryCode());
            tvToSymbol.setText(toItem.getCountryCurrencySign());
        }
    }

    private CountryCurrency findCurrencyItem(String code) {
        for (CountryCurrency item : Currency_list) {
            if (item.getCountryCode().equalsIgnoreCase(code)) return item;
        }
        return null;
    }

    private void fetchData(String startDate, String endDate) {
        progressBar.setVisibility(View.VISIBLE);
        lineChart.clear();
        rate_List.clear();
        Adpterrates.notifyDataSetChanged();

        String range = startDate + ".." + endDate;
        Log.d(TAG, "Fetching range: " + range);

        api.getRates(range, selectedFrom, selectedTo).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject json = response.body();
                    if (json.has("rates")) {
                        drawChart(json.getAsJsonObject("rates"));
                    } else {
                        lineChart.setNoDataText("No data available.");
                        tvTodayrate.setText("-");
                    }
                } else {
                    lineChart.setNoDataText("API Error: " + response.code());
                    tvTodayrate.setText("-");
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                lineChart.setNoDataText("Network Error.");
                tvTodayrate.setText("-");
            }
        });
    }

    private void drawChart(JsonObject rates) {
        List<String> dates = new ArrayList<>(rates.keySet());
        Collections.sort(dates);

        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        rate_List.clear();
        double previousRate = -1;

        for (int i = 0; i < dates.size(); i++) {
            String date = dates.get(i);
            double value = rates.getAsJsonObject(date).get(selectedTo).getAsDouble();
            entries.add(new Entry(i, (float) value));
            labels.add(date);

            double change = previousRate == -1 ? 0 : value - previousRate;
            rate_List.add(new GraphRatesModel(date, value, change));
            previousRate = value;
        }

        Adpterrates.notifyDataSetChanged();

        if (!entries.isEmpty()) {
            double latestRate = rates.getAsJsonObject(dates.get(dates.size() - 1)).get(selectedTo).getAsDouble();
            tvTodayrate.setText(String.format(Locale.getDefault(), "%.2f", latestRate));
        } else {
            tvTodayrate.setText("No rate available");
            lineChart.setNoDataText("No exchange rate data.");
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, selectedFrom + " → " + selectedTo);
        dataSet.setColor(getResources().getColor(R.color.oranage));
        dataSet.setLineWidth(2f);
        dataSet.setDrawCircles(false);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        Drawable gradientDrawable = ContextCompat.getDrawable(this, R.drawable.fade_blue);
        dataSet.setFillDrawable(gradientDrawable);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        lineChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                int index = (int) value;
                if (index >= 0 && index < labels.size()) {
                    if (labels.size() > 10 && index % (labels.size() / 10 + 1) != 0)
                        return "";
                    return labels.get(index);
                }
                return "";
            }
        });

        lineChart.getXAxis().setGranularity(1f);
        lineChart.getXAxis().setGranularityEnabled(true);
        lineChart.animateX(800);
        lineChart.invalidate();
    }

    private String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private String getDateNDaysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
    }

    private void setDefaultCurrenciesUSDToINR() {
        selectedFrom = "USD";
        selectedTo = "INR";
        updateCurrencyUI();
        selectTab(0);
        fetchDataForTab(0);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 2001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                detectAndSetDefaultCurrency();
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
                mInterstitialAd.show(CurrencyRateActivity.this);
            }
        } else {
            finish();
        }
    }
}
