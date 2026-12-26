package antan.veilglass.config;

public final class ServerConfig {
    public boolean infraredEnabled = true;
    public boolean wallEchoEnabled = true;
    public boolean catsEyeEnabled = true;
    public boolean markingEnabled = true;
    public boolean focalLengthEnabled = true;
    public boolean detectInvisibleMobs = true;
    public boolean detectInvisiblePlayers = true;
    public boolean echoDetectMobs = true;
    public boolean echoDetectPlayers = false;
    public boolean markMobs = true;
    public boolean markPlayers = false;
    public boolean shareMarksWithTeam = false;
    public int[] infraredRanges = {24, 40, 64};
    public int[] echoRanges = {10, 14, 18};
    public int echoMaxBlocks = 1;
    public int echoPulseTicks = 30;
    public double echoPositionJitter = 0.35;
    public int[] markSeconds = {10, 20, 30};
    public int markRange = 64;
    public int markFocusTicks = 20;
    public int markCooldownTicks = 100;
    public int maxActiveMarks = 3;
    public int scanIntervalTicks = 4;
    public double viewConeDegrees = 35.0;
    public int maxTargets = 32;

    void validate() {
        ServerConfig defaults = new ServerConfig();
        infraredRanges = Configs.levels(infraredRanges, defaults.infraredRanges, 1, 128);
        echoRanges = Configs.levels(echoRanges, defaults.echoRanges, 1, 32);
        markSeconds = Configs.levels(markSeconds, defaults.markSeconds, 1, 600);
        echoMaxBlocks = Math.clamp(echoMaxBlocks, 1, 3);
        echoPulseTicks = Math.clamp(echoPulseTicks, 10, 200);
        echoPositionJitter = Math.clamp(echoPositionJitter, 0.0, 2.0);
        markRange = Math.clamp(markRange, 1, 128);
        markFocusTicks = Math.clamp(markFocusTicks, 1, 200);
        markCooldownTicks = Math.clamp(markCooldownTicks, 0, 12000);
        maxActiveMarks = Math.clamp(maxActiveMarks, 1, 16);
        scanIntervalTicks = Math.clamp(scanIntervalTicks, 1, 20);
        viewConeDegrees = Math.clamp(viewConeDegrees, 5.0, 75.0);
        maxTargets = Math.clamp(maxTargets, 1, 128);
    }
}
