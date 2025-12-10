package currency.converter.all.currency.exchange.rate.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;

import java.util.ArrayList;
import java.util.Locale;

import currency.converter.all.currency.exchange.rate.Adpter.LangugesAdapter;
import currency.converter.all.currency.exchange.rate.EpicCommon.Epic_const;
import currency.converter.all.currency.exchange.rate.EpicCommon.PrefManager;
import currency.converter.all.currency.exchange.rate.HomeActivity;
import currency.converter.all.currency.exchange.rate.Model.LanguageListModal;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.OtherClass.LocaleHelper;
import currency.converter.all.currency.exchange.rate.R;

public class LangugesActivity extends BaseActivity {

    private Toolbar toolbar;
    private ImageView imgOkay,
            imgBack;
    private RecyclerView rcvLanguges;
    private ArrayList<LanguageListModal> languge_list;
    private String str_languge;
    private LangugesAdapter AdpterLanaguges;
    private SharedPreferences preferences;
    private static final String PREFS_NAME = "LanguagePrefs";
    private static final String KEY_LANGUAGE = "selected_language";

    private NativeAd nativeAd;
    void LoadNative() {
        AdLoader.Builder builder = new AdLoader.Builder(this, Epic_const.NATIVE_ADVANCE_AD_PUB_ID);

        builder.forNativeAd(new NativeAd.OnNativeAdLoadedListener() {
            @Override
            public void onNativeAdLoaded(NativeAd nativeAd) {
                boolean isDestroyed = false;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    isDestroyed = isDestroyed();
                }
                if (isDestroyed || isFinishing() || isChangingConfigurations()) {
                    nativeAd.destroy();
                    return;
                }

                // Clean up the old native ad
                if (LangugesActivity.this.nativeAd != null) {
                    LangugesActivity.this.nativeAd.destroy();
                }

                LangugesActivity.this.nativeAd = nativeAd;

                FrameLayout frameLayout = findViewById(R.id.fl_adplaceholder);
                NativeAdView adView = (NativeAdView) getLayoutInflater().inflate(R.layout.layout_native_ad, null);

                populateNativeAdView(nativeAd, adView);

                frameLayout.removeAllViews();
                frameLayout.addView(adView);
            }
        });

