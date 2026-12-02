package net.kognition.inscribed.impl.entity;

import net.kognition.inscribed.impl.index.ModEntities;
import net.kognition.inscribed.impl.index.data.ModDamageTypes;
import net.kognition.inscribed.mixin.enchant.AbstractArrowAccessor;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * @author TheEnderCore
 */
public class SpikeProjectile extends AbstractArrow implements ExtendedAbstractArrow {
    private static final EntityDataAccessor<ItemStack> RENDER_STACK = SynchedEntityData.defineId(SpikeProjectile.class, EntityDataSerializers.ITEM_STACK);
    public static final int MAX_SPLITS = 2;
    public static final int SPLIT_AMOUNT = 2;
    public static final String GENERATION_KEY = "generation";
    public static final double POST_SPLIT_VELOCITY_SCALER = 0.45;
    public static final double GEN_DAMAGE_SCALER = 0.65;

    public byte generation = 0;


    public SpikeProjectile(EntityType<? extends AbstractArrow> type, Level level) {
        super(type, level);
    }

    public SpikeProjectile(double x, double y, double z, Level level, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.SPIKE, x, y, z, level, pickupItemStack, firedFromWeapon);
        setRenderStack(getPickupItem());
    }

    public SpikeProjectile(Level level, LivingEntity mob, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.SPIKE, mob, level, pickupItemStack, firedFromWeapon);
        setRenderStack(getPickupItem());
    }

    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(RENDER_STACK, getDefaultPickupItem());
    }

    public ItemStack getRenderStack() {
        return this.entityData.get(RENDER_STACK);
    }

    public void setRenderStack(final ItemStack stack) {
        this.entityData.set(RENDER_STACK, stack);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte(GENERATION_KEY, generation);
    }

    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        setRenderStack(getPickupItem());
        generation = input.getByteOr(GENERATION_KEY, (byte) 0);
    }

    @Override
    public boolean hasCustomBlockHit() {
        return true;
    }

    @Override
    public void customBlockHit(HitResult hitResult) {
        if (!(hitResult instanceof BlockHitResult hit)) {
            return;
        }
        hitAndSplit(hit);
    }

    private void hitAndSplit(BlockHitResult hit) {
        if (hit.getType() == HitResult.Type.MISS) {
            return;
        }
        Direction direction = hit.getDirection();
        var dirNormal = direction.getUnitVec3();
        var isBorder = hit.isWorldBorderHit();

        Vec3 delta = getDeltaMovement();
        Vec3 hitPos = hit.getLocation();
        if (generation < MAX_SPLITS) {
            split(delta, dirNormal, hitPos.add(dirNormal.scale(0.2)));
            if (isBorder) {
                playSound(SoundEvents.TRIDENT_THROW.value(), 2.5f, 0.4f);
            }
        } else {
            var stack = getRenderStack();
            var breakSound = stack.get(DataComponents.BREAK_SOUND);
            if (stack.getItem() instanceof BlockItem blockItem) {
                var block = blockItem.getBlock();
                var state = block.defaultBlockState();
                playSound(state.getSoundType().getBreakSound(), 1f, 1f);
                if (level() instanceof ServerLevel level) {
                    level.sendParticles(
                            new BlockParticleOption(ParticleTypes.BLOCK, state),
                            hitPos.x, hitPos.y, hitPos.z,
                            24,
                            0.15, 0.15, 0.15,
                            1.0
                    );
                }
            } else if (breakSound != null) playSound(breakSound.value(), 1f, 1f);
        }

        discard();
    }

    private void split(Vec3 moveDelta, Vec3 normal, Vec3 position) {
        float[] angles = {157.5f * Mth.DEG_TO_RAD, 202.5f * Mth.DEG_TO_RAD};

        for (int i = 0; i < SPLIT_AMOUNT; i++) {
            var spike = new SpikeProjectile(level(), (LivingEntity) getOwner(), getPickupItem(), getWeaponItem());
            spike.setPos(position);
            spike.generation = (byte) (generation + 1);
            spike.setBaseDamage(((AbstractArrowAccessor) this).inscribed$getBaseDamage() * GEN_DAMAGE_SCALER);
            float angle = angles[i];
            var angleCos = Mth.cos(angle);
            var p1 = normal.scale(moveDelta.dot(normal) * (1 - angleCos));
            var p2 = moveDelta.scale(angleCos);
            var p3 = normal.cross(moveDelta).scale(Mth.sin(angle));
            var newDelta = p1.add(p2).add(p3);

            boolean isBorder = false;
            spike.setDeltaMovement(newDelta.scale(-1).scale(isBorder ? 0.85 : (POST_SPLIT_VELOCITY_SCALER * Math.max(generation, 1))));

            var movement = spike.getDeltaMovement();
            float yRot = (float) (Mth.atan2(movement.x, movement.z) * Mth.RAD_TO_DEG);
            float xRot = (float) (Mth.atan2(movement.y, movement.horizontalDistance()) * Mth.RAD_TO_DEG);
            spike.setXRot(xRot);
            spike.setYRot(yRot);

            level().addFreshEntity(spike);
        }
    }

    @Override
    public ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.SULFUR_SPIKE);
    }

    @Override
    public DamageSource createDamageSource(AbstractArrow arrow, @Nullable Entity owner) {
        return damageSources().source(ModDamageTypes.SPIKED, arrow, owner);
    }
}
