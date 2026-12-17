package dev.melodyharp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Clicks notes in Melody's Harp. Hold Shift to pause.
 * Middle-clicks a note when it reaches the button row (shown as a quartz block).
 */
public class MelodyHarp implements ClientModInitializer {
    private static final int LSHIFT = 340, RSHIFT = 344; // GLFW key codes

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof ContainerScreen chest)) return;
            String title = screen.getTitle().getString().replaceAll("§.", "").trim();
            if (!title.startsWith("Harp - ")) return;

            Solver solver = new Solver();
            ScreenKeyboardEvents.afterKeyPress(screen).register((s, e) -> {
                if (e.key() == LSHIFT || e.key() == RSHIFT) solver.paused = true;
            });
            ScreenKeyboardEvents.afterKeyRelease(screen).register((s, e) -> {
                if (e.key() == LSHIFT || e.key() == RSHIFT) solver.paused = false;
            });
            ScreenEvents.afterTick(screen).register(s -> solver.tick(client, chest));
        });
    }

    private static final class Solver {
        // min ticks between clicks on one slot, in case one step arrives split over two ticks
        private static final int COOLDOWN = 3;

        boolean paused;
        int containerId = -1, ticks;
        Item[] last = new Item[0];
        int[] lastClick = new int[0];

        void tick(Minecraft mc, ContainerScreen screen) {
            if (mc.player == null || mc.gameMode == null) return;
            ChestMenu menu = (ChestMenu) screen.getMenu();
            int size = menu.getRowCount() * 9;
            if (menu.containerId != containerId || last.length != size) {
                containerId = menu.containerId;
                last = new Item[size];
                lastClick = new int[size];
                java.util.Arrays.fill(lastClick, -COOLDOWN);
            }
            ticks++;
            Container items = menu.getContainer();
            Item[] now = new Item[size];
            // did the notes move down a row? (anything outside the button row changed)
            boolean step = false;
            for (int slot = 0; slot < size; slot++) {
                now[slot] = items.getItem(slot).getItem();
                if ((slot < 36 || slot >= 45) && last[slot] != null && now[slot] != last[slot]) step = true;
            }
            for (int slot = 0; slot < size; slot++) {
                // click new quartz, and quartz that stayed through a step (same-column notes back to back)
                if (now[slot] == Items.QUARTZ_BLOCK && (step || last[slot] != Items.QUARTZ_BLOCK)
                        && ticks - lastClick[slot] >= COOLDOWN && !paused) {
                    mc.gameMode.handleContainerInput(containerId, slot, 2, ContainerInput.CLONE, mc.player);
                    lastClick[slot] = ticks;
                }
            }
            last = now;
        }
    }
}
