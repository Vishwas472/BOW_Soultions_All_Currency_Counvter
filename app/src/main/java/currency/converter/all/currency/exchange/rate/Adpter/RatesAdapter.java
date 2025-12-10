package currency.converter.all.currency.exchange.rate.Adpter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.jspecify.annotations.NonNull;

import java.util.List;

import currency.converter.all.currency.exchange.rate.Model.GraphRatesModel;
import currency.converter.all.currency.exchange.rate.R;

public class RatesAdapter extends RecyclerView.Adapter<RatesAdapter.RateViewHolder> {

    private final List<GraphRatesModel> rateList;

    public RatesAdapter(List<GraphRatesModel> rateList) {
        this.rateList = rateList;
    }

    @NonNull
    @Override
    public RateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_rate, parent, false);
        return new RateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RateViewHolder holder, int position) {
        GraphRatesModel item = rateList.get(position);


        holder.tvNumber.setText(String.valueOf(position + 1));


        holder.tvDate.setText(item.date);


        holder.tvRate.setText(String.format("%.5f", item.rate));

        if (position == 0) {
            holder.tvChange.setText("—");
            holder.tvChange.setTextColor(Color.GRAY);
        } else {
            double percentChange = (item.change / item.rate) * 100;
            if (percentChange > 0) {
                holder.tvChange.setText(String.format("+%.3f%%", percentChange));
                holder.tvChange.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.red));
            } else if (percentChange < 0) {
                holder.tvChange.setText(String.format("%.3f%%", percentChange));
                holder.tvChange.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.oranage));

            } else {
                holder.tvChange.setText("0.000%");
                holder.tvChange.setTextColor(Color.GRAY);
            }
        }
    }


    @Override
    public int getItemCount() {
        return rateList.size();
    }

    public static class RateViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvDate, tvRate, tvChange;

        public RateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tvNumber);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvRate = itemView.findViewById(R.id.tvRate);
            tvChange = itemView.findViewById(R.id.tvChange);
        }
    }

}
