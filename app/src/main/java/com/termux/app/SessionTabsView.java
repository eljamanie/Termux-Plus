package com.termux.app;

import android.content.Context;
import android.database.DataSetObserver;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import com.termux.shared.termux.settings.preferences.TermuxAppSharedPreferences;

/** A leading-edge tab strip. Selection reveals a tab without centering it. */
public final class SessionTabsView extends HorizontalScrollView {
    private final LinearLayout strip;
    private ListAdapter adapter;
    private AdapterView.OnItemClickListener clickListener;
    private AdapterView.OnItemLongClickListener longClickListener;
    private int pendingSelection = -1;
    private final DataSetObserver observer = new DataSetObserver() {
        @Override public void onChanged() { bindTabs(); }
        @Override public void onInvalidated() { bindTabs(); }
    };

    public SessionTabsView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setHorizontalScrollBarEnabled(false);
        setFillViewport(false);
        strip = new LinearLayout(context);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        // Keep session numbering in the same physical order in every locale.
        strip.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        addView(strip, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    public void setAdapter(ListAdapter value) {
        if (adapter != null) adapter.unregisterDataSetObserver(observer);
        adapter = value;
        if (adapter != null) adapter.registerDataSetObserver(observer);
        bindTabs();
    }

    public void setOnItemClickListener(AdapterView.OnItemClickListener value) {
        clickListener = value;
    }

    public void setOnItemLongClickListener(AdapterView.OnItemLongClickListener value) {
        longClickListener = value;
    }

    private void bindTabs() {
        int count = adapter == null ? 0 : adapter.getCount();
        while (strip.getChildCount() > count) strip.removeViewAt(strip.getChildCount() - 1);
        TermuxAppSharedPreferences preferences = TermuxAppSharedPreferences.build(getContext(), true);
        boolean fitName = preferences != null && "name".equals(preferences.getSessionTabWidthMode());
        int width = fitName ? ViewGroup.LayoutParams.WRAP_CONTENT : Math.round(
            (preferences == null ? 120 : preferences.getSessionTabCustomWidth())
                * getResources().getDisplayMetrics().density);
        int gap = Math.round(4 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < count; i++) {
            View previous = i < strip.getChildCount() ? strip.getChildAt(i) : null;
            View tab = adapter.getView(i, previous, strip);
            if (tab != previous) {
                if (previous != null) strip.removeViewAt(i);
                strip.addView(tab, i);
            }
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                width, ViewGroup.LayoutParams.MATCH_PARENT);
            params.rightMargin = i + 1 < count ? gap : 0;
            tab.setLayoutParams(params);
            final int position = i;
            tab.setOnClickListener(v -> {
                if (clickListener != null && adapter != null && position < adapter.getCount())
                    clickListener.onItemClick(null, v, position, adapter.getItemId(position));
            });
            tab.setOnLongClickListener(v -> longClickListener != null && adapter != null
                && position < adapter.getCount()
                && longClickListener.onItemLongClick(null, v, position, adapter.getItemId(position)));
        }
        requestLayout();
    }

    public void setSelection(int position) {
        pendingSelection = position;
        requestLayout();
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        int position = pendingSelection;
        pendingSelection = -1;
        if (position < 0 || position >= strip.getChildCount()) return;
        View tab = strip.getChildAt(position);
        int start = getScrollX();
        int visibleWidth = getWidth() - getPaddingLeft() - getPaddingRight();
        if (visibleWidth <= 0) return;
        if (tab.getLeft() < start || tab.getWidth() > visibleWidth)
            scrollTo(tab.getLeft(), 0);
        else if (tab.getRight() > start + visibleWidth)
            scrollTo(tab.getRight() - visibleWidth, 0);
    }
}
