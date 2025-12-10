package currency.converter.all.currency.exchange.rate.Adpter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.R;

public class CurrencyAdapter extends RecyclerView.Adapter<CurrencyAdapter.CurrencyViewHolder> {

    private List<CountryCurrency> currencyList;
    private OnCurrencyClickListener listener;

    public interface OnCurrencyClickListener {
        void onCurrencyClick(CountryCurrency currency);
    }

    public CurrencyAdapter(List<CountryCurrency> currencyList, OnCurrencyClickListener listener) {
        this.currencyList = currencyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CurrencyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_currencylist, parent, false);
        return new CurrencyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CurrencyViewHolder holder, int position) {
        CountryCurrency currency = currencyList.get(position);
        holder.flagImage.setImageResource(currency.getCountryImage());
        holder.currencyCode.setText(currency.getCountryCode());
        holder.itemView.setOnClickListener(v -> listener.onCurrencyClick(currency));
    }

    @Override
    public int getItemCount() {
        return currencyList.size();
    }

    class CurrencyViewHolder extends RecyclerView.ViewHolder {
        ImageView flagImage;
        TextView currencyCode;

        public CurrencyViewHolder(@NonNull View itemView) {
            super(itemView);
            flagImage = itemView.findViewById(R.id.flagImage);
            currencyCode = itemView.findViewById(R.id.currencyCode);
        }
    }
}
