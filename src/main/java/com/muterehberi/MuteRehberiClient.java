package com.muterehberi;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class MuteRehberiClient implements ClientModInitializer {

    private static boolean isOpen = false;
    private static KeyMapping toggleKey;

    private record Ceza(String sebep, String sure, boolean uyariGerekli) {}

    private static final List<Ceza> CEZALAR = List.of(
            new Ceza("Spam / Flood / Harf Uzatma", "15m", true),
            new Ceza("Hakaret", "30m", true),
            new Ceza("Siyaset", "30m", true),
            new Ceza("Sunucu Huzurunu Bozmak", "30m", true),
            new Ceza("Cinsellik", "1h", true),
            new Ceza("Küfür", "1h", false),
            new Ceza("Irkçılık", "1h", false),
            new Ceza("Yetkiliye Küfür", "2h", false),
            new Ceza("Ağır Küfür", "3h", false),
            new Ceza("Ailevi Küfür", "6h", false),
            new Ceza("Yetkiliye Ailevi Küfür", "12h", false),
            new Ceza("Ağır Ailevi Küfür", "24h", false),
            new Ceza("Dini ve Milli Değerlere Küfür / Hakaret", "Perma", false)
    );

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.muterehberi.toggle",
                GLFW.GLFW_KEY_M,
                "category.muterehberi"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                isOpen = !isOpen;
            }
        });

        HudRenderCallback.EVENT.register((graphics, tickCounter) -> {
            if (!isOpen) return;
            renderPanel(graphics);
        });
    }

    private void renderPanel(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        Font font = mc.font;
        int panelWidth = 265;
        int rowHeight = 12;
        int headerHeight = 20;
        int footerHeight = 64;
        int panelHeight = headerHeight + (CEZALAR.size() * rowHeight) + footerHeight;

        int x = 10;
        int y = 10;

        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xCC111118);
        graphics.renderOutline(x, y, panelWidth, panelHeight, 0xFFFFAA00);

        graphics.drawString(font, "§6§lMUTE CEZA REHBERİ §7[M]", x + 8, y + 6, 0xFFFFFF, true);
        graphics.fill(x + 6, y + 17, x + panelWidth - 6, y + 18, 0x55FFFFFF);

        int currentY = y + headerHeight + 2;

        for (Ceza c : CEZALAR) {
            String etiket = c.uyariGerekli ? " §e[Önce Uyarı]" : "";
            graphics.drawString(font, "§f• " + c.sebep + etiket, x + 8, currentY, 0xFFFFFF, false);

            String sureText = "§c§l" + c.sure;
            int sureWidth = font.width(sureText);
            graphics.drawString(font, sureText, x + panelWidth - sureWidth - 8, currentY, 0xFFFFFF, false);

            currentY += rowHeight;
        }

        currentY += 3;
        graphics.fill(x + 6, currentY, x + panelWidth - 6, currentY + 1, 0x55FFFFFF);
        currentY += 5;

        graphics.drawString(font, "§b§lYan Hesap Kuralı:", x + 8, currentY, 0xFFFFFF, false);
        currentY += 10;
        graphics.drawString(font, "§7Aynı konuyu sürdüren yan hesaba da ana hesap süresi atılır.", x + 8, currentY, 0xFFFFFF, false);
        currentY += 13;

        graphics.drawString(font, "§a§lUyarı Prosedürü:", x + 8, currentY, 0xFFFFFF, false);
        currentY += 10;
        graphics.drawString(font, "§7Küfür, ailevi, ırkçılık, dini/milli hariç tümünde önce uyar.", x + 8, currentY, 0xFFFFFF, false);
    }
}
