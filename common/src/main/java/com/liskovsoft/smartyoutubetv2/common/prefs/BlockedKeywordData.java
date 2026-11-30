package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Parental keyword filter.<br/>
 * Hides videos whose title, channel name or description contains a blocked keyword
 * and refuses searches that contain one.<br/>
 * The list is stored globally (not per profile) so switching profiles doesn't bypass it.<br/>
 * Matching ignores case, spaces and punctuation: "asmr" also catches "A.S.M.R" and "#ASMR",
 * "mukbang" also catches "Muk-Bang" and "muk bang".
 */
public class BlockedKeywordData {
    private static final String BLOCKED_KEYWORD_DATA = "blocked_keyword_data";
    @SuppressLint("StaticFieldLeak")
    private static BlockedKeywordData sInstance;
    private final AppPrefs mAppPrefs;
    /** Keywords as typed by the parent (for display/editing) */
    private final List<String> mKeywords = new ArrayList<>();
    /** Normalized keywords used for matching */
    private final List<String> mNormalized = new ArrayList<>();

    private BlockedKeywordData(Context context) {
        mAppPrefs = AppPrefs.instance(context);
        restoreData();
    }

    public static BlockedKeywordData instance(Context context) {
        if (sInstance == null) {
            sInstance = new BlockedKeywordData(context.getApplicationContext());
        }

        return sInstance;
    }

    public boolean isEmpty() {
        return mNormalized.isEmpty();
    }

    public List<String> getKeywords() {
        return Collections.unmodifiableList(mKeywords);
    }

    /**
     * Keywords as a single comma separated string (used by the settings edit dialog)
     */
    public String getKeywordsAsString() {
        return TextUtils.join(", ", mKeywords);
    }

    /**
     * Replace the whole list. Accepts keywords separated by commas or new lines.
     */
    public void setKeywords(@Nullable String commaSeparated) {
        mKeywords.clear();
        mNormalized.clear();

        if (commaSeparated != null) {
            Set<String> unique = new LinkedHashSet<>();
            for (String item : commaSeparated.split("[,\\n;]")) {
                String keyword = item.trim();
                if (!keyword.isEmpty() && !normalize(keyword).isEmpty()) {
                    unique.add(keyword);
                }
            }

            for (String keyword : unique) {
                mKeywords.add(keyword);
                mNormalized.add(normalize(keyword));
            }
        }

        persistData();
    }

    /**
     * Returns true if any of the texts contains a blocked keyword.
     */
    public boolean matches(CharSequence... texts) {
        if (mNormalized.isEmpty() || texts == null) {
            return false;
        }

        for (CharSequence text : texts) {
            if (text == null || text.length() == 0) {
                continue;
            }

            String normalizedText = normalize(text.toString());

            for (String keyword : mNormalized) {
                if (normalizedText.contains(keyword)) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Lower case and keep only letters and digits (works with accented and non-latin letters too).
     */
    private static String normalize(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        StringBuilder result = new StringBuilder(lower.length());

        for (int i = 0; i < lower.length(); ) {
            int codePoint = lower.codePointAt(i);
            if (Character.isLetterOrDigit(codePoint)) {
                result.appendCodePoint(codePoint);
            }
            i += Character.charCount(codePoint);
        }

        return result.toString();
    }

    private void restoreData() {
        String data = mAppPrefs.getData(BLOCKED_KEYWORD_DATA);

        mKeywords.clear();
        mNormalized.clear();

        if (data == null || data.isEmpty()) {
            return;
        }

        for (String keyword : data.split("\n")) {
            if (!keyword.trim().isEmpty() && !normalize(keyword).isEmpty()) {
                mKeywords.add(keyword.trim());
                mNormalized.add(normalize(keyword));
            }
        }
    }

    private void persistData() {
        mAppPrefs.setData(BLOCKED_KEYWORD_DATA, TextUtils.join("\n", mKeywords));
    }
}
