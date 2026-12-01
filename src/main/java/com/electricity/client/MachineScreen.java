package com.electricity.client;

import com.electricity.block.MachineKind;
import com.electricity.menu.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Interface dessinée à la main (pas de texture) : panneau, emplacements, jauges et mesures. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final int BG = 0xFFC6C6C6, LIGHT = 0xFFFFFFFF, DARK = 0xFF555555, SLOT = 0xFF8B8B8B;
    private static final int SCREEN_BG = 0xFF1B2A1E, SCREEN_FG = 0xFF7CFF9A;

    public MachineScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176;
        imageHeight = 166;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
    }

    private static void bevel(GuiGraphics g, int x, int y, int w, int h, int fill, boolean sunken) {
        g.fill(x, y, x + w, y + h, sunken ? LIGHT : DARK);
        g.fill(x, y, x + w - 1, y + h - 1, sunken ? DARK : LIGHT);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    @Override
    protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        g.fill(x + 1, y, x + imageWidth - 1, y + imageHeight, 0xFF000000);
        g.fill(x, y + 1, x + imageWidth, y + imageHeight - 1, 0xFF000000);
        bevel(g, x + 1, y + 1, imageWidth - 2, imageHeight - 2, BG, false);
        for (Slot s : menu.slots) bevel(g, x + s.x - 1, y + s.y - 1, 18, 18, SLOT, true);

        MachineKind k = menu.kind;
        // Écran de mesures (style afficheur LCD).
        int sx = x + (k.slots > 0 ? 104 : 8), sy = y + 16, sw = (k.slots > 0 ? 64 : 160), sh = 58;
        bevel(g, sx, sy, sw, sh, SCREEN_BG, true);
        int tx = sx + 4, ty = sy + 4;
        g.drawString(font, String.format("%.1f V", menu.voltage()), tx, ty, SCREEN_FG, false);
        g.drawString(font, String.format("%.2f A", Math.abs(menu.current())), tx, ty + 11, SCREEN_FG, false);
        g.drawString(font, Math.abs(menu.power()) + " W", tx, ty + 22, SCREEN_FG, false);
        g.drawString(font, Component.translatable("gui.electricity.nominal", menu.nominal()), tx, ty + 37, 0xFF4FA866, false);
        if (k.slots == 0) {
            Component state = switch (k) {
                case BATTERY -> Component.translatable(menu.current() > 0.01 ? "gui.electricity.discharging"
                        : menu.current() < -0.01 ? "gui.electricity.charging" : "gui.electricity.idle");
                default -> Component.translatable("gui.electricity.sunlight", Math.round(menu.bar() * 100));
            };
            g.drawString(font, state, tx + 80, ty, SCREEN_FG, false);
            if (k == MachineKind.BATTERY) g.drawString(font, menu.aux() + " kJ", tx + 80, ty + 11, SCREEN_FG, false);
        }

        // Jauge principale.
        double bar = menu.bar();
        int color = switch (k) {
            case BATTERY -> bar > 0.5 ? 0xFF3FD14F : bar > 0.2 ? 0xFFE0C030 : 0xFFE04030;
            case SOLAR_PANEL -> 0xFFF2D43C;
            case ELECTRIC_FURNACE -> 0xFFFF8A2A;
            default -> 0xFFFF5A1F;
        };
        if (k.isGenerator()) {
            // flamme verticale au-dessus de l'emplacement de combustible
            bevel(g, x + 26, y + 18, 16, 30, 0xFF3A3A3A, true);
            int h = (int) Math.round(28 * bar);
            g.fill(x + 27, y + 47 - h, x + 41, y + 47, color);
            if (h > 2) g.fill(x + 30, y + 47 - h + 2, x + 38, y + 47, 0xFFFFC040);
            g.drawString(font, Component.translatable("gui.electricity.fuel_left", menu.aux()), x + 46, y + 58, 0xFF404040, false);
        } else if (k == MachineKind.ELECTRIC_FURNACE) {
            bevel(g, x + 47, y + 38, 27, 10, 0xFF3A3A3A, true);
            g.fill(x + 48, y + 39, x + 48 + (int) Math.round(25 * bar), y + 47, color);
        } else {
            bevel(g, x + 8, y + 76 - 0, 160, 6, 0xFF3A3A3A, true);
            g.fill(x + 9, y + 77, x + 9 + (int) Math.round(158 * bar), y + 81, color);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 8, 6, 0xFF404040, false);
        if (menu.kind.slots > 0) g.drawString(font, playerInventoryTitle, 8, imageHeight - 94, 0xFF404040, false);
    }
}
