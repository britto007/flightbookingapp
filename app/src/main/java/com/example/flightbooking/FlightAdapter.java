package com.example.flightbooking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FlightAdapter extends RecyclerView.Adapter<FlightAdapter.FlightViewHolder> {

    private List<FlightItem> flights;
    private OnFlightClickListener listener;

    public interface OnFlightClickListener {
        void onFlightClick(FlightItem flight);
    }

    public FlightAdapter(List<FlightItem> flights, OnFlightClickListener listener) {
        this.flights = flights;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FlightViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_flight, parent, false);
        return new FlightViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FlightViewHolder holder, int position) {
        FlightItem flight = flights.get(position);
        holder.bind(flight, listener);
    }

    @Override
    public int getItemCount() {
        return flights.size();
    }

    static class FlightViewHolder extends RecyclerView.ViewHolder {
        private TextView tvFlightNumber, tvRoute, tvDate, tvTime;

        public FlightViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFlightNumber = itemView.findViewById(R.id.tv_flight_number);
            tvRoute = itemView.findViewById(R.id.tv_route);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvTime = itemView.findViewById(R.id.tv_time);
        }

        public void bind(FlightItem flight, OnFlightClickListener listener) {
            tvFlightNumber.setText(flight.getFlightNumber());
            tvRoute.setText(flight.getFrom() + " → " + flight.getTo());
            tvDate.setText(flight.getDate());
            tvTime.setText(flight.getTime());
            
            itemView.setOnClickListener(v -> listener.onFlightClick(flight));
        }
    }
}

