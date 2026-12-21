package com.claudeclient.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ChoiceSetting extends Setting {
    private final String[] options;
    private int index;

    public ChoiceSetting(String name, String[] options, int defaultIndex) {
        super(name);
        this.options = options;
        this.index = Math.max(0, Math.min(options.length - 1, defaultIndex));
    }

    public String get() {
        return options[index];
    }

    public int getIndex() {
        return index;
    }

    public void next() {
        index = (index + 1) % options.length;
    }

    public void previous() {
        index = (index - 1 + options.length) % options.length;
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(options[index]);
    }

    @Override
    public void load(JsonElement element) {
        String wanted = element.getAsString();
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(wanted)) {
                index = i;
                return;
            }
        }
    }
}
