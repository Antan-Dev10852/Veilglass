package antan.veilglass.content;

import antan.veilglass.Veilglass;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ModContent {
    public static final ResourceKey<Enchantment> INFRARED_SIGHT = enchantment("infrared_sight");
    public static final ResourceKey<Enchantment> WALL_ECHO = enchantment("wall_echo");
    public static final ResourceKey<Enchantment> CATS_EYE = enchantment("cats_eye");
    public static final ResourceKey<Enchantment> MARKING = enchantment("marking");
    public static final ResourceKey<Enchantment> FOCAL_LENGTH = enchantment("focal_length");
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE, Veilglass.id("immune_to_detection"));

    private static Item veilLens;

    private ModContent() {
    }

    public static Item createVeilLens() {
        veilLens = new Item(new Item.Properties());
        return veilLens;
    }

    public static Item veilLens() {
        return veilLens;
    }

    private static ResourceKey<Enchantment> enchantment(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Veilglass.id(name));
    }
}
