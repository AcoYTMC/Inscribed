package net.kognition.inscribed.impl.index.tag;

import net.acoyt.acornlib.api.builder.TagBuilder;
import net.kognition.inscribed.impl.Inscribed;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * @author TheEnderCore
 */
public interface ModEnchantmentTags {
    TagBuilder<Enchantment> BUILDER = new TagBuilder<>(Inscribed.MOD_ID, Registries.ENCHANTMENT);

    TagKey<Enchantment> EXCLUSIVE = BUILDER.register("exclusive_set/inscribed");
}