        AdLoader adLoader = builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(LoadAdError loadAdError) {
                Log.e("AdLoadError", "Failed to load native ad: " + loadAdError.getMessage());
            }
        }).build();

        AdRequest adRequest = new AdRequest.Builder().build();
        adLoader.loadAd(adRequest);
    }
    private void populateNativeAdView(NativeAd nativeAd, NativeAdView adView) {
        View mediaView = adView.findViewById(R.id.ad_media);
        View headlineView = adView.findViewById(R.id.ad_headline);
        View bodyView = adView.findViewById(R.id.ad_body);
        View callToActionView = adView.findViewById(R.id.ad_call_to_action);
        View iconView = adView.findViewById(R.id.ad_app_icon);
        View priceView = adView.findViewById(R.id.ad_price);
        View starRatingView = adView.findViewById(R.id.ad_stars);
        View storeView = adView.findViewById(R.id.ad_store);
        View advertiserView = adView.findViewById(R.id.ad_advertiser);

        if (mediaView instanceof MediaView) {
            adView.setMediaView((MediaView) mediaView);
            ((MediaView) mediaView).setMediaContent(nativeAd.getMediaContent());
        }

        if (headlineView instanceof TextView) {
            adView.setHeadlineView(headlineView);
            ((TextView) headlineView).setText(nativeAd.getHeadline());
        }

        if (bodyView instanceof TextView) {
            adView.setBodyView(bodyView);
            if (nativeAd.getBody() != null) {
                bodyView.setVisibility(View.VISIBLE);
                ((TextView) bodyView).setText(nativeAd.getBody());
            } else {
                bodyView.setVisibility(View.GONE); // hide if not available
            }
        }

        if (callToActionView instanceof Button) {
            adView.setCallToActionView(callToActionView);
            if (nativeAd.getCallToAction() != null) {
                callToActionView.setVisibility(View.VISIBLE);
                ((Button) callToActionView).setText(nativeAd.getCallToAction());
            } else {
                callToActionView.setVisibility(View.GONE);
            }
        }

        if (iconView instanceof ImageView) {
            adView.setIconView(iconView);
            if (nativeAd.getIcon() != null) {
                ((ImageView) iconView).setImageDrawable(nativeAd.getIcon().getDrawable());
                iconView.setVisibility(View.VISIBLE);
            } else {
                iconView.setVisibility(View.GONE);
            }
        }

        if (priceView instanceof TextView) {
            adView.setPriceView(priceView);
            if (nativeAd.getPrice() != null) {
                priceView.setVisibility(View.VISIBLE);
                ((TextView) priceView).setText(nativeAd.getPrice());
            } else {
                priceView.setVisibility(View.GONE);
            }
        }

        if (storeView instanceof TextView) {
            adView.setStoreView(storeView);
            if (nativeAd.getStore() != null) {
                storeView.setVisibility(View.VISIBLE);
                ((TextView) storeView).setText(nativeAd.getStore());
            } else {
                storeView.setVisibility(View.GONE);
            }
        }

        if (starRatingView instanceof RatingBar) {
            adView.setStarRatingView(starRatingView);
            if (nativeAd.getStarRating() != null) {
                ((RatingBar) starRatingView).setRating(nativeAd.getStarRating().floatValue());
                starRatingView.setVisibility(View.VISIBLE);
            } else {
                starRatingView.setVisibility(View.GONE);
            }
        }

        if (advertiserView instanceof TextView) {
            adView.setAdvertiserView(advertiserView);
            if (nativeAd.getAdvertiser() != null) {
                advertiserView.setVisibility(View.VISIBLE);
                ((TextView) advertiserView).setText(nativeAd.getAdvertiser());
            } else {
                advertiserView.setVisibility(View.GONE);
            }
        }

        // Finally, set the native ad
        adView.setNativeAd(nativeAd);
    }
    PrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_languges);


        prefManager = new PrefManager(LangugesActivity.this);
        if (!prefManager.getvalue()) {
            if (Epic_const.isActive_adMob) {
                LoadNative();
            }
        }

        initViews();
        initSharedPreferences();
        addLanguage();
        setupClickListeners();

        boolean fromSplash = getIntent().getBooleanExtra("from_splash", false);
        if (fromSplash) {
            imgBack.setVisibility(View.GONE);
        } else {
            imgBack.setVisibility(View.VISIBLE);
        }

        imgBack.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                onBackPressed();
            }).start();
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        rcvLanguges = findViewById(R.id.rcvLanguges);
        imgBack = findViewById(R.id.imgBack);
        imgOkay = findViewById(R.id.imgOkay);

    }

    private void initSharedPreferences() {
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        str_languge = preferences.getString(KEY_LANGUAGE, getDeviceDefaultLanguage());
    }

    private void setupClickListeners() {
        imgOkay.setOnClickListener(v -> {
            String selectedLangCode = AdpterLanaguges.getSelectedLanguageCode();
            preferences.edit().putString(KEY_LANGUAGE, selectedLangCode).apply();
            LocaleHelper.setLocale(LangugesActivity.this, selectedLangCode);
            Intent refresh = new Intent(LangugesActivity.this, HomeActivity.class);
            refresh.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(refresh);

        });
    }

    private String getDeviceDefaultLanguage() {
        Locale locale = Locale.getDefault();
        String lang = locale.getLanguage().toLowerCase();

        switch (lang) {
            case "en":
                return "en";
            case "hi":
                return "hi";
            case "ar":
                return "ar";
            case "pt":
                return "pt";
            case "in":
            case "id":
                return "in";
            case "es":
                return "es";
            case "fr":
                return "fr";
            case "ko":
                return "ko";
            case "ja":
                return "ja";
            case "zh":
            case "zh_cn":
            case "zh_tw":
                return "zh";
            case "th":
                return "th";
            case "tr":
                return "tr";
            case "fil":
            case "tl":
                return "fil";
            case "ms":
                return "ms";
            default:
                return "en";
        }
    }

    private void addLanguage() {
        languge_list = new ArrayList<>();

        languge_list.add(new LanguageListModal(R.drawable.ic_us, "English", "en"));
        languge_list.add(new LanguageListModal(R.drawable.ic_india, "HINDI", "hi"));
        languge_list.add(new LanguageListModal(R.drawable.ic_arabic, "ARABIC", "ar"));
        languge_list.add(new LanguageListModal(R.drawable.ic_brazil, "PORTUGUESE(BRAZIL)", "pt"));
        languge_list.add(new LanguageListModal(R.drawable.ic_indonesia, "INDONESIAN", "in"));
        languge_list.add(new LanguageListModal(R.drawable.spain_1, "SPANISH", "es"));
        languge_list.add(new LanguageListModal(R.drawable.ic_korean, "KOREAN", "ko"));
        languge_list.add(new LanguageListModal(R.drawable.ic_japanese, "JAPANESE", "ja"));
        languge_list.add(new LanguageListModal(R.drawable.ic_chinese_, "Mandarin Chinese", "zh"));
        languge_list.add(new LanguageListModal(R.drawable.ic_thai, "THAI", "th"));
        languge_list.add(new LanguageListModal(R.drawable.ic_turkey, "Turkish", "tr"));
        languge_list.add(new LanguageListModal(R.drawable.ic_filipino, "Filipino", "fil"));
        languge_list.add(new LanguageListModal(R.drawable.malaysia_1, "Malay", "ms"));
        languge_list.add(new LanguageListModal(R.drawable.france_1, "FRENCH", "fr"));

        AdpterLanaguges = new LangugesAdapter(LangugesActivity.this, languge_list, str_languge);
        rcvLanguges.setLayoutManager(new LinearLayoutManager(LangugesActivity.this));
        rcvLanguges.setAdapter(AdpterLanaguges);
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