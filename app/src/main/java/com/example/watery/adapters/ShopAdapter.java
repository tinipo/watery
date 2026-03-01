package com.example.watery.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.watery.R;
import com.example.watery.model.ShopPlant;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.PlantViewHolder> {

    private final Context context;
    private final List<ShopPlant> plants;
    private final OnPlantActionListener listener;

    public interface OnPlantActionListener {
        void onBuy(ShopPlant plant, int position);
        void onSelect(ShopPlant plant, int position);
    }

    public ShopAdapter(Context context, OnPlantActionListener listener) {
        this.context = context;
        this.plants = new ArrayList<>();
        this.listener = listener;
    }

    public void setPlants(List<ShopPlant> newPlants) {
        plants.clear();
        plants.addAll(newPlants);
        notifyDataSetChanged();
    }

    public void updatePlant(int position, ShopPlant plant) {
        if (position >= 0 && position < plants.size()) {
            plants.set(position, plant);
            notifyItemChanged(position);
        }
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shop_plant, parent, false);
        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlantViewHolder holder, int position) {
        ShopPlant plant = plants.get(position);

        holder.tvName.setText(plant.getName());
        holder.tvDesc.setText(plant.getDescription() != null ? plant.getDescription() : "");
        holder.tvPrice.setText(String.valueOf(plant.getPrice()));

        if (plant.getImageUrl() != null && !plant.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(plant.getImageUrl())
                    .placeholder(R.drawable.plant_sprout)
                    .error(R.drawable.plant_sprout)
                    .into(holder.ivImage);
        } else {
            holder.ivImage.setImageResource(getLocalPlantDrawable(plant.getId()));
        }

        if (plant.isActive()) {
            holder.btnAction.setText(R.string.btn_equipped);
            holder.btnAction.setEnabled(false);
            holder.btnAction.setAlpha(0.6f);
        } else if (plant.isOwned()) {
            holder.btnAction.setText(R.string.btn_select);
            holder.btnAction.setEnabled(true);
            holder.btnAction.setAlpha(1f);
            holder.btnAction.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSelect(plant, holder.getAdapterPosition());
                }
            });
        } else {
            holder.btnAction.setText(context.getString(R.string.btn_buy) + " (" + plant.getPrice() + ")");
            holder.btnAction.setEnabled(true);
            holder.btnAction.setAlpha(1f);
            holder.btnAction.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBuy(plant, holder.getAdapterPosition());
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return plants.size();
    }

    private int getLocalPlantDrawable(int plantId) {
        switch (plantId % 4) {
            case 0: return R.drawable.plant_sprout;
            case 1: return R.drawable.plant_small;
            case 2: return R.drawable.plant_medium;
            case 3: return R.drawable.plant_large;
            default: return R.drawable.plant_sprout;
        }
    }

    static class PlantViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvDesc, tvPrice;
        MaterialButton btnAction;

        PlantViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivPlantImage);
            tvName = itemView.findViewById(R.id.tvPlantName);
            tvDesc = itemView.findViewById(R.id.tvPlantDesc);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }
}
