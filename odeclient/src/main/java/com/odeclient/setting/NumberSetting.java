package com.odeclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting {
    public double value;
    public final double min, max, step;

    public NumberSetting(String name, double value, double min, double max, double step) {
        super(name);
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public int intValue() {
        return (int) Math.round(value);
    }

    public void inc() {
        value = Math.min(max, Math.round((value + step) * 100.0) / 100.0);
    }

    public void dec() {
        value = Math.max(min, Math.round((value - step) * 100.0) / 100.0);
    }

    public String display() {
        return step >= 1 ? String.valueOf((int) value) : String.format("%.1f", value);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(value);
    }

    @Override
    public void fromJson(JsonElement element) {
        value = Math.max(min, Math.min(max, element.getAsDouble()));
    }
}
