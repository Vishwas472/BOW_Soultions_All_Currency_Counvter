package currency.converter.all.currency.exchange.rate.OtherClass;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Looper;
import android.os.Handler;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

import org.json.JSONArray;
import org.json.JSONException;

import currency.converter.all.currency.exchange.rate.R;

// CurrencyWidget.java
public class CurrencyWidget extends AppWidgetProvider {

    public static final String PREFS_NAME = "CalculatorWidgetPrefs";
    private static final String PREFS_WIDGET = "WidgetPrefs";
    public static final String KEY_INPUT = "current_input";
    private static final String KEY_FROM_CODE = "from_code";
    private static final String KEY_FROM_FLAG = "from_flag";
    private static final String KEY_EXTRA_LIST = "extra_list";
    private static final String ACTION_BUTTON_CLICK = "com.currency.currency.BUTTON_CLICK";

    private static final int[] BUTTONS = {
            R.id.rel_0, R.id.rel_1, R.id.rel_2, R.id.rel_3,
            R.id.rel_4, R.id.rel_5, R.id.rel_6, R.id.rel_7,
            R.id.rel_8, R.id.rel_9, R.id.rel_dot,
            R.id.rel_Clear, R.id.rel_Delete,
            R.id.rel_plus, R.id.rel_minus, R.id.rel_multiple, R.id.rel_Divide,
            R.id.rel_percent, R.id.rel_equal, R.id.rel_doubleZero
    };

    public static void updateAll(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        ComponentName cn = new ComponentName(context, CurrencyWidget.class);
        int[] widgetIds = mgr.getAppWidgetIds(cn);

        for (int id : widgetIds) {
            updateAppWidget(context, mgr, id);
        }
    }

    private static void updateAppWidget(Context ctx, AppWidgetManager mgr, int widgetId) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS_WIDGET, Context.MODE_PRIVATE);
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        String fromCode = sp.getString(KEY_FROM_CODE, "EUR");
        int fromFlag = sp.getInt(KEY_FROM_FLAG, R.drawable.ic_no_flag);
        String input = prefs.getString(KEY_INPUT, "0");

        RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.widgets_multicurrencyconveter);
        views.setTextViewText(R.id.from_currency, fromCode);
        views.setImageViewResource(R.id.From_flag, fromFlag);
        views.setTextViewText(R.id.value_from, input);
        adjustTextSize(views, input);

        String json = sp.getString(KEY_EXTRA_LIST, "[]");
        boolean hasData = hasData(json);
        views.setViewVisibility(R.id.extra_container, hasData ? View.VISIBLE : View.GONE);

        // Setup RemoteViewsService for ListView
        Intent svcIntent = new Intent(ctx, WidgetService.class);
        svcIntent.putExtra(KEY_INPUT, input);
        svcIntent.setData(Uri.parse("widget://" + System.currentTimeMillis()));
        views.setRemoteAdapter(R.id.extra_container, svcIntent);

        // Register buttons
        registerButtons(ctx, views);

        mgr.updateAppWidget(widgetId, views);

        // Force delayed update for API 16
        new Handler(Looper.getMainLooper()).postDelayed(() ->
                mgr.notifyAppWidgetViewDataChanged(widgetId, R.id.extra_container), 100);
    }

    private static void adjustTextSize(RemoteViews views, String input) {
        int length = input.length();
        int textSize;
        if (length <= 6) textSize = 28;
        else if (length <= 10) textSize = 24;
        else if (length <= 15) textSize = 20;
        else if (length <= 20) textSize = 16;
        else textSize = 12;

        views.setTextViewTextSize(R.id.value_from, TypedValue.COMPLEX_UNIT_SP, textSize);
    }

    private static boolean hasData(String json) {
        try {
            JSONArray arr = new JSONArray(json);
            return arr.length() > 0;
        } catch (JSONException e) {
            return false;
        }
    }

    private static void registerButtons(Context ctx, RemoteViews views) {
        for (int btn : BUTTONS) {
            Intent intent = new Intent(ctx, CurrencyWidget.class)
                    .setAction(ACTION_BUTTON_CLICK)
                    .putExtra("buttonId", btn);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    ctx, btn, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(btn, pendingIntent);
        }
    }

    private static boolean isNumberButton(int id) {
        return id >= R.id.rel_0 && id <= R.id.rel_9;
    }

    private static String buttonValue(int id) {
        return String.valueOf(id - R.id.rel_0);
    }

    private static String evaluateExpression(String expr) {
        try {
            expr = expr.replace("%", "/100");
            Expression expression = new ExpressionBuilder(expr).build();
            double result = expression.evaluate();
            return (result == (long) result) ? String.valueOf((long) result) : String.valueOf(result);
        } catch (Exception e) {
            return "Error";
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        for (int widgetId : appWidgetIds) {
            if (!prefs.contains(KEY_INPUT)) {
                prefs.edit().putString(KEY_INPUT, "0").apply();
            }

            updateAppWidget(context, appWidgetManager, widgetId);
        }
    }


    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);

        if (!ACTION_BUTTON_CLICK.equals(intent.getAction())) return;

        int buttonId = intent.getIntExtra("buttonId", -1);
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String input = prefs.getString(KEY_INPUT, "0");

        if (buttonId == R.id.rel_Clear) {
            input = "0";
        }
        else if (buttonId == R.id.rel_Delete) {
            input = (input.length() > 1) ? input.substring(0, input.length() - 1) : "0";
        }
        else if (buttonId == R.id.rel_dot) {
            if (!input.contains(".")) input += ".";
        }
        else if (buttonId == R.id.rel_plus) {
            if (!input.endsWith("+")) input += "+";
        }
        else if (buttonId == R.id.rel_minus) {
            if (!input.endsWith("-")) input += "-";
        }
        else if (buttonId == R.id.rel_multiple) {
            if (!input.endsWith("*")) input += "*";
        }
        else if (buttonId == R.id.rel_Divide) {
            if (!input.endsWith("/")) input += "/";
        }
        else if (buttonId == R.id.rel_percent) {
            input += "%";
        }
        else if (buttonId == R.id.rel_equal) {
            input = evaluateExpression(input);
        }
        else if (buttonId == R.id.rel_doubleZero) {
            if (!input.equals("0")) input += "00";
        }
        else if (isNumberButton(buttonId)) {
            String pressed = buttonValue(buttonId);
            if (input.equals("0")) input = pressed;
            else input += pressed;
        }

        prefs.edit().putString(KEY_INPUT, input).apply();
        updateAll(context);
    }


}
