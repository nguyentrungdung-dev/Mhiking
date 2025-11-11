package com.example.mhiking.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhiking.R;
import com.example.mhiking.model.Observation;

import java.util.ArrayList;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Observation o);
        void onItemLongClick(Observation o);
    }

    private ArrayList<Observation> items;
    private OnItemClickListener listener;

    public ObservationAdapter(ArrayList<Observation> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void setItems(ArrayList<Observation> items) {
        this.items = items;
        notifyDataSetChanged();
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_observation, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Observation o = items.get(position);
        holder.tvObs.setText(o.getObservation());
        holder.tvTime.setText(o.getTimeOfObservation());
        holder.itemView.setOnClickListener(v -> listener.onItemClick(o));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onItemLongClick(o);
            return true;
        });
    }

    @Override public int getItemCount() { return items==null?0:items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvObs, tvTime;
        VH(View v) { super(v); tvObs = v.findViewById(R.id.tvObsText); tvTime = v.findViewById(R.id.tvObsTime); }
    }
}
