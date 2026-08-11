package com.moonshot.countdown.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

public class CountdownHudRenderer implements HudRenderCallback {

    @Override
    public void onHudRender(DrawContext drawContext, float tickDelta) {
        if (!CountdownClientState.isRunning() && CountdownClientState.getRemainingTicks() <= 0) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden) {
            return;
        }

        long ticks = CountdownClientState.getRemainingTicks();
        long totalSeconds = ticks / 20;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        String timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);

        TextRenderer textRenderer = client.textRenderer;
        int screenWidth = client.getWindow().getScaledWidth();

        String label = "\u5269\u4f59\u65f6\u95f4";
        int labelWidth = textRenderer.getWidth(label);
        int timeWidth = textRenderer.getWidth(timeStr);
        int maxWidth = Math.max(labelWidth, timeWidth);

        int padding = 10;
        int accentWidth = 3;
        int bgWidth = maxWidth + padding * 2 + accentWidth;
        int bgHeight = 34;
        int bgX = screenWidth - bgWidth - 12;
        int bgY = 12;

        // Semi-transparent dark background
        drawContext.fill(bgX, bgY, bgX + bgWidth, bgY + bgHeight, 0xCC000000);

        // Decorative accent bar on the left (changes color based on urgency)
        int accentColor = getAccentColor(ticks);
        drawContext.fill(bgX, bgY, bgX + accentWidth, bgY + bgHeight, accentColor);

        // Small top highlight line for modern look
        int highlightColor = (accentColor & 0x00FFFFFF) | 0x66000000;
        drawContext.fill(bgX + accentWidth, bgY, bgX + bgWidth, bgY + 1, highlightColor);

        int textX = bgX + accentWidth + padding;
        int labelY = bgY + 5;
        int timeY = bgY + 18;

        // Label: remaining time (gray, small)
        drawContext.drawTextWithShadow(textRenderer, label, textX, labelY, 0xAAAAAA);

        // Time display (color changes with urgency)
        int timeColor = getTimeColor(ticks);
        drawContext.drawTextWithShadow(textRenderer, timeStr, textX, timeY, timeColor);
    }

    private int getTimeColor(long ticks) {
        if (ticks <= 0) return 0xFF5555;
        if (ticks < 600) return 0xFF5555;      // < 30s: red
        if (ticks < 3600) return 0xFFAA00;     // < 3min: orange
        if (ticks < 7200) return 0xFFFF55;     // < 6min: yellow
        return 0x55FF55;                       // >= 6min: green
    }

    private int getAccentColor(long ticks) {
        if (ticks <= 0) return 0xFF3333;
        if (ticks < 600) {
            // Pulsing red when urgent
            long pulse = (System.currentTimeMillis() / 200) % 2;
            return pulse == 0 ? 0xFF2222 : 0xFF6666;
        }
        if (ticks < 3600) return 0xFF8800;
        if (ticks < 7200) return 0xDDDD33;
        return 0x33DD33;
    }
}
