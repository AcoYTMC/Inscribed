package net.kognition.inscribed.mixin.enchant;

import net.kognition.inscribed.impl.index.ModEnchantmentEffectComponents;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static net.kognition.inscribed.impl.Inscribed.WEAVING_DRAG_ID;
import static net.kognition.inscribed.impl.Inscribed.WEAVING_FALL_DAMAGE_ID;

/**
 * @author TheEnderCore
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    @Shadow
    public abstract @Nullable AttributeInstance getAttribute(Holder<Attribute> attribute);

    @Shadow
    public abstract ItemStack getItemBySlot(EquipmentSlot slot);

    @Unique
    private static final int MAX_FALLING_TICKS = 40;
    @Unique
    int fallingTicks = 0;

    public LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;refreshDirtyAttributes()V"))
    void fallTicks(CallbackInfo ci) {
        boolean hasWeaving = EnchantmentHelper.has(getItemBySlot(EquipmentSlot.CHEST), ModEnchantmentEffectComponents.WEAVING);
        if (fallingTicks > 0 && onGround() || !hasWeaving) {
            fallingTicks = 0;
            AttributeInstance airDrag = getAttribute(Attributes.AIR_DRAG_MODIFIER);
            if (airDrag != null) airDrag.removeModifier(WEAVING_DRAG_ID);
            AttributeInstance fallDamage = getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER);
            if (fallDamage != null) fallDamage.removeModifier(WEAVING_FALL_DAMAGE_ID);
        }
        if (!onGround() && hasWeaving && fallingTicks < MAX_FALLING_TICKS) {
            fallingTicks++;
            AttributeInstance airDrag = getAttribute(Attributes.AIR_DRAG_MODIFIER);
            var delta = fallingTicks / (double) MAX_FALLING_TICKS;
            if (airDrag != null) {
                airDrag.addOrUpdateTransientModifier(new AttributeModifier(
                        WEAVING_DRAG_ID,
                        Mth.lerp(delta, 0, -1.225),
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                ));
            }
            AttributeInstance fallDamage = getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER);
            if (fallDamage != null) {
                fallDamage.addOrUpdateTransientModifier(new AttributeModifier(
                        WEAVING_FALL_DAMAGE_ID,
                        Mth.lerp(delta, 0, 0.25),
                        AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                ));
            }
        }

        //(ender) bountiful debug code :)
      /*  if (((Object) this) instanceof Player player) {
            player.sendOverlayMessage(Component.literal(
                    "Ticks: " + fallingTicks + " | " +
                            "Drag: " + getAirDrag() + " | " +
                            "FallDamage: " + getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER).getValue()
            ));
        }*/
    }
}
