package com.example.escapingbird.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.escapingbird.R;
import com.example.escapingbird.model.leaderboardAdapterModel;

import java.util.ArrayList;

public class leaderboardAdapter extends RecyclerView.Adapter<leaderboardAdapter.leaderboardAdapterViewHolder> {

    Context context;
    ArrayList<leaderboardAdapterModel> leaderboardAdapterAdapter;

    public leaderboardAdapter(Context context, ArrayList<leaderboardAdapterModel> leaderboardAdapterAdapter) {
        this.context = context;
        this.leaderboardAdapterAdapter = leaderboardAdapterAdapter;
    }

    View view;

    @Override
    public leaderboardAdapterViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        view = inflater.from(parent.getContext()).inflate(R.layout.item_leaderboard, parent, false);
        leaderboardAdapterViewHolder rvViewHolder = new leaderboardAdapterViewHolder(view);
        return rvViewHolder;
    }

    @Override
    public void onBindViewHolder(leaderboardAdapterViewHolder holder, final int position) {
        leaderboardAdapterModel data = leaderboardAdapterAdapter.get(position);

        final int id = data.getId();
        final String name = data.getName();
        String amount = data.getBestScore();

        int leader = position + 1;

        holder.idView.setText("" + leader);
        holder.nameView.setText(name);
        holder.scoreView.setText("" + amount);

    }

    @Override
    public int getItemCount() {
        return leaderboardAdapterAdapter.size();
    }

    public class leaderboardAdapterViewHolder extends RecyclerView.ViewHolder {
        TextView nameView, idView, scoreView;

        public leaderboardAdapterViewHolder(View itemView) {
            super(itemView);

            nameView = itemView.findViewById(R.id.NameTextView);
            idView = itemView.findViewById(R.id.IdTextView);
            scoreView = itemView.findViewById(R.id.ScoreTextView);
        }
    }
}