package net.kognition.inscribed.mixin.enchant;

import com.llamalad7.mixinextras.sugar.Local;
import net.kognition.inscribed.impl.index.ModEnchantmentEffectComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * @author TheEnderCore
 */
@Mixin(WebBlock.class)
public abstract class WebBlockMixin {
    @ModifyArg(method = "entityInside", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;makeStuckInBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/Vec3;)V"))
    Vec3 modifyWebMoveSpeed(Vec3 speedMultiplier, @Local(argsOnly = true) Entity entity) {
        if (entity instanceof LivingEntity living && EnchantmentHelper.has(living.getItemBySlot(EquipmentSlot.CHEST), ModEnchantmentEffectComponents.WEAVING)) {
            return speedMultiplier.scale(2);
        }
        return speedMultiplier;
    }
}
