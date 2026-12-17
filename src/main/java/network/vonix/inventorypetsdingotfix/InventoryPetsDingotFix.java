package network.vonix.inventorypetsdingotfix;

import com.inventorypets.init.ModDataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Compatibility patch for Inventory Pets 2.2.9.
 *
 * <p>The actual patch is the mixin in {@code DingotInventoryTickMixin}. This entrypoint
 * intentionally registers no blocks, items, entities, payloads, commands, or gameplay events in
 * normal operation.
 */
@Mod(InventoryPetsDingotFix.MODID)
public final class InventoryPetsDingotFix {

    public static final String MODID = "inventorypetsdingotfix";
    private static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    private static final String SELF_TEST_PROPERTY = "inventorypetsdingotfix.selftest";

    public InventoryPetsDingotFix(IEventBus modBus, ModContainer container) {
        LOGGER.info("[{}] active for Inventory Pets 2.2.9: null Dingot structure data is guarded", MODID);
        if (Boolean.getBoolean(SELF_TEST_PROPERTY)) {
            NeoForge.EVENT_BUS.addListener(this::runSelfTest);
            LOGGER.info("[{}] opt-in runtime self-test enabled", MODID);
        }
    }

    /**
     * Opt-in runtime gate used by the development build only. It ticks a real Dingot with
     * {@code STRUCTURE_CHECK=true} and a missing {@code STRUCTURE_TO_FIND} component through the
     * player inventory tick path, checks the null case does not throw, and checks a valid Dingot
     * keeps its structure data. Only disposable test servers enable it.
     */
    private void runSelfTest(ServerStartedEvent event) {
        Item dingot = BuiltInRegistries.ITEM.get(ResourceLocation.parse("inventorypets:pet_dingot"));
        if (dingot == null || dingot == Items.AIR) {
            throw new IllegalStateException("inventorypets:pet_dingot is not registered");
        }

        ServerLevel level = event.getServer().overworld();
        FakePlayer player = FakePlayerFactory.getMinecraft(level);

        ItemStack valid = new ItemStack(dingot);
        valid.set(ModDataComponents.STRUCTURE_CHECK.get(), true);
        valid.set(ModDataComponents.STRUCTURE_TO_FIND.get(), "Plains|100|200");
        player.getInventory().setItem(0, valid);
        for (int i = 0; i < 5; i++) {
            player.getInventory().tick();
        }
        if (!valid.has(ModDataComponents.STRUCTURE_CHECK)
                || !"Plains|100|200".equals(valid.get(ModDataComponents.STRUCTURE_TO_FIND))) {
            throw new IllegalStateException("valid Dingot structure data was modified: " + valid.getComponentsPatch());
        }

        ItemStack corrupt = new ItemStack(dingot);
        corrupt.set(ModDataComponents.STRUCTURE_CHECK.get(), true);
        if (corrupt.has(ModDataComponents.STRUCTURE_TO_FIND)) {
            throw new IllegalStateException("test Dingot unexpectedly has STRUCTURE_TO_FIND");
        }
        player.getInventory().setItem(0, corrupt);
        for (int i = 0; i < 60; i++) {
            player.getInventory().tick();
        }
        if (corrupt.has(ModDataComponents.STRUCTURE_CHECK)) {
            throw new IllegalStateException("dangling STRUCTURE_CHECK was not cleared");
        }
        if (player.getInventory().getItem(0) != corrupt || !player.getInventory().getItem(0).is(dingot)) {
            throw new IllegalStateException("corrupt Dingot did not stay in the player inventory");
        }
        for (int i = 0; i < 20; i++) {
            player.getInventory().tick();
        }

        ItemStack secondCorrupt = new ItemStack(dingot);
        secondCorrupt.set(ModDataComponents.STRUCTURE_CHECK.get(), true);
        player.getInventory().setItem(1, secondCorrupt);
        for (int i = 0; i < 45; i++) {
            player.getInventory().tick();
        }
        if (secondCorrupt.has(ModDataComponents.STRUCTURE_CHECK)) {
            throw new IllegalStateException("second dangling Dingot was not cleared");
        }

        LOGGER.info("[{}] PASS: corrupt Dingot ticked 125 times without NPE, dangling flag cleared, item kept, valid structure data preserved", MODID);
        event.getServer().halt(false);
    }
}
