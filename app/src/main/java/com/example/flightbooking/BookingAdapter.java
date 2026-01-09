package com.example.flightbooking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private List<BookingItem> bookings;
    private OnBookingClickListener listener;

    public interface OnBookingClickListener {
        void onBookingClick(BookingItem booking);
    }

    public BookingAdapter(List<BookingItem> bookings) {
        this.bookings = bookings;
    }

    public BookingAdapter(List<BookingItem> bookings, OnBookingClickListener listener) {
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        holder.bind(bookings.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        private TextView tvBookingId, tvPassengerName, tvFlightNumber, tvRoute, tvDate, tvStatus, tvSeatClass;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingId = itemView.findViewById(R.id.tv_booking_id);
            tvPassengerName = itemView.findViewById(R.id.tv_passenger_name);
            tvFlightNumber = itemView.findViewById(R.id.tv_flight_number);
            tvRoute = itemView.findViewById(R.id.tv_route);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvSeatClass = itemView.findViewById(R.id.tv_seat_class);
        }

        public void bind(BookingItem booking, OnBookingClickListener listener) {
            tvBookingId.setText(booking.getBookingId());
            tvPassengerName.setText(booking.getPassengerName());
            tvFlightNumber.setText(booking.getFlightNumber());
            tvRoute.setText(booking.getRoute());
            tvDate.setText(booking.getDate());
            tvStatus.setText(booking.getStatus());
            tvSeatClass.setText(booking.getSeatClass());
            
            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onBookingClick(booking));
            }
        }
    }
}

