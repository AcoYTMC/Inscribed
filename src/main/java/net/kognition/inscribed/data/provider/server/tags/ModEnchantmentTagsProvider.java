package net.kognition.inscribed.data.provider.server.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.kognition.inscribed.impl.index.data.ModEnchantments;
import net.kognition.inscribed.impl.index.tag.ModEnchantmentTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.concurrent.CompletableFuture;

/**
 * @author TheEnderCore
 */
public class ModEnchantmentTagsProvider extends FabricTagsProvider<Enchantment> {
    public ModEnchantmentTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, Registries.ENCHANTMENT, registryLookupFuture);
    }

    @SuppressWarnings("unchecked")
    public void addTags(HolderLookup.Provider provider) {
        this.builder(EnchantmentTags.IN_ENCHANTING_TABLE)
                .add(
                        ModEnchantments.SIPHON,
                        ModEnchantments.VENDETTA,
                        ModEnchantments.HUNTER,
                        ModEnchantments.WEAVING,
                        ModEnchantments.LASSO,
                        ModEnchantments.THRUST,
                        ModEnchantments.RICOSHATTER
                );
        this.builder(ModEnchantmentTags.EXCLUSIVE)
                .add(
                        ModEnchantments.SIPHON,
                        ModEnchantments.VENDETTA,
                        ModEnchantments.HUNTER,
                        ModEnchantments.WEAVING,
                        ModEnchantments.LASSO,
                        ModEnchantments.THRUST,
                        ModEnchantments.RICOSHATTER
                );
    }
}
