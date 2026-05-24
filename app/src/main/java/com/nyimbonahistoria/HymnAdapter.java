package com.nyimbonahistoria;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.nyimbonahistoria.databinding.ItemHymnCardBinding;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HymnAdapter extends RecyclerView.Adapter<HymnAdapter.HymnViewHolder> {

    public interface OnHymnClickListener {
        void onHymnClick(Hymn hymn);
    }

    private List<Hymn> hymns;
    private final OnHymnClickListener onHymnClick;
    private final FavoriteManager favoriteManager;

    public HymnAdapter(Context context, List<Hymn> hymns, OnHymnClickListener onHymnClick) {
        this.hymns           = new ArrayList<>(hymns);
        this.onHymnClick     = onHymnClick;
        this.favoriteManager = FavoriteManager.getInstance(context);

        // Restore saved favorites into the hymn objects on load
        for (Hymn h : this.hymns) {
            h.setFavorite(favoriteManager.isFavorite(h.getNumber()));
        }
    }

    // ── ViewHolder ────────────────────────────────────────────────────
    public static class HymnViewHolder extends RecyclerView.ViewHolder {
        final ItemHymnCardBinding binding;
        HymnViewHolder(ItemHymnCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    @NonNull
    @Override
    public HymnViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HymnViewHolder(ItemHymnCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull HymnViewHolder holder, int position) {
        Hymn    hymn = hymns.get(position);
        Context ctx  = holder.itemView.getContext();
        ItemHymnCardBinding b = holder.binding;

        // Number + title
        b.tvHymnNumber.setText(String.valueOf(hymn.getNumber()));
        String title = hymn.getTitles().get("sw");
        b.tvHymnTitle.setText(title != null ? title : "");

        // Meta
        b.tvHymnMeta.setText(ctx.getString(R.string.hymn_verse_count, hymn.getVerseCount()));

        // Card styling
        b.cardHymn.setStrokeColor(themeColor(ctx, R.attr.hymnBorder));
        b.tvHymnNumber.setBackgroundResource(R.drawable.bg_hymn_num_badge);
        b.tvHymnNumber.setTextColor(ContextCompat.getColor(ctx, R.color.hymn_num_text));

        // ── Favorite icon — no color filter, just swap drawables ──────
        applyFavoriteIcon(b, hymn.isFavorite());

        b.btnFavorite.setOnClickListener(v -> {
            boolean nowFav = !hymn.isFavorite();
            hymn.setFavorite(nowFav);

            // Persist
            favoriteManager.setFavorite(hymn.getNumber(), nowFav);

            // Update just the icon directly — no full rebind, no flicker
            applyFavoriteIcon(b, nowFav);
        });

        b.cardHymn.setOnClickListener(v -> {
            if (onHymnClick != null) onHymnClick.onHymnClick(hymn);
        });
    }

    // ── Icon swap — the real fix: NO color filter, just different drawables ──
    private void applyFavoriteIcon(ItemHymnCardBinding b, boolean isFavorite) {
        // Clear any previously set color filter first
        b.btnFavorite.clearColorFilter();

        if (isFavorite) {
            b.btnFavorite.setImageResource(R.drawable.favorite_filled);
            ImageViewCompat.setImageTintList(
                    b.btnFavorite,
                    ColorStateList.valueOf(ContextCompat.getColor(b.btnFavorite.getContext(), R.color.fav_filled))
            );
        } else {
            b.btnFavorite.setImageResource(R.drawable.favorite);
        }
    }

    @Override
    public int getItemCount() { return hymns.size(); }

    public void updateList(List<Hymn> newList) {
        // Re-apply saved favorites to incoming list before diffing
        for (Hymn h : newList) {
            h.setFavorite(favoriteManager.isFavorite(h.getNumber()));
        }

        final List<Hymn> oldList = hymns;
        DiffUtil.DiffResult diff = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override public int getOldListSize() { return oldList.size(); }
            @Override public int getNewListSize() { return newList.size(); }
            @Override public boolean areItemsTheSame(int o, int n) {
                return oldList.get(o).getNumber() == newList.get(n).getNumber();
            }
            @Override public boolean areContentsTheSame(int o, int n) {
                return oldList.get(o).equals(newList.get(n));
            }
        });

        hymns = new ArrayList<>(newList);
        diff.dispatchUpdatesTo(this);
    }

    private int themeColor(Context ctx, int attrResId) {
        TypedValue tv = new TypedValue();
        ctx.getTheme().resolveAttribute(attrResId, tv, true);
        return tv.data;
    }
    public void refreshFavoriteStates() {
        for (int i = 0; i < hymns.size(); i++) {
            boolean wasFav = hymns.get(i).isFavorite();
            boolean isFav = favoriteManager.isFavorite(hymns.get(i).getNumber());
            if (wasFav != isFav) {
                hymns.get(i).setFavorite(isFav);
                notifyItemChanged(i);  // only redraws changed items
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    public void resetList(List<Hymn> original) {
        List<Hymn> copy = new ArrayList<>(original);
        for (Hymn h : copy) {
            h.setFavorite(favoriteManager.isFavorite(h.getNumber()));
        }
        this.hymns = copy;
        notifyDataSetChanged();
    }
}