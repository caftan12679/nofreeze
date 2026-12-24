package com.nofreeze.mixin;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@code PowderSnowBlock#entityInside} emits {@code ParticleTypes.SNOWFLAKE} on the client
 * whenever an entity moves horizontally inside powder snow. That call is <b>not</b> behind
 * {@code canFreeze()}, so it has to be silenced separately - otherwise entities would still
 * kick up snowflakes while walking through powder snow.
 *
 * The redirect only touches that single call site; the vanilla "is in powder snow" flag, fire
 * extinguishing and stuck-in-block handling underneath are left untouched.
 */
@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {

    @Redirect(
            method = "entityInside",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"
            )
    )
    private void nofreeze$suppressSnowflakeParticles(Level level, ParticleOptions particle,
                                                     double x, double y, double z,
                                                     double xSpeed, double ySpeed, double zSpeed) {
        // Intentionally empty: the powder snow snowflake particles are dropped entirely.
    }
}
