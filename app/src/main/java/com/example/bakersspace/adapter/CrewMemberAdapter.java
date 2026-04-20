package com.example.bakersspace.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bakersspace.CrewMember;
import com.example.bakersspace.R;

import java.util.List;

public class CrewMemberAdapter extends RecyclerView.Adapter<CrewMemberAdapter.ViewHolder> {

    private List<CrewMember> members;
    private OnMemberClickListener listener;

    public interface OnMemberClickListener {
        void onMemberClick(CrewMember member);
    }

    public CrewMemberAdapter(List<CrewMember> members, OnMemberClickListener listener) {
        this.members = members;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_crew_member, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        CrewMember member = members.get(position);
        holder.tvName.setText(member.getName());
        holder.tvType.setText(member.getSpecialization());
        holder.tvEnergy.setText(member.getCurrentEnergy() + "/" + member.getMaxEnergy());
        holder.ivAvatar.setImageResource(member.getAvatarResId());
        holder.itemView.setOnClickListener(v -> listener.onMemberClick(member));
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType, tvEnergy;
        ImageView ivAvatar;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMemberName);
            tvType = itemView.findViewById(R.id.tvMemberType);
            tvEnergy = itemView.findViewById(R.id.tvMemberEnergy);
            ivAvatar = itemView.findViewById(R.id.ivMemberAvatar);  // ← and this
        }
    }
}