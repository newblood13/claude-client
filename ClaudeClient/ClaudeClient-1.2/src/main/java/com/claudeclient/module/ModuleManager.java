package com.claudeclient.module;

import com.claudeclient.module.modules.ArmorStatusModule;
import com.claudeclient.module.modules.AutoSprintModule;
import com.claudeclient.module.modules.ClockModule;
import com.claudeclient.module.modules.CoordinatesModule;
import com.claudeclient.module.modules.CpsModule;
import com.claudeclient.module.modules.DayModule;
import com.claudeclient.module.modules.DirectionModule;
import com.claudeclient.module.modules.FoodModule;
import com.claudeclient.module.modules.FpsModule;
import com.claudeclient.module.modules.FullbrightModule;
import com.claudeclient.module.modules.KeystrokesModule;
import com.claudeclient.module.modules.MemoryModule;
import com.claudeclient.module.modules.PingModule;
import com.claudeclient.module.modules.PotionsModule;
import com.claudeclient.module.modules.ServerModule;
import com.claudeclient.module.modules.SessionModule;
import com.claudeclient.module.modules.SpeedModule;
import com.claudeclient.module.modules.TimeChangerModule;
import com.claudeclient.module.modules.BiomeModule;
import com.claudeclient.module.modules.ComboModule;
import com.claudeclient.module.modules.CrosshairModule;
import com.claudeclient.module.modules.DateModule;
import com.claudeclient.module.modules.HeldItemModule;
import com.claudeclient.module.modules.ItemCounterModule;
import com.claudeclient.module.modules.LightModule;
import com.claudeclient.module.modules.PlayersModule;
import com.claudeclient.module.modules.ReachModule;
import com.claudeclient.module.modules.TabListModule;
import com.claudeclient.module.modules.WeatherModule;
import com.claudeclient.module.modules.ZoomModule;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    private ModuleManager() {}

    public static void init() {
        MODULES.clear();
        // HUD
        MODULES.add(new FpsModule());
        MODULES.add(new CpsModule());
        MODULES.add(new PingModule());
        MODULES.add(new CoordinatesModule());
        MODULES.add(new DirectionModule());
        MODULES.add(new ClockModule());
        MODULES.add(new MemoryModule());
        MODULES.add(new SpeedModule());
        MODULES.add(new DayModule());
        MODULES.add(new ServerModule());
        MODULES.add(new SessionModule());
        MODULES.add(new FoodModule());
        MODULES.add(new ReachModule());
        MODULES.add(new ComboModule());
        MODULES.add(new BiomeModule());
        MODULES.add(new LightModule());
        MODULES.add(new DateModule());
        MODULES.add(new PlayersModule());
        MODULES.add(new KeystrokesModule());
        MODULES.add(new ArmorStatusModule());
        MODULES.add(new PotionsModule());
        MODULES.add(new HeldItemModule());
        MODULES.add(new ItemCounterModule());
        // Visuel
        MODULES.add(new ZoomModule());
        MODULES.add(new FullbrightModule());
        MODULES.add(new TimeChangerModule());
        MODULES.add(new WeatherModule());
        MODULES.add(new CrosshairModule());
        MODULES.add(new TabListModule());
        // Utilitaires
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
