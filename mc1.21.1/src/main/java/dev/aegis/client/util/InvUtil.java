package dev.aegis.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import java.util.function.Predicate;

public final class InvUtil {
    private InvUtil() {
    }

    public static int findHotbar(PlayerEntity player, Predicate<ItemStack> predicate) {
        for (int i = 0; i < 9; i++) {
            if (predicate.test(player.getInventory().getStack(i))) {
                return i;
            }
        }
        return -1;
    }

    public static boolean ensureSelected(PlayerEntity player, int slot) {
        if (slot < 0 || slot > 8) {
            return false;
        }
        if (player.getInventory().selectedSlot == slot) {
            return true;
        }
        player.getInventory().selectedSlot = slot;
        return false;
    }

    public static boolean isWeapon(ItemStack stack) {
        return stack.getItem() instanceof SwordItem
                || stack.getItem() instanceof AxeItem
                || stack.getItem() instanceof TridentItem
                || stack.getItem() instanceof MaceItem;
    }

    public static boolean isRiptideTrident(ItemStack stack) {
        if (!stack.isOf(Items.TRIDENT)) {
            return false;
        }
        ItemEnchantmentsComponent enchantments = EnchantmentHelper.getEnchantments(stack);
        for (RegistryEntry<Enchantment> entry : enchantments.getEnchantments()) {
            if (entry.matchesKey(Enchantments.RIPTIDE)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isChestplate(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem armor && armor.getSlotType() == EquipmentSlot.CHEST;
    }

    public static boolean isElytra(ItemStack stack) {
        return stack.isOf(Items.ELYTRA);
    }

    public static boolean isBlock(ItemStack stack) {
        return stack.getItem() instanceof BlockItem;
    }

    /**
     * Swaps the chest slot (which must hold an elytra) with a matching chestplate from the inventory.
     * Uses three pickup clicks on the player's own screen handler, which is exactly what the vanilla
     * inventory screen does, so it is accepted by unmodded servers.
     */
    public static boolean swapElytraToChestplate(PlayerEntity player) {
        return swapChest(player, InvUtil::isElytra, InvUtil::isChestplate);
    }

    public static boolean swapChestplateToElytra(PlayerEntity player) {
        return swapChest(player, InvUtil::isChestplate, InvUtil::isElytra);
    }

    private static boolean swapChest(PlayerEntity player, Predicate<ItemStack> expectedChest, Predicate<ItemStack> replacement) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.interactionManager == null) {
            return false;
        }
        PlayerScreenHandler handler = player.playerScreenHandler;
        if (player.currentScreenHandler != handler) {
            return false;
        }
        int chestSlot = 6;
        ItemStack chest = handler.getSlot(chestSlot).getStack();
        if (!expectedChest.test(chest)) {
            return false;
        }
        int source = -1;
        for (int i = 9; i <= 44; i++) {
            ItemStack stack = handler.getSlot(i).getStack();
            if (replacement.test(stack)) {
                source = i;
                break;
            }
        }
        if (source < 0) {
            return false;
        }
        mc.interactionManager.clickSlot(handler.syncId, source, 0, SlotActionType.PICKUP, player);
        mc.interactionManager.clickSlot(handler.syncId, chestSlot, 0, SlotActionType.PICKUP, player);
        mc.interactionManager.clickSlot(handler.syncId, source, 0, SlotActionType.PICKUP, player);
        return true;
    }
}
