package com.example.carrentalcompany.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carrentalcompany.R;
import com.example.carrentalcompany.models.User;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for user listings
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> users = new ArrayList<>();

    public UserAdapter(Context context) {
        this.context = context;
    }

    public void setUsers(List<User> users) {
        this.users = users;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        holder.bind(users.get(position));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView nameText, emailText, phoneText, roleText, statusBadge;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.userCard);
            nameText = itemView.findViewById(R.id.nameText);
            emailText = itemView.findViewById(R.id.emailText);
            phoneText = itemView.findViewById(R.id.phoneText);
            roleText = itemView.findViewById(R.id.roleText);
            statusBadge = itemView.findViewById(R.id.statusBadge);
        }

        void bind(User user) {
            nameText.setText(user.getFullName());
            emailText.setText(user.getEmail());
            phoneText.setText(user.getPhone());
            roleText.setText(user.getRole().substring(0, 1).toUpperCase() + user.getRole().substring(1));

            if (user.isActive()) {
                statusBadge.setText("Active");
                statusBadge.setBackgroundResource(R.drawable.badge_confirmed);
            } else {
                statusBadge.setText("Inactive");
                statusBadge.setBackgroundResource(R.drawable.badge_cancelled);
            }
        }
    }
}
