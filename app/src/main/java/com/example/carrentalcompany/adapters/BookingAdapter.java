package com.example.carrentalcompany.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.carrentalcompany.R;
import com.example.carrentalcompany.models.Booking;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for booking listings
 */
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private Context context;
    private List<Booking> bookings = new ArrayList<>();
    private OnBookingClickListener listener;

    public interface OnBookingClickListener {
        void onBookingClick(Booking booking);
    }

    public BookingAdapter(Context context) {
        this.context = context;
    }

    public BookingAdapter(Context context, OnBookingClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        holder.bind(bookings.get(position));
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    class BookingViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView carImage;
        TextView carName, dateRange, locations, totalPrice, statusBadge, paymentBadge;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.bookingCard);
            carImage = itemView.findViewById(R.id.carImage);
            carName = itemView.findViewById(R.id.carName);
            dateRange = itemView.findViewById(R.id.dateRange);
            locations = itemView.findViewById(R.id.locations);
            totalPrice = itemView.findViewById(R.id.totalPrice);
            statusBadge = itemView.findViewById(R.id.statusBadge);
            paymentBadge = itemView.findViewById(R.id.paymentBadge);
        }

        void bind(Booking booking) {
            carName.setText(booking.getCarName());
            dateRange.setText(booking.getDateRange());
            locations.setText(String.format("%s → %s",
                    booking.getPickupLocationName(),
                    booking.getDropoffLocationName()));
            totalPrice.setText(booking.getFormattedTotalPrice());

            // Status badge
            statusBadge.setText(booking.getStatus().replace("_", " ").toUpperCase());
            switch (booking.getStatus()) {
                case "pending":
                    statusBadge.setBackgroundResource(R.drawable.badge_pending);
                    break;
                case "confirmed":
                    statusBadge.setBackgroundResource(R.drawable.badge_confirmed);
                    break;
                case "in_progress":
                    statusBadge.setBackgroundResource(R.drawable.badge_in_progress);
                    break;
                case "completed":
                    statusBadge.setBackgroundResource(R.drawable.badge_completed);
                    break;
                case "cancelled":
                    statusBadge.setBackgroundResource(R.drawable.badge_cancelled);
                    break;
            }

            // Payment badge
            if (booking.isPaid()) {
                paymentBadge.setText(context.getString(R.string.paid));
                paymentBadge.setBackgroundResource(R.drawable.badge_confirmed);
            } else {
                paymentBadge.setText(context.getString(R.string.unpaid));
                paymentBadge.setBackgroundResource(R.drawable.badge_pending);
            }

            // Load image
            if (booking.getCarImageUrl() != null && !booking.getCarImageUrl().isEmpty()) {
                Glide.with(context)
                        .load(booking.getCarImageUrl())
                        .placeholder(R.drawable.ic_car_placeholder)
                        .into(carImage);
            } else {
                carImage.setImageResource(R.drawable.ic_car_placeholder);
            }

            if (listener != null) {
                cardView.setOnClickListener(v -> listener.onBookingClick(booking));
            }
        }
    }
}
