package com.example.carrentalcompany.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carrentalcompany.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * RecyclerView adapter for wallet transactions
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private Context context;
    private JSONArray transactions = new JSONArray();

    public TransactionAdapter(Context context) {
        this.context = context;
    }

    public void setTransactions(JSONArray transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        try {
            JSONObject transaction = transactions.getJSONObject(position);
            holder.bind(transaction);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getItemCount() {
        return transactions.length();
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView typeText, descriptionText, amountText, dateText;

        TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            typeText = itemView.findViewById(R.id.typeText);
            descriptionText = itemView.findViewById(R.id.descriptionText);
            amountText = itemView.findViewById(R.id.amountText);
            dateText = itemView.findViewById(R.id.dateText);
        }

        void bind(JSONObject transaction) throws JSONException {
            String type = transaction.getString("type");
            double amount = transaction.getDouble("amount");
            String description = transaction.optString("description", "");
            String date = transaction.getString("created_at");

            typeText.setText(type.substring(0, 1).toUpperCase() + type.substring(1));
            descriptionText.setText(description);
            dateText.setText(date.substring(0, 10));

            if (type.equals("topup") || type.equals("refund")) {
                amountText.setText(String.format("+$%.2f", amount));
                amountText.setTextColor(context.getResources().getColor(R.color.success, null));
            } else {
                amountText.setText(String.format("-$%.2f", amount));
                amountText.setTextColor(context.getResources().getColor(R.color.error, null));
            }
        }
    }
}
