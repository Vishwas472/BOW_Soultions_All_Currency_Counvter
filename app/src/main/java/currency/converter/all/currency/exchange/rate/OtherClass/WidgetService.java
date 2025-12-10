package currency.converter.all.currency.exchange.rate.OtherClass;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.TypedValue;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;

import currency.converter.all.currency.exchange.rate.R;

// WidgetService.java
public class WidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new WidgetFactory(getApplicationContext(), intent);
    }

    static class WidgetFactory implements RemoteViewsFactory {

        private final Context ctx;
        private final List<CountryCurrency> items = new CopyOnWriteArrayList<>();
        private static final String PREFS_WIDGET = "WidgetPrefs";
        private static final String PREFS_NAME = "CalculatorWidgetPrefs";
        private static final String KEY_EXTRA_LIST = "extra_list";
        private static final String KEY_FROM_CODE = "from_code";
        private static final String KEY_INPUT = "current_input";

        WidgetFactory(Context context, Intent intent) {
            this.ctx = context.getApplicationContext();
        }

        @Override
        public void onCreate() {}

        @Override
        public void onDestroy() { items.clear(); }

        @Override
        public void onDataSetChanged() {
            SharedPreferences sp = ctx.getSharedPreferences(PREFS_WIDGET, Context.MODE_PRIVATE);
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

            String json = sp.getString(KEY_EXTRA_LIST, "[]");
            String fromCode = sp.getString(KEY_FROM_CODE, "USD");
            String input = prefs.getString(KEY_INPUT, "1");
            double amount = parseAmount(input);

            SharedPreferences ratesSp = ctx.getSharedPreferences("CurrencyRates", Context.MODE_PRIVATE);
            String ratesJson = ratesSp.getString("rates_json", "{}");

            JSONObject allRates;
            try { allRates = new JSONObject(ratesJson); } catch (Exception e) { allRates = new JSONObject(); }

            JSONObject baseRates = allRates.optJSONObject(fromCode);
            if (baseRates != null) try { baseRates.put(fromCode, 1.0); } catch (JSONException ignored) {}

            List<CountryCurrency> tempItems = new ArrayList<>();
            try {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    String code = o.optString("code", "N/A");
                    String name = o.optString("name", "");
                    int flag = o.optInt("flag", R.drawable.ic_no_flag);

                    CountryCurrency it = new CountryCurrency(code, name, flag);
                    double rate = (baseRates != null) ? baseRates.optDouble(code, 0) : 0;
                    if (rate == 0 && code.equals(fromCode)) rate = 1.0;

                    it.setConvertedValue(new DecimalFormat("#,##0.####").format(rate * amount));
                    tempItems.add(it);
                }
            } catch (Exception ignored) {}

            items.clear();
            items.addAll(tempItems);
        }

        private double parseAmount(String input) {
            if (input == null || input.isEmpty() || input.equals("0")) return 0.0;
            try { return Double.parseDouble(input.replace("%", "/100")); }
            catch (Exception e) { return 0.0; }
        }

        @Override
        public int getCount() { return items.size(); }

        @Override
        public RemoteViews getViewAt(int pos) {
            if (items.isEmpty()) {
                Toast.makeText(ctx, "EMPYY", Toast.LENGTH_SHORT).show();
                return null;
            }

            CountryCurrency it = items.get(pos);
            RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.item_widgets_currency_list);
            rv.setImageViewResource(R.id.rowFlag, it.getCountryImage());
            rv.setTextViewText(R.id.rowText, it.getCountryCode());
            rv.setTextViewText(R.id.rowValue, it.getConvertedValue());

            int length = it.getConvertedValue().length();
            float textSize = (length <= 6) ? 24f : (length <= 9) ? 20f : (length <= 12) ? 16f : 12f;
            rv.setTextViewTextSize(R.id.rowValue, TypedValue.COMPLEX_UNIT_SP, textSize);

            return rv;
        }

        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) { return position; }
        @Override public boolean hasStableIds() { return true; }
    }
}
