package com.termux.app;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.button.MaterialButton;
import com.termux.R;

/** Retains the compact header used by the patched APK, including existing listeners. */
final class HeaderControls {
    private static final int ICON_SIZE_DP = 24;

    static void install(TermuxActivity activity) {
        LinearLayout header = activity.findViewById(R.id.terminal_sessions_header);
        LinearLayout controls = new LinearLayout(activity);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(controls, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        for (int id : new int[]{R.id.settings_button, R.id.toggle_keyboard_button,
                R.id.new_session_button, R.id.close_session_button}) {
            View button = activity.findViewById(id);
            ((ViewGroup) button.getParent()).removeView(button);
            button.setPadding(0, 0, 0, 0);
            button.setMinimumWidth(0);
            button.setMinimumHeight(0);
            if (button instanceof MaterialButton) {
                MaterialButton materialButton = (MaterialButton) button;
                materialButton.setInsetTop(0);
                materialButton.setInsetBottom(0);
                materialButton.setText("");
                materialButton.setIconResource(id == R.id.toggle_keyboard_button
                    ? R.drawable.ic_header_keyboard : id == R.id.new_session_button
                    ? R.drawable.ic_header_add : R.drawable.ic_header_close);
                materialButton.setIconTint(materialButton.getTextColors());
                materialButton.setIconPadding(0);
                materialButton.setIconGravity(MaterialButton.ICON_GRAVITY_TEXT_START);
                materialButton.setGravity(Gravity.CENTER);
                materialButton.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
            } else if (button instanceof ImageView) {
                ((ImageView) button).setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            }
            controls.addView(button);
        }
        applySize(activity);
        activity.getDrawer().closeDrawers();
        activity.getDrawer().setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
    }

    static void applySize(TermuxActivity activity) {
        LinearLayout header = activity.findViewById(R.id.terminal_sessions_header);
        if (header == null) return;
        float density = activity.getResources().getDisplayMetrics().density;
        int headerHeight = Math.round(activity.getPreferences().getSessionHeaderHeight() * density);
        ViewGroup.LayoutParams headerParams = header.getLayoutParams();
        headerParams.height = headerHeight;
        header.setLayoutParams(headerParams);

        int buttonSize = headerHeight;
        int iconSize = Math.min(Math.round(ICON_SIZE_DP * density), buttonSize);
        View controlsView = header.getChildCount() > 1 ? header.getChildAt(1) : null;
        if (!(controlsView instanceof LinearLayout)) return;
        LinearLayout controls = (LinearLayout) controlsView;
        controls.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < controls.getChildCount(); i++) {
            View button = controls.getChildAt(i);
            ViewGroup.LayoutParams params = button.getLayoutParams();
            params.width = buttonSize;
            params.height = buttonSize;
            button.setLayoutParams(params);
            if (button instanceof MaterialButton)
                ((MaterialButton) button).setIconSize(iconSize);
        }
    }
}
