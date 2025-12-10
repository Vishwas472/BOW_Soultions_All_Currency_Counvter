package currency.converter.all.currency.exchange.rate.Activity;


import android.Manifest;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import currency.converter.all.currency.exchange.rate.Adpter.CurrencyAdapter;
import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.OtherClass.CurrencyUpdateWorker;
import currency.converter.all.currency.exchange.rate.OtherClass.CurrencyWidget;
import currency.converter.all.currency.exchange.rate.OtherClass.Utils;
import currency.converter.all.currency.exchange.rate.R;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AddWidgetsActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private PopupWindow popupWindow;
    public LinearLayout linParent;
    private RelativeLayout relAddWidgets,
            relAddCurrency;
    public ImageView imgFromFlag,
            imgToFlag,
            imgFromdropDown,
            imgTodropDown,
            imgSwap,
            imgBack;
    private TextView tvFromCurrency,
            tvToCurrency;
    private List<CountryCurrency> new_CardList = new ArrayList<>();
    private ArrayList<CountryCurrency> Currency_List = new ArrayList<>();
    public String str_selectedFrom = "USD", str_selectedTo = "INR";
    private String str_selectedFromName = "US Dollar", str_selectedToName = "Indian Rupee";
    private int From_Flagres, To_Flagres;
    public int apiCallCount = 0;
    private AlertDialog loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addwidgets);


        initWorkManager();
        initViews();
        initCurrencyData();
        initListeners();
        showLoadingDialog();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE}, 2001);
        } else {
            detectAndSetDefaultCurrencies();
        }

        showLoadingDialog();

        fetchAndSaveExchangeRates(str_selectedFrom, () -> {
            runOnUiThread(this::hideLoadingDialog);
        });

    }

    private void initWorkManager() {
        PeriodicWorkRequest currencyUpdateWork =
                new PeriodicWorkRequest.Builder(CurrencyUpdateWorker.class, 24, TimeUnit.HOURS)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "CurrencyUpdateWork",
                ExistingPeriodicWorkPolicy.REPLACE,
                currencyUpdateWork
        );
    }

    private void initViews() {

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        linParent = findViewById(R.id.linParent);
        relAddWidgets = findViewById(R.id.relAddWidgets);
        relAddCurrency = findViewById(R.id.relAddCurrency);
        imgSwap = findViewById(R.id.imgSwap);
        imgBack = findViewById(R.id.imgBack);
        imgFromFlag = findViewById(R.id.imgFromFlag);
        imgFromdropDown = findViewById(R.id.imgFromdropDown);
        imgTodropDown = findViewById(R.id.imgTodropDown);
        imgToFlag = findViewById(R.id.imgToFlag);
        tvFromCurrency = findViewById(R.id.tvFromCurrency);
        tvToCurrency = findViewById(R.id.tvToCurrency);
    }

    private void initCurrencyData() {
        Currency_List = Utils.getAllCurrency();
        setDefaultCurrencies();
    }

    private void initListeners() {
        imgFromdropDown.setOnClickListener(v -> {
            toggleArrow(imgFromdropDown);
            showCurrencyDropdown(v, true);
        });

        imgTodropDown.setOnClickListener(v -> {
            toggleArrow(imgTodropDown);
            showCurrencyDropdown(v, false);
        });


        relAddCurrency.setOnClickListener(v -> {
            v.animate()
                    .scaleX(0.9f)
                    .scaleY(0.9f)
                    .setDuration(100)
                    .withEndAction(() -> v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start())
                    .start();

            addNewCurrencyCard();
        });


        relAddWidgets.setOnClickListener(view -> {
            view.animate()
                    .scaleX(0.9f)
                    .scaleY(0.9f)
                    .setDuration(100)
                    .withEndAction(() -> view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start())
                    .start();


            saveWidgetData();

                pinWidget();

        });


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
            swapCurrencies();
        });

        imgBack.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                onBackPressed();
            }).start();
        });
    }

    private void detectAndSetDefaultCurrencies() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                    != PackageManager.PERMISSION_GRANTED) {
                setDefaultCurrenciesUSDToINR();
                return;
            }

            String countryCode = getUserCountryCode();
            if (countryCode == null || countryCode.isEmpty()) countryCode = "US";

            Currency currency = Currency.getInstance(new Locale("", countryCode));
            String currencyCode = currency.getCurrencyCode();

            str_selectedFrom = currencyCode;


            if (str_selectedFrom.equalsIgnoreCase("INR")) {
                str_selectedTo = "USD";
            } else {
                str_selectedTo = "INR";
            }

            updateCurrencyFlagsAndNames();

        } catch (Exception e) {
            e.printStackTrace();
            setDefaultCurrenciesUSDToINR();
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

    private void setDefaultCurrenciesUSDToINR() {
        str_selectedFrom = "USD";
        str_selectedTo = "INR";
        updateCurrencyFlagsAndNames();
    }
    private void updateCurrencyFlagsAndNames() {
        for (CountryCurrency c : Currency_List) {
            if (c.getCountryCode().equalsIgnoreCase(str_selectedFrom)) {
                From_Flagres = c.getCountryImage();
                str_selectedFromName = c.getCountryName();
                imgFromFlag.setImageResource(From_Flagres);
                tvFromCurrency.setText(str_selectedFrom);
            }
            if (c.getCountryCode().equalsIgnoreCase(str_selectedTo)) {
                To_Flagres = c.getCountryImage();
                str_selectedToName = c.getCountryName();
                imgToFlag.setImageResource(To_Flagres);
                tvToCurrency.setText(str_selectedTo);
            }
        }
    }

    private void fetchAndSaveExchangeRates(String fromCurrency, Runnable onComplete) {
        apiCallCount++;

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();

        String url = "https://api.currencyapi.com/v3/latest?base_currency=" + fromCurrency;

        String apiKey = getString(R.string.currency_scan_api);

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("apikey", apiKey)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("CURRENCY_API", "Failed to fetch rates for " + fromCurrency, e);
                if (onComplete != null) runOnUiThread(onComplete);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    Log.e("CURRENCY_API", "Response failed: " + response.code());
                    if (onComplete != null) runOnUiThread(onComplete);
                    return;
                }

                String responseBody = response.body() != null ? response.body().string() : null;
                if (responseBody == null) {
                    Log.e("CURRENCY_API", "Response body is null");
                    if (onComplete != null) runOnUiThread(onComplete);
                    return;
                }

                try {
                    JSONObject jsonObject = new JSONObject(responseBody);
                    if (!jsonObject.has("data")) return;

                    JSONObject dataObject = jsonObject.getJSONObject("data");
                    JSONObject structuredRates = new JSONObject();
                    JSONObject fromRates = new JSONObject();

                    Iterator<String> keys = dataObject.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        JSONObject currencyObj = dataObject.getJSONObject(key);
                        double val = currencyObj.getDouble("value");
                        fromRates.put(key, val);
                    }

                    structuredRates.put(fromCurrency, fromRates);

                    SharedPreferences sp = getSharedPreferences("CurrencyRates", MODE_PRIVATE);
                    sp.edit()
                            .putString("rates_json", structuredRates.toString())
                            .putString("base_currency", fromCurrency)
                            .apply();

                    runOnUiThread(() -> {
                        CurrencyWidget.updateAll(AddWidgetsActivity.this);
                        if (onComplete != null) onComplete.run();
                    });

                } catch (Exception e) {
                    Log.e("CURRENCY_API", "JSON parsing error", e);
                    if (onComplete != null) runOnUiThread(onComplete);
                }
            }
        });
    }

    private void setDefaultCurrencies() {
        str_selectedFrom = "USD";
        str_selectedTo = "INR";
        for (CountryCurrency c : Currency_List) {
            if (c.getCountryCode().equalsIgnoreCase("USD")) {
                From_Flagres = c.getCountryImage();
                str_selectedFromName = c.getCountryName();
                break;
            }
        }

        for (CountryCurrency c : Currency_List) {
            if (c.getCountryCode().equalsIgnoreCase("INR")) {
                To_Flagres = c.getCountryImage();
                str_selectedToName = c.getCountryName();
                break;
            }
        }

        imgFromFlag.setImageResource(From_Flagres);
        imgFromFlag.setTag(From_Flagres);
        tvFromCurrency.setText(str_selectedFrom);

        imgToFlag.setImageResource(To_Flagres);
        imgToFlag.setTag(To_Flagres);
        tvToCurrency.setText(str_selectedTo);
    }

    private void showCurrencyDropdown(View anchorView, boolean isFromDropdown) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.currency_popup, null);
        RecyclerView recyclerView = popupView.findViewById(R.id.currencyRecyclerView);
        LinearLayout lin_bg = popupView.findViewById(R.id.lin_bg);
        lin_bg.setBackground(getDrawable(R.drawable.bg_rcv_right));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        CurrencyAdapter adapter = new CurrencyAdapter(Currency_List, currency -> {
            if (isFromDropdown) {
                showLoadingDialog();
                imgFromFlag.setImageResource(currency.getCountryImage());
                imgFromFlag.setTag(currency.getCountryImage());
                tvFromCurrency.setText(currency.getCountryCode());


                str_selectedFrom = currency.getCountryCode();
                str_selectedFromName = currency.getCountryName();
                From_Flagres = currency.getCountryImage();
                fetchAndSaveExchangeRates(str_selectedFrom, () -> {
                    runOnUiThread(this::hideLoadingDialog);
                });

            } else {
                imgToFlag.setImageResource(currency.getCountryImage());
                imgToFlag.setTag(currency.getCountryImage());
                tvToCurrency.setText(currency.getCountryCode());
                str_selectedTo = currency.getCountryCode();
                str_selectedToName = currency.getCountryName();
                To_Flagres = currency.getCountryImage();
            }

            popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_out));
            popupView.postDelayed(() -> popupWindow.dismiss(), 150);
        });


        recyclerView.setAdapter(adapter);

        popupWindow = new PopupWindow(popupView,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                true);
        popupWindow.setElevation(10f);
        popupWindow.setOutsideTouchable(true);
        popupWindow.setTouchable(true);

        int yOffset = -anchorView.getHeight() - dpToPx(2);

        popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int popupWidth = popupView.getMeasuredWidth();

        int anchorWidth = anchorView.getWidth();
        int xOffset = anchorWidth - popupWidth;
        xOffset -= dpToPx(75);

        Log.d("PopupDropdown", "anchorWidth=" + anchorWidth
                + " popupWidth=" + popupWidth
                + " xOffset=" + xOffset);


        try {
            popupWindow.showAsDropDown(anchorView, xOffset, yOffset, Gravity.END);
        } catch (Exception e) {
            popupWindow.showAsDropDown(anchorView, xOffset, yOffset);
        }

        popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_in));

        popupWindow.setOnDismissListener(() -> {
            if (isFromDropdown) {
                imgFromdropDown.setRotation(0f);
            } else {
                imgTodropDown.setRotation(0f);
            }
        });
    }

    private void toggleArrow(ImageView arrow) {
        float currentRotation = arrow.getRotation();
        if (currentRotation == 0f) {
            arrow.setRotation(180f);
        } else {
            arrow.setRotation(0f);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void saveWidgetData() {
        SharedPreferences sp = getSharedPreferences("WidgetPrefs", MODE_PRIVATE);
        new_CardList.clear();


        new_CardList.add(new CountryCurrency(
                str_selectedTo,
                str_selectedToName,
                To_Flagres
        ));


        for (int i = 0; i < linParent.getChildCount(); i++) {
            View child = linParent.getChildAt(i);
            if (child.getId() != R.id.relAddCurrency) {
                TextView txtCurrency = child.findViewById(R.id.txtCurrency);
                TextView txtFullCurrency = child.findViewById(R.id.txtCurrency);
                ImageView imgFlag = child.findViewById(R.id.imgFlag);

                if (txtCurrency != null && txtFullCurrency != null && imgFlag != null) {
                    Object tag = imgFlag.getTag();
                    int flagRes = tag instanceof Integer ? (int) tag : R.drawable.ic_no_flag;

                    new_CardList.add(new CountryCurrency(
                            txtCurrency.getText().toString(),
                            txtFullCurrency.getText().toString(),
                            flagRes
                    ));
                }
            }
        }

        try {
            JSONArray arr = new JSONArray();
            for (CountryCurrency c : new_CardList) {
                JSONObject o = new JSONObject();
                o.put("code", c.getCountryCode());
                o.put("name", c.getCountryName());
                o.put("flag", c.getCountryImage());
                arr.put(o);
            }

            sp.edit()
                    .putString("from_code", str_selectedFrom)
                    .putString("from_name", str_selectedFromName)
                    .putInt("from_flag", From_Flagres)
                    .putString("to_code", str_selectedTo)
                    .putString("to_name", str_selectedToName)
                    .putInt("to_flag", To_Flagres)
                    .putString("extra_list", arr.toString())
                    .apply();
        } catch (Exception ignored) {
        }

        CurrencyWidget.updateAll(this);
    }

    private void pinWidget() {
        AppWidgetManager awm = AppWidgetManager.getInstance(this);
        ComponentName cn = new ComponentName(this, CurrencyWidget.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (awm.isRequestPinAppWidgetSupported()) {
                awm.requestPinAppWidget(cn, null, null);
            }
        }
    }


    private void swapCurrencies() {

        String tempCode = str_selectedFrom;
        str_selectedFrom = str_selectedTo;
        str_selectedTo = tempCode;
        String tempName = str_selectedFromName;
        str_selectedFromName = str_selectedToName;
        str_selectedToName = tempName;
        int tempFlagRes = From_Flagres;
        From_Flagres = To_Flagres;
        To_Flagres = tempFlagRes;
        String tempTxt = tvFromCurrency.getText().toString();
        tvFromCurrency.setText(tvToCurrency.getText().toString());
        tvToCurrency.setText(tempTxt);
        Drawable tempFlag = imgFromFlag.getDrawable();
        imgFromFlag.setImageDrawable(imgToFlag.getDrawable());
        imgToFlag.setImageDrawable(tempFlag);
        saveWidgetData();

        showLoadingDialog();

        fetchAndSaveExchangeRates(str_selectedFrom, () -> {
            runOnUiThread(this::hideLoadingDialog);
            CurrencyWidget.updateAll(this);
        });
    }

    private void addNewCurrencyCard() {

        int dynamicCards = 0;
        for (int i = 0; i < linParent.getChildCount(); i++) {
            View child = linParent.getChildAt(i);
            if (child.findViewById(R.id.tvFirstCurrency) != null) {
                dynamicCards++;
            }
        }

        int totalCards = dynamicCards + 1;

        if (totalCards >= 4) {
            Toast.makeText(this, "Maximum 4 currencies allowed (including First Currency)", Toast.LENGTH_SHORT).show();
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        View cardView = inflater.inflate(R.layout.currency_card_widgets, linParent, false);

        TextView tvTitle = cardView.findViewById(R.id.tvFirstCurrency);
        tvTitle.setText(getOrdinal(totalCards + 1) + " Currency");

        ImageView imgFlag = cardView.findViewById(R.id.imgFlag);
        TextView txtCurrency = cardView.findViewById(R.id.txtCurrency);

        txtCurrency.setText("INR");

        for (CountryCurrency c : Currency_List) {
            if (c.getCountryCode().equalsIgnoreCase("INR")) {
                imgFlag.setImageResource(c.getCountryImage());
                imgFlag.setTag(c.getCountryImage());
                break;
            }
        }
        cardView.findViewById(R.id.img_delet).setOnClickListener(v -> {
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
            linParent.removeView(cardView);
            saveWidgetData();
            CurrencyWidget.updateAll(this);
            updateCardTitles();
        });


        cardView.findViewById(R.id.img_swap).setOnClickListener(v -> {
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

            swapCardWithLayoutFrom(imgFlag, txtCurrency);

        });


        cardView.findViewById(R.id.imgDropdown).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCurrencyDropdownForCard(view, imgFlag, txtCurrency);

            }
        });


        int index = linParent.indexOfChild(findViewById(R.id.relAddCurrency));
        linParent.addView(cardView, index);

        saveWidgetData();
        CurrencyWidget.updateAll(this);
        updateCardTitles();
    }

    private void showCurrencyDropdownForCard(View anchorView, ImageView imgFlag, TextView txtCurrency) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.currency_popup, null);
        RecyclerView recyclerView = popupView.findViewById(R.id.currencyRecyclerView);
        LinearLayout lin_bg = popupView.findViewById(R.id.lin_bg);
        lin_bg.setBackground(getDrawable(R.drawable.bg_rcv_right));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        CurrencyAdapter adapter = new CurrencyAdapter(Currency_List, currency -> {
            imgFlag.setImageResource(currency.getCountryImage());
            imgFlag.setTag(currency.getCountryImage());
            txtCurrency.setText(currency.getCountryCode());

            saveWidgetData();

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
        popupWindow.setTouchable(true);

        int yOffset = -anchorView.getHeight() - dpToPx(-30);

        popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int popupWidth = popupView.getMeasuredWidth();

        int[] location = new int[2];
        anchorView.getLocationOnScreen(location);
        int anchorX = location[0];
        int anchorY = location[1];

        int anchorWidth = anchorView.getWidth();
        int xOffset = anchorWidth - popupWidth;
        xOffset -= dpToPx(10);

        try {
            popupWindow.showAsDropDown(anchorView, xOffset, yOffset);
        } catch (Exception e) {
            popupWindow.showAtLocation(anchorView, Gravity.NO_GRAVITY, anchorX + xOffset, anchorY + anchorView.getHeight() + yOffset);
        }

        popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_in));

        popupWindow.setOnDismissListener(() -> {
            if (anchorView instanceof ImageView) {
                ((ImageView) anchorView).setRotation(0f);
            }
        });

        if (anchorView instanceof ImageView) {
            ImageView arrow = (ImageView) anchorView;
            float currentRotation = arrow.getRotation();
            arrow.setRotation(currentRotation == 0f ? 180f : 0f);
        }
    }

    private void updateCardTitles() {
        int count = 1;
        for (int i = 0; i < linParent.getChildCount(); i++) {
            View child = linParent.getChildAt(i);
            TextView tvTitle = child.findViewById(R.id.tvFirstCurrency);
            if (tvTitle != null) {
                count++;
                tvTitle.setText(getOrdinal(count) + " Currency");
            }
        }

        if (count >= 4) {
            relAddCurrency.setVisibility(View.GONE);
        } else {
            relAddCurrency.setVisibility(View.VISIBLE);
        }
    }

    private String getOrdinal(int number) {
        switch (number) {
            case 1:
                return getString(R.string.first);
            case 2:
                return getString(R.string.second);
            case 3:
                return getString(R.string.third);
            case 4:
                return getString(R.string.fourth);
            case 5:
                return getString(R.string.fifth);
            default:
                return number + "th";
        }
    }

    private void swapCardWithLayoutFrom(ImageView cardFlag, TextView cardCode) {

        showLoadingDialog();

        String tempCode = tvFromCurrency.getText().toString();
        tvFromCurrency.setText(cardCode.getText().toString());
        cardCode.setText(tempCode);


        Drawable tempFlag = imgFromFlag.getDrawable();
        imgFromFlag.setImageDrawable(cardFlag.getDrawable());
        cardFlag.setImageDrawable(tempFlag);


        Object tempTag = imgFromFlag.getTag();
        imgFromFlag.setTag(cardFlag.getTag());
        cardFlag.setTag(tempTag);

        str_selectedFrom = tvFromCurrency.getText().toString();
        From_Flagres = imgFromFlag.getTag() instanceof Integer ? (int) imgFromFlag.getTag() : R.drawable.ic_no_flag;


        saveWidgetData();
        fetchAndSaveExchangeRates(str_selectedFrom, () -> {
            runOnUiThread(this::hideLoadingDialog);
            CurrencyWidget.updateAll(this);
        });
    }

    private void showLoadingDialog() {
        if (loadingDialog == null) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setCancelable(false);
            builder.setView(R.layout.dialog_loading);
            loadingDialog = builder.create();
        }
        loadingDialog.show();
    }

    private void hideLoadingDialog() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 2001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                detectAndSetDefaultCurrencies();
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
        finish();
    }
}