package currency.converter.all.currency.exchange.rate.Adpter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import org.jspecify.annotations.NonNull;

import java.util.List;

import currency.converter.all.currency.exchange.rate.Model.CountryCurrency;
import currency.converter.all.currency.exchange.rate.Model.AllCurrencyListModel;
import currency.converter.all.currency.exchange.rate.R;

public class CurrencyAdapterWithHeader extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<AllCurrencyListModel> items;

    public CurrencyAdapterWithHeader(List<AllCurrencyListModel> items) {
        this.items = items;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }


    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView txtHeader;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            txtHeader = itemView.findViewById(R.id.txtHeader);
        }
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView txtCurrencyName,txtCoutryName;
        ImageView flagImage;
        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCurrencyName = itemView.findViewById(R.id.txtCurrencyName);
            txtCoutryName = itemView.findViewById(R.id.txtCoutryName);
            flagImage = itemView.findViewById(R.id.flagImage);
        }
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if(viewType == AllCurrencyListModel.TYPE_HEADER){
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_header_alphabet, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_allcurrencylist, parent, false);
            return new ItemViewHolder(view);
        }
    }
    public void updateList(List<AllCurrencyListModel> newList) {
        this.items = newList;
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder( RecyclerView.ViewHolder holder, int position) {
        AllCurrencyListModel item = items.get(position);
        if(item.getType() == AllCurrencyListModel.TYPE_HEADER){
            ((HeaderViewHolder)holder).txtHeader.setText(item.getHeader());
        } else {
            CountryCurrency currency = item.getCurrency();
            ItemViewHolder vh = (ItemViewHolder) holder;
            vh.txtCoutryName.setText(currency.getCountryName() + " (" + currency.getCountryCode() + ")");
            vh.txtCurrencyName.setText(currency.getCountryCurrencyName());
            vh.flagImage.setImageResource(currency.getCountryImage());
        }
    }
}
