package btwport;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;

public class BtwPort implements ModInitializer {
    private static final RegistryKey<Item> STICK_KEY =
            RegistryKey.of(RegistryKeys.ITEM, Identifier.of("btwport", "pointy_stick"));

    @Override
    public void onInitialize() {
        // Durability 2, as in BTW CE
        Item pointyStick = Registry.register(Registries.ITEM, STICK_KEY,
                new Item(new Item.Settings().registryKey(STICK_KEY).maxDamage(2)));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.add(pointyStick));

        // Logs broken without an axe or pointy stick drop nothing
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (player.isCreative() || !state.isIn(BlockTags.LOGS)) return true;
            ItemStack tool = player.getMainHandStack();
            if (tool.isIn(ItemTags.AXES) || tool.isOf(pointyStick)) return true;
            world.breakBlock(pos, false, player);
            return false;
        });

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            ItemStack tool = player.getMainHandStack();
            if (!player.isCreative() && state.isIn(BlockTags.LOGS) && tool.isOf(pointyStick)) {
                tool.damage(1, player, EquipmentSlot.MAINHAND);
            }
        });
    }
}
