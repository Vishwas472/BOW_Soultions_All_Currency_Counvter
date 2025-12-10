package currency.converter.all.currency.exchange.rate.Activity;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import currency.converter.all.currency.exchange.rate.Adpter.CurrencyAdapter;
import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.Model.CountryCurrencyMap;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.OtherClass.Utils;
import currency.converter.all.currency.exchange.rate.R;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CurrencyDetailsActivity extends BaseActivity {
    public Toolbar toolbar;
    private PopupWindow popupWindow;
    public RelativeLayout relConverstion,
            relTryagain;
    public LinearLayout linFacevalue,
            linCurrency,
            linCountry;
    public ImageView imgBanknote,
            imgFromdown,
            imgBack,
            imgFromFlag,
            imgToFlag;
    public TextView tvValuesymbole,
            tvCurrency,
            tvCountry,
            tvInformation,
            tvTocurrency,
            tvFromSymbole,
            tvConvertedValue;
    public ArrayList<CountryCurrency> Currency_List = new ArrayList<>();
    public View View;
    public String FromCode = "";
    public double denomValue = 0;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency_details);

        initViews();
        Currency_List = Utils.getAllCurrency();
        handleIncomingImage();
        setupClickListeners();
        hideOptionalViews();

    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        linFacevalue = findViewById(R.id.linFacevalue);
        linCurrency = findViewById(R.id.linCurrency);
        linCountry = findViewById(R.id.linCountry);
        tvValuesymbole = findViewById(R.id.tvValuesymbole);
        tvCurrency = findViewById(R.id.tvCurrency);
        tvInformation = findViewById(R.id.tvInformation);
        tvCountry = findViewById(R.id.tvCountry);
        tvTocurrency = findViewById(R.id.tvTocurrency);
        tvFromSymbole = findViewById(R.id.tvFromSymbole);
        tvConvertedValue = findViewById(R.id.tvConvertedValue);
        imgBanknote = findViewById(R.id.imgBanknote);
        imgFromdown = findViewById(R.id.imgFromdown);
        imgToFlag = findViewById(R.id.imgToFlag);
        imgFromFlag = findViewById(R.id.imgFromFlag);
        imgBack = findViewById(R.id.imgBack);
        relConverstion = findViewById(R.id.relConverstion);
        relTryagain = findViewById(R.id.relTryagain);
        View = findViewById(R.id.View);

    }

    private void handleIncomingImage() {
        String imageUriString = getIntent().getStringExtra("image_uri");
        if (imageUriString != null) {
            Uri imageUri = Uri.parse(imageUriString);
            loadBitmapFromUri(imageUri);
        } else {
            Toast.makeText(this, "No image received", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        imgBack.setOnClickListener(v ->
                applyPressAnimation(v, this::onBackPressed)
        );
        imgFromdown.setOnClickListener(v -> {
            toggleArrow(imgFromdown);
            showCurrencyDropdown(v, true);
        });
        relTryagain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(CurrencyDetailsActivity.this, CurrencyScanActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

    }

    private void hideOptionalViews() {
        linFacevalue.setVisibility(android.view.View.GONE);
        linCurrency.setVisibility(android.view.View.GONE);
        linCountry.setVisibility(android.view.View.GONE);
        View.setVisibility(android.view.View.GONE);
        relConverstion.setVisibility(android.view.View.GONE);
    }

    private void showCurrencyDropdown(View anchorView, boolean isFromDropdown) {
        View popupView = LayoutInflater.from(this).inflate(R.layout.currency_popup, null);
        RecyclerView recyclerView = popupView.findViewById(R.id.currencyRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        CurrencyAdapter adapter = new CurrencyAdapter(Currency_List, currency -> {
            if (isFromDropdown) {
                tvTocurrency.setText(currency.getCountryCode());
                imgToFlag.setImageResource(currency.getCountryImage());
                tvFromSymbole.setText(currency.getCountryCurrencySign());
            }

            popupView.startAnimation(AnimationUtils.loadAnimation(this, R.anim.popup_fade_out));
            popupView.postDelayed(() -> popupWindow.dismiss(), 150);


            String fromCurrency = FromCode;
            String toCurrency = tvTocurrency.getText().toString().trim();

            if (!fromCurrency.isEmpty() && !toCurrency.isEmpty()) {
                Dialog loadingDialog = showLoadingDialog("Converting currency...");

                double parsedDenom = 0;
                try {
                    String valueText = tvValuesymbole.getText().toString().trim();
                    String numericPart = valueText.split(" ")[0].replaceAll("[^0-9.]", "");
                    denomValue = Double.parseDouble(numericPart);

                } catch (Exception e) {
                    denomValue = 0;

                }

                convertCurrency(fromCurrency, toCurrency, denomValue, new ConversionCallback() {
                    @Override
                    public void onSuccess(double convertedAmount) {
                        runOnUiThread(() -> {
                            tvConvertedValue.setText(String.format("%.2f %s", convertedAmount, toCurrency));
                            loadingDialog.dismiss();
                        });
                    }

                    @Override
                    public void onFailure() {
                        runOnUiThread(() -> {
                            tvConvertedValue.setText("Conversion failed");
                            loadingDialog.dismiss();
                        });
                    }
                });
            }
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
            }
        });
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void toggleArrow(ImageView arrow) {
        float currentRotation = arrow.getRotation();
        if (currentRotation == 0f) {
            arrow.setRotation(180f);
        } else {
            arrow.setRotation(0f);
        }
    }

    private void applyPressAnimation(View view, Runnable action) {
        view.animate().scaleX(0.90f).scaleY(0.90f).setDuration(80).withEndAction(() -> {
            view.animate().scaleX(1f).scaleY(1f).setDuration(80).withEndAction(action);
        });
    }

    private void loadBitmapFromUri(Uri uri) {
        Dialog loadingDialog = showLoadingDialog("Analyzing banknote...");

        new Thread(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(uri);
                Bitmap original = BitmapFactory.decodeStream(inputStream);
                inputStream.close();

                if (original != null) {
                    Bitmap resized = resizeBitmap(original, 512);
                    runOnUiThread(() -> imgBanknote.setImageBitmap(resized));

                    analyzeImageWithOpenAI(resized, 0, loadingDialog);
                }
            } catch (Exception e) {
                Log.e("BanknoteApp", "Error loading image", e);
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    tvValuesymbole.setText("Error loading image");
                });
            }
        }).start();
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

    private Bitmap resizeBitmap(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float scale = Math.min((float) maxSize / width, (float) maxSize / height);
        return Bitmap.createScaledBitmap(bitmap, (int) (width * scale), (int) (height * scale), true);
    }

    private void analyzeImageWithOpenAI(Bitmap bitmap, int retryCount, Dialog loadingDialog) {
        new Thread(() -> {
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
                String base64Image = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);

                JSONObject textInput = new JSONObject();
                textInput.put("type", "input_text");
                textInput.put("text",
                        "You are a banknote recognition AI. Identify the following from the image: " +
                                "1. Currency denomination (numeric value) " +
                                "2. Currency symbol (like ₹, $, €, etc.) " +
                                "3. Country name " +
                                "4. Country code (ISO 2-letter or 3-letter code) " +
                                "Return strictly in this JSON format: " +
                                "{\"denomination\": \"<numeric value>\", " +
                                "\"symbol\": \"<currency symbol>\", " +
                                "\"country\": \"<country name>\", " +
                                "\"country_code\": \"<ISO code>\"}.");

                JSONObject imageInput = new JSONObject();
                imageInput.put("type", "input_image");
                imageInput.put("image_url", "data:image/jpeg;base64," + base64Image);

                JSONArray contentArray = new JSONArray();
                contentArray.put(textInput);
                contentArray.put(imageInput);

                JSONObject inputObj = new JSONObject();
                inputObj.put("role", "user");
                inputObj.put("content", contentArray);

                JSONArray inputArray = new JSONArray();
                inputArray.put(inputObj);

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("model", "o4-mini");
                jsonBody.put("input", inputArray);

                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(60, TimeUnit.SECONDS)
                        .readTimeout(120, TimeUnit.SECONDS)
                        .build();

                MediaType mediaType = MediaType.parse("application/json; charset=utf-8");
                RequestBody body = RequestBody.create(jsonBody.toString(), mediaType);

                String OPENAI_API_KEY = getString(R.string.openAi_api);

                Request request = new Request.Builder()
                        .url("https://api.openai.com/v1/responses")
                        .header("Authorization", "Bearer " + OPENAI_API_KEY)
                        .post(body)
                        .build();

                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        Log.e("BanknoteApp", "OpenAI request failed", e);
                        runOnUiThread(() -> {
                            loadingDialog.dismiss();
                            tvValuesymbole.setText("API request failed");
                            tvConvertedValue.setText("Conversion skipped");
                        });
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        String resBody = response.body() != null ? response.body().string() : "";
                        Log.d("BanknoteApp", "API Response: " + resBody);

                        if (!response.isSuccessful()) {
                            if (response.code() == 429 && retryCount < 3) {
                                try {
                                    Thread.sleep(2000);
                                } catch (InterruptedException ignored) {
                                }
                                analyzeImageWithOpenAI(bitmap, retryCount + 1, loadingDialog);
                                return;
                            }
                            runOnUiThread(() -> {
                                loadingDialog.dismiss();
                                tvValuesymbole.setText("API error: " + response.code());
                                tvConvertedValue.setText("Conversion skipped");
                            });
                            return;
                        }

                        try {
                            JSONObject resultObj = parseOpenAIResponse(resBody);
                            final String denomination = resultObj.optString("denomination", "0");
                            final String symbol = resultObj.optString("symbol", "");
                            final String country = resultObj.optString("country", "Unknown");
                            final String countryCode = resultObj.optString("country_code", "");
                            Log.d("LLLSLSLSL", "denomination : " + denomination);
                            Log.d("LLLSLSLSL", "symbol : " + symbol);
                            Log.d("LLLSLSLSL", "country : " + country);
                            Log.d("LLLSLSLSL", "countryCode : " + countryCode);
                            Map<String, CountryCurrencyMap.CurrencyInfo> map = CountryCurrencyMap.getMap();
                            CountryCurrencyMap.CurrencyInfo info = map.get(countryCode);

                            double parsedDenom = 0;
                            try {
                                parsedDenom = Double.parseDouble(denomination);
                            } catch (NumberFormatException ignored) {
                            }

                            if (info == null) {
                                runOnUiThread(() -> {
                                    tvInformation.setText("Does't identify Bank Note ");
                                    linCountry.setVisibility(android.view.View.GONE);
                                    linFacevalue.setVisibility(android.view.View.VISIBLE);
                                    linCurrency.setVisibility(android.view.View.VISIBLE);
                                    tvValuesymbole.setText(denomination + " " + symbol);
                                    tvCountry.setText(country);
                                    tvCurrency.setText("Unknown Currency");
                                    imgFromFlag.setImageResource(R.drawable.ic_no_flag);
                                    tvConvertedValue.setText("Conversion skipped");
                                    View.setVisibility(android.view.View.GONE);
                                    relConverstion.setVisibility(android.view.View.GONE);
                                    relTryagain.setVisibility(android.view.View.VISIBLE);
                                    loadingDialog.dismiss();
                                });
                                return;
                            }


                            FromCode = info.code;
                            String toCurrency = tvTocurrency.getText().toString().trim();


                            if (toCurrency.isEmpty()) {
                                final double finalParsedDenom = parsedDenom;
                                runOnUiThread(() -> {

                                    tvValuesymbole.setText(denomination + " " + symbol);
                                    tvCountry.setText(country);
                                    tvCurrency.setText(info.code + " - " + info.name);
                                    imgFromFlag.setImageResource(info.imageResId);
                                    tvConvertedValue.setText("Select target currency");
                                    View.setVisibility(android.view.View.VISIBLE);
                                    relConverstion.setVisibility(android.view.View.GONE);
                                    relTryagain.setVisibility(android.view.View.GONE);
                                    loadingDialog.dismiss();
                                });
                                return;
                            }

                            double finalParsedDenom = parsedDenom;
                            ConversionCallback callback = new ConversionCallback() {
                                @Override
                                public void onSuccess(double convertedAmount) {
                                    runOnUiThread(() -> {

                                        linCountry.setVisibility(android.view.View.VISIBLE);
                                        linFacevalue.setVisibility(android.view.View.VISIBLE);
                                        linCurrency.setVisibility(android.view.View.VISIBLE);
                                        View.setVisibility(android.view.View.VISIBLE);
                                        relConverstion.setVisibility(android.view.View.VISIBLE);

                                        denomValue = 0;
                                        try {
                                            denomValue = Double.parseDouble(denomination);
                                        } catch (NumberFormatException e) {
                                            denomValue = 0;
                                        }

                                        tvValuesymbole.setText(denomination + " " + symbol);
                                        tvCountry.setText(country);
                                        tvCurrency.setText(info.code + " - " + info.name);
                                        imgFromFlag.setImageResource(info.imageResId);

                                        tvConvertedValue.setText(String.format("%.2f %s", convertedAmount, toCurrency));

                                        View.setVisibility(android.view.View.VISIBLE);
                                        relConverstion.setVisibility(android.view.View.VISIBLE);
                                        relTryagain.setVisibility(android.view.View.GONE);
                                        loadingDialog.dismiss();
                                    });
                                }

                                @Override
                                public void onFailure() {
                                    runOnUiThread(() -> {
                                        tvInformation.setText("Does't identify Bank Note ");
                                        tvValuesymbole.setText(denomination + " " + symbol);
                                        tvCountry.setText(country);
                                        tvCurrency.setText(info.code + " - " + info.name);
                                        imgFromFlag.setImageResource(info.imageResId);

                                        tvConvertedValue.setText("Conversion failed");
                                        View.setVisibility(android.view.View.VISIBLE);
                                        relConverstion.setVisibility(android.view.View.GONE);
                                        relTryagain.setVisibility(android.view.View.VISIBLE);
                                        loadingDialog.dismiss();
                                    });
                                }
                            };

                            convertCurrency(info.code, toCurrency, finalParsedDenom, callback);

                        } catch (Exception e) {
                            Log.e("BanknoteApp", "Parsing error", e);
                            runOnUiThread(() -> {
                                loadingDialog.dismiss();
                                tvValuesymbole.setText("Unknown");
                                tvConvertedValue.setText("Conversion skipped");
                            });
                        }

                    }
                });

            } catch (Exception e) {
                Log.e("BanknoteApp", "Exception in analyzeImageWithOpenAI", e);
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    tvValuesymbole.setText("Error processing image");
                    tvConvertedValue.setText("Conversion skipped");
                });
            }
        }).start();
    }

    private void convertCurrency(String fromCode, String toCode, double amount, ConversionCallback callback) {
        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(60, TimeUnit.SECONDS)
                        .readTimeout(120, TimeUnit.SECONDS)
                        .build();

                String apiKey = getString(R.string.currency_scan_api);

                String url = "https://api.currencyapi.com/v3/latest?apikey=" + apiKey
                        + "&base_currency=" + fromCode + "&currencies=" + toCode;

                Request request = new Request.Builder()
                        .url(url)
                        .get()
                        .build();

                Response response = client.newCall(request).execute();
                if (!response.isSuccessful()) {
                    Log.e("CurrencyApp", "CurrencyAPI request failed: " + response.code());
                    callback.onFailure();
                    return;
                }

                String resBody = response.body() != null ? response.body().string() : "";
                JSONObject json = new JSONObject(resBody);
                JSONObject data = json.getJSONObject("data").getJSONObject(toCode);
                double rate = data.getDouble("value");
                double convertedAmount = amount * rate;
                Log.d("CurrencyApp", "Converted Value: " + convertedAmount);

                callback.onSuccess(convertedAmount);

            } catch (Exception e) {
                Log.e("CurrencyApp", "Conversion error", e);
                callback.onFailure();
            }
        }).start();
    }

    private JSONObject parseOpenAIResponse(String res) {
        try {
            JSONObject obj = new JSONObject(res);
            JSONArray outputArray = obj.optJSONArray("output");
            if (outputArray != null && outputArray.length() > 0) {
                for (int i = 0; i < outputArray.length(); i++) {
                    JSONObject outputItem = outputArray.getJSONObject(i);
                    if (outputItem.has("content")) {
                        JSONArray contentItems = outputItem.getJSONArray("content");
                        for (int j = 0; j < contentItems.length(); j++) {
                            JSONObject contentObj = contentItems.getJSONObject(j);
                            if ("output_text".equals(contentObj.optString("type"))) {
                                String text = contentObj.optString("text", "{}").trim();
                                if (text.startsWith("{") && text.endsWith("}")) {
                                    return new JSONObject(text);
                                }
                            }
                        }
                    }
                }
            }
        } catch (JSONException e) {
            Log.e("BanknoteApp", "Error parsing response JSON", e);
        }
        return new JSONObject();
    }
    interface ConversionCallback {
        void onSuccess(double convertedAmount);

        void onFailure();
    }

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