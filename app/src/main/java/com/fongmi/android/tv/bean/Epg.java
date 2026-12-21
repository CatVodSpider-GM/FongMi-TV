package com.fongmi.android.tv.bean;

import com.fongmi.android.tv.api.parser.EpgParser;
import com.fongmi.android.tv.utils.Formatters;
import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

public class Epg {

    private static final Gson GSON = new Gson();

    @SerializedName("key")
    private String key;
    @SerializedName("date")
    private String date;
    @SerializedName("epg_data")
    private List<EpgData> list;

    private int width;

    public static Epg objectFrom(String str, String key, ZoneId zoneId) {
        return objectFrom(str, key, null, zoneId);
    }

    public static Epg objectFrom(String str, String key, String date, ZoneId zoneId) {
        if (!isJsonObject(str)) return EpgParser.getEpg(str, key, date, zoneId);
        try {
            Epg item = GSON.fromJson(str, Epg.class);
            item.setTime(zoneId);
            item.setKey(key);
            return item;
        } catch (Exception e) {
            return new Epg();
        }
    }

    public static Epg create(String key, String date) {
        Epg item = new Epg();
        item.setKey(key);
        item.setDate(date);
        item.setList(new ArrayList<>());
        return item;
    }

    public String getKey() {
        return key == null ? "" : key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getDate() {
        return date == null ? "" : date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public List<EpgData> getList() {
        return list == null ? Collections.emptyList() : list;
    }

    public void setList(List<EpgData> list) {
        this.list = list;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public boolean equal(String date) {
        return getDate().equals(date);
    }

    private void setTime(ZoneId zoneId) {
        for (EpgData item : getList()) setTime(item, zoneId);
        setList(new ArrayList<>(new LinkedHashSet<>(getList())));
    }

    private void setTime(EpgData item, ZoneId zoneId) {
        String end = item.getEnd();
        long startTime = parseEpgTime(item.getStart(), zoneId);
        long endTime = parseEpgTime(end, zoneId);
        item.setStartTime(startTime);
        item.setEndTime(endTime);
        if (startTime > 0 && endTime > 0 && endTime < startTime && end.length() < 16) item.checkDay(zoneId);
        item.trans();
    }

    public EpgData getEpgData() {
        for (EpgData item : getList()) if (item.isSelected()) return item;
        return new EpgData();
    }

    public Epg selected() {
        return selected(System.currentTimeMillis());
    }

    Epg selected(long now) {
        for (EpgData item : getList()) item.setSelected(item.isInRange(now));
        return this;
    }

    public int getSelected() {
        for (int i = 0; i < getList().size(); i++) if (getList().get(i).isSelected()) return i;
        return -1;
    }

    public int getInRange() {
        return getInRange(System.currentTimeMillis());
    }

    int getInRange(long now) {
        for (int i = 0; i < getList().size(); i++) if (getList().get(i).isInRange(now)) return i;
        return -1;
    }

    private static boolean isJsonObject(String str) {
        try {
            return str != null && JsonParser.parseString(str).isJsonObject();
        } catch (Exception e) {
            return false;
        }
    }

    private long parseEpgTime(String time, ZoneId zoneId) {
        try {
            if (time.length() >= 19) return LocalDateTime.parse(time, Formatters.EPG_FULL_LONG).atZone(zoneId).toInstant().toEpochMilli();
            if (time.length() == 16) return LocalDateTime.parse(time, Formatters.EPG_FULL_SHORT).atZone(zoneId).toInstant().toEpochMilli();
            String source = getDate().concat(time);
            var fmt = source.length() > 16 ? Formatters.EPG_DT_LONG : Formatters.EPG_DT_SHORT;
            return LocalDateTime.parse(source, fmt).atZone(zoneId).toInstant().toEpochMilli();
        } catch (Exception ignored) {
            return 0L;
        }
    }
}
