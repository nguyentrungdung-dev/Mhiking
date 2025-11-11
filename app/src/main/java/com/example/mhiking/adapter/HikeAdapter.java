package com.example.mhiking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhiking.R;
import com.example.mhiking.model.Hike;

import java.util.ArrayList;

public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Hike hike);
        void onItemLongClick(Hike hike);
    }

    private ArrayList<Hike> items;
    private OnItemClickListener listener;

    public HikeAdapter(ArrayList<Hike> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setItems(ArrayList<Hike> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hike, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Hike h = items.get(position);
        holder.tvName.setText(h.getName());
        holder.tvMeta.setText(h.getLocation() + " • " + h.getDate() + " • " + h.getDifficulty());
        holder.itemView.setOnClickListener(v -> listener.onItemClick(h));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(h);
            return true;
        });
    }

    @Override
    public int getItemCount() { return items==null?0:items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvMeta;
        VH(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvHikeName);
            tvMeta = v.findViewById(R.id.tvHikeMeta);
        }
    }
}
