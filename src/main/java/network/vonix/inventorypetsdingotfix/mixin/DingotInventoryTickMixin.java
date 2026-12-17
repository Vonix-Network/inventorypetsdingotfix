package network.vonix.inventorypetsdingotfix.mixin;

import com.inventorypets.init.ModDataComponents;
import com.inventorypets.pets.petDingot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Clears a dangling structure-finder flag before Inventory Pets 2.2.9's Dingot tick reads it.
 *
 * <p>`petDingot.inventoryTick` checks `STRUCTURE_CHECK`, then reads `STRUCTURE_TO_FIND` and calls
 * `str.indexOf("|")` without a null check (petDingot.java:121). A Dingot saved with
 * `STRUCTURE_CHECK=true` but no `STRUCTURE_TO_FIND` component throws a NullPointerException on
 * the player tick thread, which kicks the owner on join. Removing only the dangling flag turns the
 * structure search off for that item while leaving every other Dingot mechanic and all valid
 * structure data untouched.
 */
@Mixin(value = petDingot.class, remap = false)
public abstract class DingotInventoryTickMixin {

    private static final Logger LOGGER = LoggerFactory.getLogger("inventorypetsdingotfix");

    @Inject(method = "inventoryTick", at = @At("HEAD"), remap = false)
    private void inventorypetsdingotfix$clearDanglingStructureFlag(
            ItemStack stack,
            Level level,
            Entity entity,
            int slot,
            boolean selected,
            CallbackInfo ci
    ) {
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.STRUCTURE_CHECK))
                && stack.get(ModDataComponents.STRUCTURE_TO_FIND) == null) {
            stack.remove(ModDataComponents.STRUCTURE_CHECK.get());
            LOGGER.warn("[inventorypetsdingotfix] cleared dangling STRUCTURE_CHECK on a Dingot with null STRUCTURE_TO_FIND");
        }
    }
}
