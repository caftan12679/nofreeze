package com.nofreeze.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Freezing in 1.20.1 is driven by {@code Entity#ticksFrozen}, and every value derived from it is
 * computed by these five methods. Instead of trying to intercept each caller (which other mods can
 * and do bypass), this mixin neuters the whole frozen subsystem at its source.
 *
 * Why gating {@code canFreeze()} alone is not enough:
 *   {@code ticksFrozen} is a synched entity data field. On the client it is written straight into
 *   the data array by the entity-data packet ({@code SynchedEntityData.assignValues}), which never
 *   calls {@code setTicksFrozen(int)} - so a setter guard cannot stop a value that arrived over the
 *   network. Mods that re-implement the derived getters on top of the raw counter (for example
 *   "Enigmatic Addons", whose MixinEntity rewrites getPercentFrozen/isFullyFrozen at RETURN using
 *   nothing but ticksFrozen) therefore keep producing frost visuals.
 *
 * The getters below are the only public entry points into the frozen state, so pinning them makes
 * every consumer inert, third-party re-implementations included:
 *   LivingEntity#aiStep      -> freeze damage + freeze immobility  (isFullyFrozen && canFreeze)
 *   LivingEntityRenderer     -> shiver animation                   (isFullyFrozen)
 *   LivingEntity#tryAddFrost -> powder snow slow attribute         (getPercentFrozen)
 *   Gui#render               -> frost screen overlay               (getTicksFrozen>0 / getPercentFrozen)
 *   Entity#baseTick          -> frozen tick decay                  (getTicksFrozen)
 *
 * The HEAD injections cancel before the vanilla body (and before any other mod's RETURN injection)
 * runs, so nothing can restore a non-zero value afterwards.
 */
@Mixin(Entity.class)
public abstract class EntityMixin {

    /** The gate every vanilla freeze writer checks. Permanently false. */
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void nofreeze$neverAllowFreezing(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    /** Drop explicit attempts to raise the counter; zero/negative writes still flow (thawing). */
    @Inject(method = "setTicksFrozen", at = @At("HEAD"), cancellable = true)
    private void nofreeze$blockFrozenTicks(int frozenTicks, CallbackInfo ci) {
        if (frozenTicks > 0) {
            ci.cancel();
        }
    }

    /** The single source of truth: always report "not frozen". */
    @Inject(method = "getTicksFrozen", at = @At("HEAD"), cancellable = true)
    private void nofreeze$reportNeverFrozen(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }

    /** Derived progress value, also used for the powder-snow slowdown modifier. Always 0. */
    @Inject(method = "getPercentFrozen", at = @At("HEAD"), cancellable = true)
    private void nofreeze$reportZeroPercentFrozen(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(0.0F);
    }

    /** Drives the shiver animation, freeze damage and third-party frost particles. Always false. */
    @Inject(method = "isFullyFrozen", at = @At("HEAD"), cancellable = true)
    private void nofreeze$neverFullyFrozen(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
