package com.claudeclient.module;

import com.claudeclient.module.modules.ArmorStatusModule;
import com.claudeclient.module.modules.AutoSprintModule;
import com.claudeclient.module.modules.CoordinatesModule;
import com.claudeclient.module.modules.CpsModule;
import com.claudeclient.module.modules.FpsModule;
import com.claudeclient.module.modules.FullbrightModule;
import com.claudeclient.module.modules.KeystrokesModule;
import com.claudeclient.module.modules.PingModule;
import com.claudeclient.module.modules.ZoomModule;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    private ModuleManager() {}

    public static void init() {
        MODULES.clear();
        MODULES.add(new FpsModule());
        MODULES.add(new CpsModule());
        MODULES.add(new PingModule());
        MODULES.add(new CoordinatesModule());
        MODULES.add(new KeystrokesModule());
        MODULES.add(new ArmorStatusModule());
        MODULES.add(new ZoomModule());
        MODULES.add(new FullbrightModule());
        MODULES.add(new AutoSprintModule());
    }

    public static List<Module> getAll() {
        return MODULES;
    }

    public static List<Module> getHudModules() {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.isHud()) out.add(m);
        return out;
    }

    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) {
            if (type.isInstance(m)) return (T) m;
        }
        return null;
    }
}
