package antan.veilglass.config;

public final class ClientConfig {
    public String infraredColor = "FF7A33";
    public String echoColor = "4FD8E0";
    public String markColor = "FFE04A";
    public String focusColor = "FFFFFF";
    public double opacity = 0.35;
    public double pulseIntensity = 0.3;
    public double pulseSpeed = 0.15;
    public String style = "SILHOUETTE";
    public double catsEyeBrightness = 0.45;
    public double[] focalFov = {0.2, 0.1, 0.06, 0.035};

    void validate() {
        opacity = Math.clamp(opacity, 0.05, 1.0);
        pulseIntensity = Math.clamp(pulseIntensity, 0.0, 1.0);
        pulseSpeed = Math.clamp(pulseSpeed, 0.0, 1.0);
        catsEyeBrightness = Math.clamp(catsEyeBrightness, 0.0, 0.9);
        if (!"SILHOUETTE".equals(style) && !"OUTLINE".equals(style)) {
            style = "SILHOUETTE";
        }
        if (focalFov == null || focalFov.length != 4) {
            focalFov = new ClientConfig().focalFov;
        }
        for (int i = 0; i < focalFov.length; i++) {
            focalFov[i] = Math.clamp(focalFov[i], 0.02, 0.6);
        }
    }

    public static int rgb(String hex, int fallback) {
        try {
            return Integer.parseInt(hex, 16) & 0xFFFFFF;
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
