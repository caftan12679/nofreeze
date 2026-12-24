package com.nofreeze;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * No Freeze - makes every entity (mobs, animals, players...) completely immune to freezing.
 *
 * The actual work is done by mixins:
 *   - EntityMixin          -> Entity#canFreeze always returns false, and positive writes to
 *                             Entity#ticksFrozen are cancelled.
 *   - PowderSnowBlockMixin -> swallows the snowflake particles powder snow emits for entities
 *                             that move inside it.
 *
 * Result: no frost overlay, no shivering animation, no freeze damage, no freeze immobility
 * and no snowflake particles.
 */
@Mod(NoFreezeMod.MODID)
public class NoFreezeMod {
    public static final String MODID = "nofreeze";
    private static final Logger LOGGER = LogUtils.getLogger();

    public NoFreezeMod() {
        LOGGER.info("[{}] loaded - all entities are immune to freezing", MODID);
    }
}
