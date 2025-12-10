package currency.converter.all.currency.exchange.rate.Activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import currency.converter.all.currency.exchange.rate.EpicCommon.PrefManager;
import currency.converter.all.currency.exchange.rate.EpicCommon.Privacy_Policy_activity;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.R;

public class SubscriptionActivity extends BaseActivity {
    public TextView tvScan, tvScanDescription, txt_restore, privacyPolicyText;
    TextView txtMonthPrice, txtHalfYearPrice, txtYearPrice;
    public LinearLayout linMonthly, linYearly, linLifeTime, linSelectedLayout;
    public RelativeLayout relCountiune;
    public ImageView imgClose;
    public String selectedPlan = "Yearly";


    private BillingClient billingClient;
    private ProductDetails monthlyProduct, halfYearProduct, yearlyProduct;
    private ProductDetails selectedProduct;
    private final List<ProductDetails> allProductDetails = new ArrayList<>();
    PrefManager prefManager;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);

        tvScan = findViewById(R.id.tvScan);
        tvScanDescription = findViewById(R.id.tvScanDescription);
        linMonthly = findViewById(R.id.linMonthly);
        linYearly = findViewById(R.id.linYearly);
        linLifeTime = findViewById(R.id.linLifeTime);
        relCountiune = findViewById(R.id.relCountiune);
        imgClose = findViewById(R.id.imgClose);
        txtMonthPrice = findViewById(R.id.txtMonthPrice);
        txtHalfYearPrice = findViewById(R.id.txtHalfYearPrice);
        txtYearPrice = findViewById(R.id.txtYearPrice);
        txt_restore = findViewById(R.id.txt_restore);
        privacyPolicyText = findViewById(R.id.privacyPolicyText);

        prefManager = new PrefManager(SubscriptionActivity.this);
        setupBillingClient();


        String text = "<font color='#FFFFFF'>Currency </font><font color='#FD7642'>Scan</font>";
        tvScan.setText(Html.fromHtml(text));

        String text2 = "Purchase premium and enjoy\n" + "Currency Scan feature. It lets you\n" + "instantly identify any currency's\n" + "country, code, and face value — just\n" + "point and scan.";

        String coloredText = text2.replace("identify", "<font color='#FD7642'>identify</font>").replace("country", "<font color='#FD7642'>country</font>").replace("code", "<font color='#FD7642'>code</font>").replace("face", "<font color='#FD7642'>face</font>");

        tvScanDescription.setText(Html.fromHtml(coloredText));
        setSelectedLayout(linYearly, "Yearly");

        linMonthly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setSelectedLayout(linMonthly, "Monthly");
                selectedProduct = monthlyProduct;
            }
        });
        linYearly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setSelectedLayout(linYearly, "Yearly");
                selectedProduct = yearlyProduct;
            }
        });
        linLifeTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setSelectedLayout(linLifeTime, "Lifetime");
                selectedProduct = halfYearProduct;
            }
        });

        relCountiune.setOnClickListener(view -> {
            animateClick(view, this::onContinueClicked);
        });

        txt_restore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                restorePurchases();
            }
        });

        privacyPolicyText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SubscriptionActivity.this, Privacy_Policy_activity.class);
                startActivity(intent);
            }
        });

        imgClose.setOnClickListener(v -> {
            animateClick(v, () -> finish());
        });


    }

    private void animateClick(View view, Runnable action) {
        view.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).withEndAction(() -> {
            view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();

            if (action != null) action.run();
        }).start();
    }

    private void setSelectedLayout(LinearLayout layout, String planName) {
        linMonthly.setBackgroundResource(R.drawable.bg_plan_unselected);
        linYearly.setBackgroundResource(R.drawable.bg_plan_unselected);
        linLifeTime.setBackgroundResource(R.drawable.bg_plan_unselected);

        layout.setScaleX(0.95f);
        layout.setScaleY(0.95f);
        layout.setBackgroundResource(R.drawable.bg_plan_selected);
        layout.animate().scaleX(1f).scaleY(1f).setDuration(200).start();

        linSelectedLayout = layout;
        selectedPlan = planName;
    }


    private void onContinueClicked() {
        linMonthly.setBackgroundResource(R.drawable.bg_plan_unselected);
        linYearly.setBackgroundResource(R.drawable.bg_plan_unselected);
        linLifeTime.setBackgroundResource(R.drawable.bg_plan_unselected);


        if (selectedProduct != null) {
//                    Toast.makeText(PurchaseScreenActivity.this, "" + selectedProduct.getProductId() + " " + selectedProduct.getSubscriptionOfferDetails().get(0)
//                            .getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice(), Toast.LENGTH_SHORT).show();
            startPurchase(selectedProduct);
        } else {
            Toast.makeText(SubscriptionActivity.this, "Please select a subscription", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBillingClient() {

        billingClient = BillingClient.newBuilder(this).enablePendingPurchases().setListener(this::onPurchasesUpdated).build();

        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {

                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    querySubscriptions();
                } else {
                    Log.e("BillingDebug", "Billing setup failed: " + billingResult.getDebugMessage());
                }
            }

            @Override
            public void onBillingServiceDisconnected() {
                Log.e("BillingDebug", "Billing service disconnected.");
            }
        });
    }


    private void querySubscriptions() {
        List<QueryProductDetailsParams.Product> subs = Arrays.asList(QueryProductDetailsParams.Product.newBuilder().setProductId("currency_sub_monthly").setProductType(BillingClient.ProductType.SUBS).build(), QueryProductDetailsParams.Product.newBuilder().setProductId("currency_sub_halfyear").setProductType(BillingClient.ProductType.SUBS).build(), QueryProductDetailsParams.Product.newBuilder().setProductId("currency_sub_yearly").setProductType(BillingClient.ProductType.SUBS).build());

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder().setProductList(subs).build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && productDetailsList != null) {
                allProductDetails.addAll(productDetailsList);

                for (ProductDetails pd : allProductDetails) {

                    String price;

                    if (pd.getProductType().equals(BillingClient.ProductType.SUBS) && pd.getSubscriptionOfferDetails() != null && !pd.getSubscriptionOfferDetails().isEmpty()) {

                        price = pd.getSubscriptionOfferDetails().get(0).getPricingPhases().getPricingPhaseList().get(0).getFormattedPrice();


                    } else if (pd.getProductType().equals(BillingClient.ProductType.INAPP) && pd.getOneTimePurchaseOfferDetails() != null) {

                        price = pd.getOneTimePurchaseOfferDetails().getFormattedPrice();
                    } else {
                        price = "0";
                    }

                    switch (pd.getProductId()) {
                        case "currency_sub_monthly":
                            monthlyProduct = pd;
                            runOnUiThread(() -> txtMonthPrice.setText(price));
                            break;
                        case "currency_sub_halfyear":
                            halfYearProduct = pd;
                            runOnUiThread(() -> txtHalfYearPrice.setText(price));
                            break;
                        case "currency_sub_yearly":
                            yearlyProduct = pd;
                            selectedProduct = yearlyProduct;
                            runOnUiThread(() -> txtYearPrice.setText(price));
                            break;

                    }
                }
            } else {
                Log.e("BillingDebug", "Subscription products not loaded.");
            }
        });
    }


    private void startPurchase(ProductDetails pd) {
        BillingFlowParams.ProductDetailsParams.Builder builder = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(pd);

        if (pd.getProductType().equals(BillingClient.ProductType.SUBS)) {
            String offerToken = pd.getSubscriptionOfferDetails().get(0).getOfferToken();
            builder.setOfferToken(offerToken);
        }

        BillingFlowParams params = BillingFlowParams.newBuilder().setProductDetailsParamsList(Collections.singletonList(builder.build())).build();

        billingClient.launchBillingFlow(this, params);
    }

    private void onPurchasesUpdated(BillingResult result, List<Purchase> purchases) {
        if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                handlePurchase(purchase);
            }
        }
    }

    private void handlePurchase(Purchase purchase) {
        if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged()) {
            AcknowledgePurchaseParams params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.getPurchaseToken()).build();

            billingClient.acknowledgePurchase(params, billingResult -> {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    String pid = purchase.getProducts().get(0);

                    if (pid.equals(PrefManager.REMOVE_ADS_PRODUCT_ID)) {
                        Toast.makeText(this, "Remove Ads successful!", Toast.LENGTH_SHORT).show();
                        prefManager.setvalue(true);
                    } else {
                        Toast.makeText(this, "Subscription successful!", Toast.LENGTH_SHORT).show();
                        prefManager.setvalue(true);
                        prefManager.setLockvalue(true);
                    }
                }
            });
        }
    }

    private void restorePurchases() {
        billingClient.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(), (billingResult, purchases) -> {
            boolean foundActive = false;
            for (Purchase p : purchases) {
                if (p.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                    foundActive = true;
                    if (!p.isAcknowledged()) {
                        AcknowledgePurchaseParams params = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build();

                        billingClient.acknowledgePurchase(params, ackResult -> {
                            if (ackResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                                Toast.makeText(this, "Subscription restored!", Toast.LENGTH_SHORT).show();
                                prefManager.setvalue(true);
                                prefManager.setLockvalue(true);
                            }
                        });
                    } else {
                        Toast.makeText(this, "Subscription already active.", Toast.LENGTH_SHORT).show();
                        prefManager.setvalue(true);
                        prefManager.setLockvalue(true);
                    }
                }
            }

            if (!foundActive) {
                Toast.makeText(this, "No active subscriptions found.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}