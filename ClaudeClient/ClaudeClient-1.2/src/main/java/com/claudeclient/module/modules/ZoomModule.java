package com.claudeclient.module.modules;

import com.claudeclient.ClaudeClient;
import com.claudeclient.module.Category;
import com.claudeclient.module.Module;
import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.NumberSetting;

public class ZoomModule extends Module {
    private final NumberSetting level = addNumber("Niveau de zoom", 4.0, 1.5, 10.0, 0.5);
    private final BoolSetting smooth = addBool("Zoom fluide", true);
    private double current = 1.0;

    public ZoomModule() {
        super("Zoom", "Maintiens C pour zoomer (touche modifiable)", Category.VISUAL, true, false, 0, 0);
    }

    public boolean isZooming() {
        return isEnabled() && ClaudeClient.zoomKey != null && ClaudeClient.zoomKey.isPressed();
    }

    /** Appelé par le mixin de GameRenderer à chaque frame pour modifier le FOV. */
    public double apply(double fov) {
        double target = isZooming() ? 1.0 / level.get() : 1.0;
        if (smooth.get()) {
            current += (target - current) * 0.3;
        } else {
            current = target;
        }
        if (target == 1.0 && Math.abs(current - 1.0) < 0.002) {
            current = 1.0;
            return fov;
        }
        return fov * current;
    }
}
