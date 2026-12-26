package antan.veilglass.server;

import antan.veilglass.config.Configs;
import antan.veilglass.config.ServerConfig;
import antan.veilglass.content.ModContent;
import antan.veilglass.net.RevealPayload;
import antan.veilglass.net.Target;
import antan.veilglass.platform.Platform;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ServerLogic {
    private static final Map<UUID, State> STATES = new HashMap<>();

    private static final class State {
        private final Map<UUID, Long> marks = new HashMap<>();
        private UUID focus;
        private int focusTicks;
        private long cooldownUntil;
        private long nextPulse;
        private boolean active;
    }

    private ServerLogic() {
    }

    public static void forget(ServerPlayer player) {
        State state = STATES.get(player.getUUID());
        if (state != null) {
            state.focus = null;
            state.focusTicks = 0;
            state.active = false;
        }
    }

    public static void clear() {
        STATES.clear();
    }

    public static void tick(MinecraftServer server) {
        ServerConfig config = Configs.server();
        long now = server.overworld().getGameTime();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if ((now + player.getId()) % config.scanIntervalTicks == 0) {
                update(server, player, config, now);
            }
        }
    }

    public static void requestMark(ServerPlayer player) {
        ServerConfig config = Configs.server();
        State state = STATES.get(player.getUUID());
        long now = player.server.overworld().getGameTime();
        if (state == null || !config.markingEnabled || !player.isScoping() || state.focus == null
                || state.focusTicks < config.markFocusTicks || now < state.cooldownUntil) {
            return;
        }
        Optics optics = Optics.of(player, player.getUseItem());
        state.marks.values().removeIf(expiry -> expiry <= now);
        if (optics.marking() <= 0 || state.marks.containsKey(state.focus) || state.marks.size() >= config.maxActiveMarks) {
            return;
        }
        if (!(player.serverLevel().getEntity(state.focus) instanceof LivingEntity target) || !canMark(player, target, optics, config)) {
            return;
        }
        int level = Math.min(optics.marking(), config.markSeconds.length);
        state.marks.put(target.getUUID(), now + config.markSeconds[level - 1] * 20L);
        state.cooldownUntil = now + config.markCooldownTicks;
    }

    private static boolean eligible(ServerPlayer viewer, LivingEntity target) {
        return target != viewer && target.isAlive() && !(target instanceof ArmorStand) && !target.isSpectator()
                && !target.getType().is(ModContent.IMMUNE);
    }

    private static boolean inCone(ServerPlayer viewer, LivingEntity target, double range, double degrees) {
        Vec3 delta = target.getBoundingBox().getCenter().subtract(viewer.getEyePosition());
        return delta.lengthSqr() <= range * range
                && viewer.getLookAngle().dot(delta.normalize()) >= Math.cos(Math.toRadians(degrees));
    }

    private static double range(int[] ranges, int level, boolean enabled) {
        return enabled && level > 0 ? ranges[Math.min(level, ranges.length) - 1] : 0;
    }

    private static boolean infraredSees(ServerPlayer viewer, LivingEntity target, int level, ServerConfig config) {
        double range = range(config.infraredRanges, level, config.infraredEnabled);
        boolean allowed = target instanceof Player ? config.detectInvisiblePlayers : config.detectInvisibleMobs;
        return range > 0 && allowed && target.isInvisible() && eligible(viewer, target)
                && viewer.distanceToSqr(target) <= range * range && Sight.clear(viewer, target);
    }

    private static boolean canMark(ServerPlayer viewer, LivingEntity target, Optics optics, ServerConfig config) {
        boolean allowed = target instanceof Player ? config.markPlayers : config.markMobs;
        if (!allowed || !eligible(viewer, target) || viewer.distanceTo(target) > config.markRange) {
            return false;
        }
        return target.isInvisible() ? infraredSees(viewer, target, optics.infrared(), config) : Sight.clear(viewer, target);
    }

    private static Target target(LivingEntity entity, Target.Kind kind) {
        return new Target(entity.getId(), kind, entity.getX(), entity.getY(), entity.getZ(), entity.getBbWidth(), entity.getBbHeight());
    }

    private static void update(MinecraftServer server, ServerPlayer player, ServerConfig config, long now) {
        State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
        boolean scoping = player.isScoping();
        List<Target> found = new ArrayList<>();
        Optics optics = scoping ? Optics.of(player, player.getUseItem()) : Optics.NONE;
        if (scoping) {
            scan(player, config, state, optics, now, found);
        } else {
            state.focus = null;
            state.focusTicks = 0;
        }
        addMarks(server, player, config, now, optics, found);
        boolean catsEye = optics.catsEye() > 0 && config.catsEyeEnabled;
        int focal = config.focalLengthEnabled ? Math.min(optics.focal(), 4) : 0;
        boolean active = catsEye || focal > 0 || !found.isEmpty();
        if (active || state.active) {
            Platform.get().sendToPlayer(player, new RevealPayload(catsEye, focal, found));
        }
        state.active = active;
    }

    private static void scan(ServerPlayer player, ServerConfig config, State state, Optics optics, long now, List<Target> found) {
        double infraredRange = range(config.infraredRanges, optics.infrared(), config.infraredEnabled);
        double echoRange = range(config.echoRanges, optics.echo(), config.wallEchoEnabled);
        double markRange = optics.marking() > 0 && config.markingEnabled ? config.markRange : 0;
        double range = Math.max(infraredRange, Math.max(echoRange, markRange));
        if (range <= 0) {
            return;
        }
        List<LivingEntity> nearby = player.serverLevel().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(range),
                entity -> eligible(player, entity) && inCone(player, entity, range, config.viewConeDegrees));
        nearby.sort(Comparator.comparingDouble(player::distanceToSqr));
        boolean pulse = echoRange > 0 && now >= state.nextPulse;
        if (pulse) {
            state.nextPulse = now + config.echoPulseTicks;
        }
        LivingEntity aimed = null;
        for (LivingEntity entity : nearby) {
            if (found.size() < config.maxTargets) {
                if (infraredSees(player, entity, optics.infrared(), config)) {
                    found.add(target(entity, Target.Kind.INFRARED));
                } else if (pulse && echoes(player, entity, echoRange, config)) {
                    double jitter = config.echoPositionJitter;
                    RandomSource random = player.getRandom();
                    found.add(new Target(entity.getId(), Target.Kind.ECHO,
                            entity.getX() + (random.nextDouble() - 0.5) * jitter, entity.getY(),
                            entity.getZ() + (random.nextDouble() - 0.5) * jitter,
                            entity.getBbWidth(), entity.getBbHeight()));
                }
            }
            if (aimed == null && markRange > 0 && inCone(player, entity, markRange, 3.0) && canMark(player, entity, optics, config)) {
                aimed = entity;
            }
        }
        if (aimed == null) {
            state.focus = null;
            state.focusTicks = 0;
            return;
        }
        state.focusTicks = aimed.getUUID().equals(state.focus) ? state.focusTicks + config.scanIntervalTicks : 0;
        state.focus = aimed.getUUID();
        if (state.focusTicks >= config.markFocusTicks) {
            found.add(target(aimed, Target.Kind.FOCUS));
        }
    }

    private static boolean echoes(ServerPlayer viewer, LivingEntity target, double range, ServerConfig config) {
        boolean allowed = target instanceof Player ? config.echoDetectPlayers : config.echoDetectMobs;
        if (!allowed || viewer.distanceToSqr(target) > range * range) {
            return false;
        }
        int blocks = Sight.blocksBetween(viewer.level(), viewer.getEyePosition(), target.getBoundingBox().getCenter(), config.echoMaxBlocks);
        return blocks > 0 && blocks <= config.echoMaxBlocks;
    }

    private static void addMarks(MinecraftServer server, ServerPlayer viewer, ServerConfig config, long now, Optics optics, List<Target> found) {
        if (!config.markingEnabled) {
            return;
        }
        STATES.forEach((ownerId, state) -> {
            ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
            boolean own = ownerId.equals(viewer.getUUID());
            if (!own && !(config.shareMarksWithTeam && owner != null && owner.getTeam() != null && owner.isAlliedTo(viewer))) {
                return;
            }
            state.marks.values().removeIf(expiry -> expiry <= now);
            for (UUID id : state.marks.keySet()) {
                if (viewer.serverLevel().getEntity(id) instanceof LivingEntity entity && eligible(viewer, entity)
                        && viewer.distanceTo(entity) <= config.markRange
                        && (entity instanceof Player ? config.markPlayers : config.markMobs)
                        && (!entity.isInvisible() || infraredSees(viewer, entity, optics.infrared(), config))) {
                    found.add(target(entity, Target.Kind.MARK));
                }
            }
        });
    }
}
