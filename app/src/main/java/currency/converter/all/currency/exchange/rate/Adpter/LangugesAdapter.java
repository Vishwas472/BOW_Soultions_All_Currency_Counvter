package currency.converter.all.currency.exchange.rate.Adpter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import currency.converter.all.currency.exchange.rate.Model.LanguageListModal;
import currency.converter.all.currency.exchange.rate.R;

public class LangugesAdapter extends RecyclerView.Adapter<LangugesAdapter.ThemeMainViewHolder> {

    private final Context context;
    private final ArrayList<LanguageListModal> languageList;
    private int selectedPosition = 0;

    public LangugesAdapter(Context context, ArrayList<LanguageListModal> languageList, String selectedLangCode) {
        this.languageList = languageList;
        this.context = context;
        this.selectedPosition = getSelectedPosition(selectedLangCode);
    }

    @NonNull
    @Override
    public ThemeMainViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_langugelist, parent, false);
        return new ThemeMainViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull final ThemeMainViewHolder holder, final int position) {
        LanguageListModal language = languageList.get(position);
        holder.txt_languges_name.setText(language.getLanguageName());
        holder.img_flag.setImageResource(language.getLanguageImage());

        boolean isSelected = selectedPosition == position;


        holder.rdSelectLanguage.setOnCheckedChangeListener(null);
        holder.rdSelectLanguage.setChecked(isSelected);

        if (isSelected) {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, R.color.color_primary));
            holder.txt_languges_name.setTextColor(ContextCompat.getColor(context, R.color.blue));

            holder.rdSelectLanguage.setScaleX(0.8f);
            holder.rdSelectLanguage.setScaleY(0.8f);
            holder.rdSelectLanguage.animate().scaleX(1f).scaleY(1f).setDuration(200).start();

        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
            holder.txt_languges_name.setTextColor(ContextCompat.getColor(context, R.color.white));
        }


        View.OnClickListener selectListener = v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;

            int oldPosition = selectedPosition;
            if (oldPosition == adapterPos) return;

            selectedPosition = adapterPos;
            notifyItemChanged(oldPosition);
            notifyItemChanged(selectedPosition);
        };

        holder.itemView.setOnClickListener(selectListener);
        holder.rdSelectLanguage.setOnClickListener(selectListener);


        holder.rdSelectLanguage.setOnCheckedChangeListener((buttonView, checked) -> {
            if (checked) {
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos == RecyclerView.NO_POSITION) return;
                int old = selectedPosition;
                selectedPosition = adapterPos;
                notifyItemChanged(old);
                notifyItemChanged(selectedPosition);
            }
        });
    }



    @Override
    public int getItemCount() {
        return languageList.size();
    }

    public String getSelectedLanguageCode() {
        return languageList.get(selectedPosition).getLanguageCode();
    }

    private int getSelectedPosition(String languageCode) {
        for (int i = 0; i < languageList.size(); i++) {
            if (languageList.get(i).getLanguageCode().equalsIgnoreCase(languageCode)) {
                return i;
            }
        }
        return 0;
    }

    static class ThemeMainViewHolder extends RecyclerView.ViewHolder {
        TextView txt_languges_name;
        ImageView img_flag;
        AppCompatRadioButton rdSelectLanguage;

        ThemeMainViewHolder(View itemView) {
            super(itemView);
            txt_languges_name = itemView.findViewById(R.id.txt_languges_name);
            img_flag = itemView.findViewById(R.id.img_flag);
            rdSelectLanguage = itemView.findViewById(R.id.rdSelectLanguage);
        }
    }
}
