package io.github.campfirevigil.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import io.github.campfirevigil.CampfireRestRange;
import io.github.campfirevigil.CampfireVigilMod;
import io.github.campfirevigil.Rester;
import io.github.campfirevigil.RestingProblem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Mixin(Player.class)
public abstract class AddRestingToPlayer extends LivingEntity implements Rester {
    protected AddRestingToPlayer(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    private static final EntityDataAccessor<Optional<BlockPos>> RESTING_POS_ID =
        SynchedEntityData.defineId(Player.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);

    @Inject(at = @At("TAIL"), method = "defineSynchedData(Lnet/minecraft/network/syncher/SynchedEntityData$Builder;)V")
    private void defineRestingPos(SynchedEntityData.Builder builder, CallbackInfo info) {
        builder.define(RESTING_POS_ID, Optional.empty());
    }

    @Override
    public Optional<BlockPos> getRestingPos() {
        return this.entityData.get(RESTING_POS_ID);
    }

    @Override
    public void setRestingPos(BlockPos pos) {
        this.entityData.set(RESTING_POS_ID, Optional.of(pos));
    }

    @Override
    public void clearRestingPos() {
        this.entityData.set(RESTING_POS_ID, Optional.empty());
    }

    @Override
    public boolean isResting() {
        return this.getRestingPos().isPresent();
    }

    @Override
    public Optional<RestingProblem> startResting(Level level, BlockState state, BlockPos pos) {
        this.setRestingPos(pos);
        return Optional.empty();
    }

    @Override
    public void stopResting(boolean updateResters) {
        this.clearRestingPos();
    }

    private boolean campfireInRange(double radius, BlockPos pos) {
        final var center = Vec3.atCenterOf(pos);
        final double playerCenterY = this.getY() + this.getBbHeight() / 2.0D;
        return CampfireRestRange.isWithin(
            this.getX() - center.x,
            playerCenterY - center.y,
            this.getZ() - center.z,
            radius
        );
    }

    private boolean checkCampfireIsValid() {
        return this.getRestingPos().map(pos -> {
            final var state = this.level().getBlockState(pos);
            if (!(state.getBlock() instanceof CampfireBlock)) {
                return false;
            }
            if (!state.getValue(CampfireBlock.LIT)) {
                return false;
            }
            return this.campfireInRange(CampfireVigilMod.config.campfireRestRadius, pos);
        }).orElse(false);
    }

    @Inject(at = @At("HEAD"), method = "tick")
    private void validateResting(CallbackInfo info) {
        if (this.isResting() && !this.checkCampfireIsValid()) {
            this.stopResting(true);
        }
    }

    @WrapOperation(
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;isSleeping()Z",
            ordinal = 1
        ),
        method = "tick"
    )
    private boolean grantTimeSinceLastRestAward(Player player, Operation<Boolean> original) {
        return original.call(player) || ((Rester) player).isResting();
    }
}
