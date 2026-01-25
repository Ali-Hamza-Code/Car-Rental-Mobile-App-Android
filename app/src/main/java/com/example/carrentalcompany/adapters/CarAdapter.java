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
import com.example.carrentalcompany.models.Car;
import java.util.ArrayList;
import java.util.List;

public class CarAdapter extends RecyclerView.Adapter<CarAdapter.CarViewHolder> {

    private List<Car> carList;
    private Context context;
    private OnCarClickListener listener;

    public interface OnCarClickListener {
        void onCarClick(Car car);
    }

    public CarAdapter(Context context, OnCarClickListener listener) {
        this.context = context;
        this.carList = new ArrayList<>();
        this.listener = listener;
    }

    public void setCarList(List<Car> cars) {
        this.carList = cars;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_car, parent, false);
        return new CarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarViewHolder holder, int position) {
        Car car = carList.get(position);
        holder.bind(car);
    }

    @Override
    public int getItemCount() {
        return carList.size();
    }

    class CarViewHolder extends RecyclerView.ViewHolder {

        CardView cardView;
        ImageView carImage;
        TextView carName, carType, carPrice, carDetails;
        TextView featuredBadge, availabilityBadge;

        CarViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.carCard);
            carImage = itemView.findViewById(R.id.carImage);
            carName = itemView.findViewById(R.id.carName);
            carType = itemView.findViewById(R.id.carType);
            carPrice = itemView.findViewById(R.id.carPrice);
            carDetails = itemView.findViewById(R.id.carDetails);
            featuredBadge = itemView.findViewById(R.id.featuredBadge);
            availabilityBadge = itemView.findViewById(R.id.availabilityBadge);
        }

        void bind(Car car) {
            carName.setText(car.getName());
            carType.setText(car.getTypeName());
            carPrice.setText(car.getFormattedPrice());

            carDetails.setText(String.format("%d seats • %s • %s",
                    car.getSeats(),
                    car.getTransmission(),
                    car.getFuelType()));

            // Featured badge
            if (car.isFeatured()) {
                featuredBadge.setVisibility(View.VISIBLE);
            } else {
                featuredBadge.setVisibility(View.GONE);
            }

            // Availability badge
            if (car.isAvailable()) {
                availabilityBadge.setText(context.getString(R.string.available));
                availabilityBadge.setBackgroundResource(R.drawable.badge_confirmed);
            } else {
                availabilityBadge.setText(context.getString(R.string.not_available));
                availabilityBadge.setBackgroundResource(R.drawable.badge_cancelled);
            }

            // Default image (shown if there is no image URL or if loading fails)
            carImage.setImageResource(R.drawable.car_placeholder);

            // Load image with Glide if URL exists
            if (car.getImageUrl() != null && !car.getImageUrl().trim().isEmpty()) {
                Glide.with(context)
                        .load(car.getImageUrl().trim())
                        .placeholder(R.drawable.car_placeholder)
                        .error(R.drawable.car_placeholder)
                        .centerCrop()
                        .into(carImage);
            }

            // Click listener
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCarClick(car);
                }
            });
        }
    }
}