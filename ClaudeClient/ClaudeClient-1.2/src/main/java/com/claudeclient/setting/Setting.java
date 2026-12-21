package com.claudeclient.setting;

import com.google.gson.JsonElement;

/** Une option réglable d'un module (interrupteur, curseur, liste de choix). */
public abstract class Setting {
    private final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract JsonElement save();

    public abstract void load(JsonElement element);
}
