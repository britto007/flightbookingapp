package com.example.flightbooking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private List<ScheduleItem> schedules;

    public ScheduleAdapter(List<ScheduleItem> schedules) {
        this.schedules = schedules;
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_schedule, parent, false);
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        holder.bind(schedules.get(position));
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder {
        private TextView tvFlightNumber, tvRoute, tvDepartureTime, tvArrivalTime, tvFrequency;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFlightNumber = itemView.findViewById(R.id.tv_flight_number);
            tvRoute = itemView.findViewById(R.id.tv_route);
            tvDepartureTime = itemView.findViewById(R.id.tv_departure_time);
            tvArrivalTime = itemView.findViewById(R.id.tv_arrival_time);
            tvFrequency = itemView.findViewById(R.id.tv_frequency);
        }

        public void bind(ScheduleItem schedule) {
            tvFlightNumber.setText(schedule.getFlightNumber());
            tvRoute.setText(schedule.getFrom() + " → " + schedule.getTo());
            tvDepartureTime.setText(schedule.getDepartureTime());
            tvArrivalTime.setText(schedule.getArrivalTime());
            tvFrequency.setText(schedule.getFrequency());
        }
    }
}

