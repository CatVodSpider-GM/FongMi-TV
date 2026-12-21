package com.fongmi.android.tv.utils;

import android.content.Context;

import com.fongmi.android.tv.R;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.function.Function;

public final class EpgDateLabel {

    public static Function<LocalDate, String> forZone(Context context, ZoneId zoneId) {
        return date -> format(context, LocalDate.now(zoneId), date);
    }

    static String format(Context context, LocalDate today, LocalDate date) {
        long offset = date.toEpochDay() - today.toEpochDay();
        if (offset == 0) return context.getString(R.string.epg_today);
        if (offset == 1) return context.getString(R.string.epg_tomorrow);
        if (offset == -1) return context.getString(R.string.epg_yesterday);
        if (offset == -2) return context.getString(R.string.epg_day_before_yesterday);
        return date.getDayOfWeek().getDisplayName(TextStyle.FULL, context.getResources().getConfiguration().getLocales().get(0));
    }
}
