package com.claudeclient.module.modules;

import com.claudeclient.ClaudeClient;
import com.claudeclient.module.Module;

public class ZoomModule extends Module {
    private static final double ZOOM_FACTOR = 0.23;
    private double current = 1.0;

    public ZoomModule() {
        super("Zoom", "Maintiens C pour zoomer (touche modifiable)", true, false, 0, 0);
    }

    public boolean isZooming() {
        return isEnabled() && ClaudeClient.zoomKey != null && ClaudeClient.zoomKey.isPressed();
    }

    /** Appelé par le mixin de GameRenderer à chaque frame pour modifier le FOV. */
    public double apply(double fov) {
        double target = isZooming() ? ZOOM_FACTOR : 1.0;
        current += (target - current) * 0.3;
        if (target == 1.0 && Math.abs(current - 1.0) < 0.002) {
            current = 1.0;
            return fov;
        }
        return fov * current;
    }
}
