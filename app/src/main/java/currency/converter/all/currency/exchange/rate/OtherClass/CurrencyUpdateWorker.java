package currency.converter.all.currency.exchange.rate.OtherClass;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONObject;

import java.util.Iterator;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CurrencyUpdateWorker extends Worker {

    public CurrencyUpdateWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {

        SharedPreferences sp = getApplicationContext().getSharedPreferences("WidgetPrefs", Context.MODE_PRIVATE);
        String fromCurrency = sp.getString("from_code", "USD");

        fetchAndSaveExchangeRates(getApplicationContext(), fromCurrency);

        return Result.success();
    }

    private void fetchAndSaveExchangeRates(Context context, String fromCurrency) {
        try {
            OkHttpClient client = new OkHttpClient();

            Request request = new Request.Builder()
                    .url("https://currencyconverter9.p.rapidapi.com/fetch-all?from=" + fromCurrency)
                    .get()
                    .addHeader("x-rapidapi-key", "8df72f6db4msheaa9bfff5d3e16cp1e9916jsn7ebed26b83cf")
                    .addHeader("x-rapidapi-host", "currencyconverter9.p.rapidapi.com")
                    .build();

            Response response = client.newCall(request).execute();

            if (!response.isSuccessful() || response.body() == null) {
                Log.e("CurrencyUpdateWorker", "Failed to fetch rates");
                return;
            }

            String responseBody = response.body().string();
            JSONObject jsonObject = new JSONObject(responseBody);
            if (!jsonObject.has("results")) return;

            JSONObject results = jsonObject.getJSONObject("results");
            JSONObject structuredRates = new JSONObject();
            JSONObject fromRates = new JSONObject();

            Iterator<String> keys = results.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                double val = results.optDouble(key, 0);
                fromRates.put(key, val);
            }

            structuredRates.put(fromCurrency, fromRates);

            SharedPreferences spRates = context.getSharedPreferences("CurrencyRates", Context.MODE_PRIVATE);
            spRates.edit()
                    .putString("rates_json", structuredRates.toString())
                    .putString("base_currency", fromCurrency)
                    .apply();

            CurrencyWidget.updateAll(context);

        } catch (Exception e) {
            Log.e("CurrencyUpdateWorker", "Error updating currency rates", e);
        }
    }
}
