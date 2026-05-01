package com.nyimbonahistoria;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class SkeletonAdapter extends RecyclerView.Adapter<SkeletonAdapter.SkeletonVH> {

    private static final int SKELETON_COUNT = 10;

    @NonNull
    @Override
    public SkeletonVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hymn_skeleton, parent, false);
        return new SkeletonVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SkeletonVH holder, int position) {
        // Stagger the shimmer start so each card pulses offset from the previous
        holder.startShimmer(position * 80L);
    }

    @Override
    public int getItemCount() {
        return SKELETON_COUNT;
    }

    @Override
    public void onViewRecycled(@NonNull SkeletonVH holder) {
        super.onViewRecycled(holder);
        holder.stopShimmer();
    }

    static class SkeletonVH extends RecyclerView.ViewHolder {

        private final View[] shimmerViews;
        private final ObjectAnimator[] animators;

        SkeletonVH(@NonNull View itemView) {
            super(itemView);
            shimmerViews = new View[]{
                    itemView.findViewById(R.id.skeleton_number),
                    itemView.findViewById(R.id.skeleton_title),
                    itemView.findViewById(R.id.skeleton_subtitle),
                    itemView.findViewById(R.id.skeleton_icon)
            };
            animators = new ObjectAnimator[shimmerViews.length];
        }

        void startShimmer(long startDelay) {
            for (int i = 0; i < shimmerViews.length; i++) {
                ObjectAnimator anim = ObjectAnimator.ofFloat(
                        shimmerViews[i], "alpha", 0.3f, 1f);
                anim.setDuration(900);
                anim.setStartDelay(startDelay);
                anim.setRepeatCount(ValueAnimator.INFINITE);
                anim.setRepeatMode(ValueAnimator.REVERSE);
                anim.start();
                animators[i] = anim;
            }
        }

        void stopShimmer() {
            for (ObjectAnimator anim : animators) {
                if (anim != null) anim.cancel();
            }
        }
    }
}