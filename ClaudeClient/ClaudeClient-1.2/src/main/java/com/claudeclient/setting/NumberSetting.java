package com.claudeclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

public class NumberSetting extends Setting {
    private double value;
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step;
        set(defaultValue);
    }

    public double get() {
        return value;
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public void set(double v) {
        v = Math.round(v / step) * step;
        v = Math.max(min, Math.min(max, v));
        value = Math.round(v * 1000.0) / 1000.0;
    }

    public double getRatio() {
        return (value - min) / (max - min);
    }

    public void setRatio(double ratio) {
        ratio = Math.max(0.0, Math.min(1.0, ratio));
        set(min + (max - min) * ratio);
    }

    public String display() {
        if (step >= 1.0) return String.valueOf(getInt());
        return String.format(Locale.ROOT, "%.1f", value);
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(value);
    }

    @Override
    public void load(JsonElement element) {
        set(element.getAsDouble());
    }
}
