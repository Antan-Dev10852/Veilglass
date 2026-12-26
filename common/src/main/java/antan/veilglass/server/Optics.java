package antan.veilglass.server;

import antan.veilglass.content.ModContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

record Optics(int infrared, int echo, int catsEye, int marking, int focal) {
    static final Optics NONE = new Optics(0, 0, 0, 0, 0);

    static Optics of(ServerPlayer player, ItemStack stack) {
        return new Optics(level(player, stack, ModContent.INFRARED_SIGHT), level(player, stack, ModContent.WALL_ECHO),
                level(player, stack, ModContent.CATS_EYE), level(player, stack, ModContent.MARKING),
                level(player, stack, ModContent.FOCAL_LENGTH));
    }

    private static int level(ServerPlayer player, ItemStack stack, ResourceKey<Enchantment> key) {
        return player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }
}
