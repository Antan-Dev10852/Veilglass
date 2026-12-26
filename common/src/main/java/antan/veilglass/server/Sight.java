package antan.veilglass.server;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class Sight {
    private Sight() {
    }

    static boolean clear(LivingEntity viewer, LivingEntity target) {
        return clearTo(viewer, target.getEyePosition()) || clearTo(viewer, target.getBoundingBox().getCenter());
    }

    static int blocksBetween(Level level, Vec3 from, Vec3 to, int limit) {
        Vec3 delta = to.subtract(from);
        int steps = (int) Math.ceil(delta.length() * 5.0);
        Set<BlockPos> solid = new HashSet<>();
        for (int i = 1; i < steps && solid.size() <= limit; i++) {
            BlockPos pos = BlockPos.containing(from.add(delta.scale((double) i / steps)));
            if (level.getBlockState(pos).canOcclude()) {
                solid.add(pos);
            }
        }
        return solid.size();
    }

    private static boolean clearTo(LivingEntity viewer, Vec3 point) {
        return viewer.level().clip(new ClipContext(viewer.getEyePosition(), point, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, viewer)).getType() == HitResult.Type.MISS;
    }
}
