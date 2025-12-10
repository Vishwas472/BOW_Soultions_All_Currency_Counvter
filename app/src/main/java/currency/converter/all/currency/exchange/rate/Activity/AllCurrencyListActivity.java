package currency.converter.all.currency.exchange.rate.Activity;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.PointF;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSmoothScroller;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import currency.converter.all.currency.exchange.rate.Adpter.CurrencyAdapterWithHeader;
import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.Model.AllCurrencyListModel;
import currency.converter.all.currency.exchange.rate.OtherClass.BaseActivity;
import currency.converter.all.currency.exchange.rate.OtherClass.Utils;
import currency.converter.all.currency.exchange.rate.R;

public class AllCurrencyListActivity extends BaseActivity {
    private Toolbar toolbar;
    private RecyclerView rcvAllcurrency;
    private LinearLayout linAlphabet;
    private EditText edtSearch;
    private ImageView imgClose,imgBack;
    private List<CountryCurrency> Currency_list;
    private List<AllCurrencyListModel> Word_ItemList;
    private Map<String, Integer> alphabetToPositionMaplist = new HashMap<>();
    private List<TextView> alphabetIndexList = new ArrayList<>();
    private CurrencyAdapterWithHeader AdpterCurrencyHeader;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_allcurrencylist);

        initViews();
        setupRecyclerView();
        setupAlphabetIndex();
        setupSearchListener();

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

        rcvAllcurrency = findViewById(R.id.rcvAllcurrency);
        linAlphabet = findViewById(R.id.linAlphabet);
        edtSearch = findViewById(R.id.edtSearch);
        imgClose = findViewById(R.id.imgClose);
        imgBack = findViewById(R.id.imgBack);
    }
    private void setupRecyclerView() {
        Currency_list = Utils.getAllCurrency();
        Collections.sort(Currency_list, (c1, c2) -> c1.getCountryName().compareToIgnoreCase(c2.getCountryName()));


        buildItemList(Currency_list);

        rcvAllcurrency.setLayoutManager(new LinearLayoutManager(this));
        AdpterCurrencyHeader = new CurrencyAdapterWithHeader(Word_ItemList);
        rcvAllcurrency.setAdapter(AdpterCurrencyHeader);

        setupAlphabetIndex();


        if (!Word_ItemList.isEmpty() && Word_ItemList.get(0).getType() == AllCurrencyListModel.TYPE_HEADER) {
            highlightLetter(Word_ItemList.get(0).getHeader());
        }
        rcvAllcurrency.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rcvAllcurrency, int dx, int dy) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) rcvAllcurrency.getLayoutManager();
                if (layoutManager != null) {
                    int firstVisible = layoutManager.findFirstVisibleItemPosition();
                    if (firstVisible >= 0 && firstVisible < Word_ItemList.size()) {
                        AllCurrencyListModel visibleItem = Word_ItemList.get(firstVisible);
                        String letterToHighlight;
                        if (visibleItem.getType() == AllCurrencyListModel.TYPE_HEADER) {
                            letterToHighlight = visibleItem.getHeader();
                        } else {
                            letterToHighlight = findHeaderForPosition(firstVisible);
                        }
                        highlightLetter(letterToHighlight);
                    }
                }
            }
        });
    }
    private void setupAlphabetIndex() {
        linAlphabet.removeAllViews();
        alphabetIndexList.clear();
        for (char c = 'A'; c <= 'Z'; c++) {
            final String letterChar = String.valueOf(c);
            TextView letter = new TextView(this);
            letter.setText(letterChar);
            letter.setTextSize(12f);
            letter.setPadding(0, 5, 0, 5);
            letter.setGravity(Gravity.CENTER);
            letter.setTextColor(ContextCompat.getColor(this, R.color.chart_colour));
            letter.setOnClickListener(v -> {
                scrollToLetter(letterChar);
                highlightLetter(letterChar);
            });
            linAlphabet.addView(letter);
            alphabetIndexList.add(letter);
        }
    }
    private void setupSearchListener() {
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                imgClose.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                filterList(query);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        imgClose.setOnClickListener(v -> {
            edtSearch.setText("");
            imgClose.setVisibility(View.GONE);
        });
    }
    private void buildItemList(List<CountryCurrency> list) {
        Word_ItemList = new ArrayList<>();
        alphabetToPositionMaplist.clear();
        String lastHeader = "";
        for (CountryCurrency cc : list) {
            String firstLetter = cc.getCountryName().substring(0, 1).toUpperCase();
            if (!firstLetter.equals(lastHeader)) {
                lastHeader = firstLetter;
                Word_ItemList.add(new AllCurrencyListModel(firstLetter));
                alphabetToPositionMaplist.put(firstLetter, Word_ItemList.size() - 1);
            }
            Word_ItemList.add(new AllCurrencyListModel(cc));
        }
        if (AdpterCurrencyHeader != null) {
            AdpterCurrencyHeader.updateList(Word_ItemList);
        }
    }
    private void filterList(String query) {
        if (query.isEmpty()) {
            buildItemList(Currency_list);
        } else {
            List<CountryCurrency> filtered = new ArrayList<>();
            for (CountryCurrency cc : Currency_list) {
                if (cc.getCountryName().toLowerCase().contains(query.toLowerCase())) {
                    filtered.add(cc);
                }
            }
            buildItemList(filtered);
        }
    }
    private String findHeaderForPosition(int position) {
        for (int i = position; i >= 0; i--) {
            AllCurrencyListModel item = Word_ItemList.get(i);
            if (item.getType() == AllCurrencyListModel.TYPE_HEADER) {
                return item.getHeader();
            }
        }
        return "";
    }
    private void scrollToLetter(String letter) {
        if (alphabetToPositionMaplist.containsKey(letter)) {
            int pos = alphabetToPositionMaplist.get(letter);
            LinearLayoutManager layoutManager = (LinearLayoutManager) rcvAllcurrency.getLayoutManager();
            if (layoutManager != null) {
                RecyclerView.SmoothScroller smoothScroller = new LinearSmoothScroller(this) {
                    @Override
                    public PointF computeScrollVectorForPosition(int targetPosition) {
                        return layoutManager.computeScrollVectorForPosition(targetPosition);
                    }

                    @Override
                    protected int getVerticalSnapPreference() {
                        return SNAP_TO_START;
                    }
                };
                smoothScroller.setTargetPosition(pos);
                layoutManager.startSmoothScroll(smoothScroller);
            }
        }
    }
    private void highlightLetter(String letter) {
        for (TextView tv : alphabetIndexList) {
            if (tv.getText().toString().equals(letter)) {
                tv.setTextColor(Color.parseColor("#FD7642"));
            } else {
                tv.setTextColor(Color.BLACK);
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
