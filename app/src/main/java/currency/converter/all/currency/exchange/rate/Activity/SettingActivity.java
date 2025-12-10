package currency.converter.all.currency.exchange.rate.Activity;

import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Objects;

import currency.converter.all.currency.exchange.rate.EpicCommon.Privacy_Policy_activity;
import currency.converter.all.currency.exchange.rate.HomeActivity;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.R;

public class SettingActivity extends BaseActivity {
    private Toolbar toolbar;
    RelativeLayout relWidget, relLanguages, relContactUs, relShareApp, relRateUs, relPrivacyPolicy;
    ImageView imgBack;
    private static final int STAR_COUNT = 5;
    private ImageView[] starImageViews = new ImageView[STAR_COUNT];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);


        initViews();
        setupClickListeners();

    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        relWidget = findViewById(R.id.relWidget);
        relLanguages = findViewById(R.id.relLanguages);
        relContactUs = findViewById(R.id.relContactUs);
        relShareApp = findViewById(R.id.relShareApp);
        relRateUs = findViewById(R.id.relRateUs);
        relPrivacyPolicy = findViewById(R.id.relPrivacyPolicy);
        imgBack = findViewById(R.id.imgBack);
    }

    private void setupClickListeners() {

        relWidget.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                Intent intent = new Intent(SettingActivity.this, AddWidgetsActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }).start();
        });


        relLanguages.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                Intent intent = new Intent(SettingActivity.this, LangugesActivity.class);
                startActivity(intent);
            }).start();
        });


        relContactUs.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }).start();

            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("message/rfc822");
            i.putExtra(Intent.EXTRA_EMAIL, new String[]{"epicstudio2017@gmail.com"});
            i.putExtra(Intent.EXTRA_SUBJECT, "");
            i.putExtra(Intent.EXTRA_TEXT, "");
            try {
                startActivity(Intent.createChooser(i, "Send mail..."));
            } catch (ActivityNotFoundException ex) {
            }
        });


        relPrivacyPolicy.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }).start();

            Intent intent = new Intent(getApplicationContext(), Privacy_Policy_activity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        });


        relShareApp.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }).start();

            if (isOnline()) {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, "Hi! I'm using a great Currency Converter application. Check it out:http://play.google.com/store/apps/details?id=" + getPackageName());
                share.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(Intent.createChooser(share, "Share with Friends"));
            } else {

                Toast toast = Toast.makeText(getApplicationContext(), "No Internet Connection..", Toast.LENGTH_SHORT);
                toast.setGravity(Gravity.CENTER | Gravity.CENTER_HORIZONTAL, 0, 0);
                toast.show();

            }
        });

        relRateUs.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
            }).start();
            ShowRateDialog();
        });

        imgBack.setOnClickListener(view -> {
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction(() -> {
                view.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                onBackPressed();
            }).start();
        });

    }

    private void ShowRateDialog() {

        Dialog dialog = new Dialog(SettingActivity.this);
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
                    Toast.makeText(SettingActivity.this, "Please provide a rating before continuing.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (currentRating[0] <= 3) {
                    String feedback = edt_feedback.getText().toString().trim();
                    if (feedback.isEmpty()) {
                        Toast.makeText(SettingActivity.this, "Please provide feedback", Toast.LENGTH_SHORT).show();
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

    private void setupCustomRatingBar(float[] currentRating, LinearLayout ratingBarLayout, ImageView img_rate, TextView txt_Rate_this, TextView txt_request, ImageView img_cancel, RelativeLayout rel_rate, TextView txt_rate, LinearLayout lin_feedback) {

        int betweenMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 14, getResources().getDisplayMetrics());

        int sideMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, getResources().getDisplayMetrics());

        for (int i = 0; i < STAR_COUNT; i++) {
            final int index = i;
            ImageView star = new ImageView(SettingActivity.this);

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

    public boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()) {
            return true;
        }
        return false;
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