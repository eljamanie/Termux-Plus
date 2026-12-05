package com.termux.app.fragments.settings.termux;

import android.content.Context;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;
import androidx.preference.ListPreference;
import androidx.preference.EditTextPreference;
import androidx.annotation.Keep;
import androidx.preference.PreferenceDataStore;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import androidx.preference.SeekBarPreference;
import com.termux.R;
import com.termux.shared.termux.settings.preferences.TermuxAppSharedPreferences;

@Keep
public class TerminalViewPreferencesFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Context context = getContext();
        if (context == null)
            return;
        PreferenceManager preferenceManager = getPreferenceManager();
        preferenceManager.setPreferenceDataStore(TerminalViewPreferencesDataStore.getInstance(context));
        setPreferencesFromResource(R.xml.termux_terminal_view_preferences, rootKey);
        ListPreference widthMode = findPreference("session_tab_width_mode");
        EditTextPreference customWidth = findPreference("session_tab_custom_width");
        if (widthMode != null && customWidth != null) {
            customWidth.setEnabled("custom".equals(widthMode.getValue()));
            customWidth.setSummaryProvider(preference -> customWidth.getText() + " dp");
            customWidth.setOnBindEditTextListener(editText -> {
                editText.setInputType(InputType.TYPE_CLASS_NUMBER);
                editText.selectAll();
            });
            customWidth.setOnPreferenceChangeListener((preference, value) -> {
                try {
                    int width = Integer.parseInt(value.toString());
                    if (width >= 40 && width <= 600) return true;
                } catch (NumberFormatException ignored) { }
                Toast.makeText(context, R.string.termux_session_tab_custom_width_hint, Toast.LENGTH_LONG).show();
                return false;
            });
            widthMode.setOnPreferenceChangeListener((preference, value) -> {
                customWidth.setEnabled("custom".equals(value));
                return true;
            });
        }
        SeekBarPreference headerHeight = findPreference("session_header_height");
        if (headerHeight != null) {
            headerHeight.setMin(20);
            headerHeight.setMax(80);
            headerHeight.setShowSeekBarValue(true);
        }
    }
}

class TerminalViewPreferencesDataStore extends PreferenceDataStore {

    private final Context mContext;

    private final TermuxAppSharedPreferences mPreferences;

    private static TerminalViewPreferencesDataStore mInstance;

    private TerminalViewPreferencesDataStore(Context context) {
        mContext = context;
        mPreferences = TermuxAppSharedPreferences.build(context, true);
    }

    public static synchronized TerminalViewPreferencesDataStore getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new TerminalViewPreferencesDataStore(context);
        }
        return mInstance;
    }

    @Override
    public void putBoolean(String key, boolean value) {
        if (mPreferences == null)
            return;
        if (key == null)
            return;
        switch(key) {
            case "terminal_margin_adjustment":
                mPreferences.setTerminalMarginAdjustment(value);
                break;
            case "activity_finish_remove_task":
                mPreferences.setRemoveTaskOnActivityFinishEnabled(value);
                break;
            default:
                break;
        }
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        if (mPreferences == null)
            return false;
        switch(key) {
            case "terminal_margin_adjustment":
                return mPreferences.isTerminalMarginAdjustmentEnabled();
            case "activity_finish_remove_task":
                return mPreferences.isRemoveTaskOnActivityFinishEnabled();
            default:
                return false;
        }
    }

    @Override
    public void putString(String key, String value) {
        if (mPreferences == null || value == null) return;
        if ("session_tab_width_mode".equals(key)) mPreferences.setSessionTabWidthMode(value);
        if ("session_tab_custom_width".equals(key)) {
            try {
                int width = Integer.parseInt(value);
                if (width >= 40 && width <= 600) mPreferences.setSessionTabCustomWidth(width);
            } catch (NumberFormatException ignored) { }
        }
    }

    @Override
    public String getString(String key, String defValue) {
        if (mPreferences == null) return defValue;
        if ("session_tab_width_mode".equals(key)) return mPreferences.getSessionTabWidthMode();
        if ("session_tab_custom_width".equals(key)) return Integer.toString(mPreferences.getSessionTabCustomWidth());
        return defValue;
    }

    @Override
    public void putInt(String key, int value) {
        if (mPreferences == null || key == null) return;
        if ("session_header_height".equals(key))
            mPreferences.setSessionHeaderHeight(value);
    }

    @Override
    public int getInt(String key, int defValue) {
        if (mPreferences == null || key == null) return defValue;
        if ("session_header_height".equals(key))
            return mPreferences.getSessionHeaderHeight();
        return defValue;
    }
}
