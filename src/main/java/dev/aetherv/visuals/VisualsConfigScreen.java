package dev.aetherv.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** A compact, responsive Dark Purple settings screen. */
public final class VisualsConfigScreen extends Screen {
    private static final int BG = 0xF00C0B14;
    private static final int PANEL = 0xF0181624;
    private static final int PANEL_HOVER = 0xFF242033;
    private static final int BORDER = 0xFF302A43;
    private static final int TEXT = 0xFFF4F0FF;
    private static final int MUTED = 0xFFAAA4BE;
    private static final int ACCENT = 0xFFAA8BFF;
    private static final int ACCENT_DARK = 0xFF7252C9;
    private static final int GREEN = 0xFF9BDFC6;

    private enum Tab { VISUALS, HUD }
    private Tab tab = Tab.VISUALS;
    private int panelLeft, panelTop, panelWidth, panelHeight, sideWidth;
    private int contentLeft, contentRight, contentTop;

    public VisualsConfigScreen() { super(Text.literal("Aether Visuals")); }

    @Override
    protected void init() {
        panelWidth = Math.min(560, Math.max(280, width - 24));
        panelHeight = Math.min(390, Math.max(250, height - 24));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        sideWidth = Math.min(132, Math.max(92, panelWidth / 4));
        contentLeft = panelLeft + sideWidth + 18;
        contentRight = panelLeft + panelWidth - 18;
        contentTop = panelTop + 72;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(0, 0, width, height, 0x9906040D);

        // Main shell and top accent.
        ctx.fill(panelLeft - 1, panelTop - 1, panelLeft + panelWidth + 1, panelTop + panelHeight + 1, BORDER);
        ctx.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, BG);
        ctx.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 3, ACCENT);
        ctx.fill(panelLeft, panelTop + 3, panelLeft + sideWidth, panelTop + panelHeight, 0xFF100E19);
        ctx.fill(panelLeft + sideWidth, panelTop + 3, panelLeft + sideWidth + 1, panelTop + panelHeight, BORDER);

        ctx.drawTextWithShadow(textRenderer, Text.literal("AETHER"), panelLeft + 16, panelTop + 17, TEXT);
        ctx.drawText(textRenderer, Text.literal("VISUALS CLIENT"), panelLeft + 16, panelTop + 31, MUTED, false);
        ctx.fill(panelLeft + 14, panelTop + 51, panelLeft + sideWidth - 14, panelTop + 52, BORDER);

        drawNav(ctx, mouseX, mouseY, Tab.VISUALS, "Visuals", panelTop + 66);
        drawNav(ctx, mouseX, mouseY, Tab.HUD, "HUD", panelTop + 96);
        ctx.drawText(textRenderer, Text.literal("v1.2.0"), panelLeft + 16, panelTop + panelHeight - 22, 0xFF716B83, false);

        ctx.drawTextWithShadow(textRenderer,
                Text.literal(tab == Tab.VISUALS ? "Visual effects" : "Heads-up display"),
                contentLeft, panelTop + 18, TEXT);
        ctx.drawText(textRenderer,
                Text.literal(tab == Tab.VISUALS ? "Customize your visual experience" : "Control the in-game overlay"),
                contentLeft, panelTop + 34, MUTED, false);

        if (tab == Tab.VISUALS) renderVisuals(ctx, mouseX, mouseY);
        else renderHud(ctx, mouseX, mouseY);

        ctx.drawText(textRenderer, Text.literal("RIGHT SHIFT  ·  AUTO-SAVED"),
                contentLeft, panelTop + panelHeight - 20, 0xFF777186, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawNav(DrawContext ctx, int mx, int my, Tab target, String label, int y) {
        int x = panelLeft + 9;
        int w = sideWidth - 18;
        boolean selected = tab == target;
        boolean hovered = inside(mx, my, x, y, w, 24);
        if (selected) {
            ctx.fill(x, y, x + w, y + 24, 0xFF29213D);
            ctx.fill(x, y + 3, x + 2, y + 21, ACCENT);
        } else if (hovered) ctx.fill(x, y, x + w, y + 24, PANEL_HOVER);
        ctx.drawText(textRenderer, Text.literal(label), x + 10, y + 8, selected ? TEXT : MUTED, false);
    }

    private void renderVisuals(DrawContext ctx, int mx, int my) {
        int rowY = contentTop;
        int rowH = 25;
        int gap = 4;
        row(ctx, mx, my, rowY, "Movement trail", "Particles behind your movement", AetherVisualsClient.CONFIG.movementTrail, 0);
        rowY += rowH + gap;
        row(ctx, mx, my, rowY, "Target aura", "Soft orbit around nearby entities", AetherVisualsClient.CONFIG.targetAura, 1);
        rowY += rowH + gap;
        row(ctx, mx, my, rowY, "Hit particles", "Small impact particle bursts", AetherVisualsClient.CONFIG.hitParticles, 2);
        rowY += rowH + gap;
        row(ctx, mx, my, rowY, "Jump circle", "Ring effect when you land", AetherVisualsClient.CONFIG.jumpCircle, 3);
        rowY += rowH + gap;
        row(ctx, mx, my, rowY, "3D target marker", "Particle cage around entities", AetherVisualsClient.CONFIG.targetRing3d, 4);
        rowY += rowH + gap;
        row(ctx, mx, my, rowY, "China hat", "Decorative ring above your player", AetherVisualsClient.CONFIG.chinaHat, 5);
        rowY += rowH + gap;
        row(ctx, mx, my, rowY, "Orbiting stars", "Floating particles around you", AetherVisualsClient.CONFIG.orbitingStars, 6);
        rowY += rowH + gap;
        row(ctx, mx, my, rowY, "Damage tint", "Subtle screen tint when hit", AetherVisualsClient.CONFIG.damageTint, 7);

        int controlsY = Math.min(panelTop + panelHeight - 51, rowY + rowH + 8);
        int half = (contentRight - contentLeft - 8) / 2;
        smallButton(ctx, mx, my, contentLeft, controlsY, half, "DENSITY  ·  " + AetherVisualsClient.CONFIG.particleDensity);
        smallButton(ctx, mx, my, contentLeft + half + 8, controlsY, half,
                "THEME  ·  " + (AetherVisualsClient.CONFIG.softTheme ? "VIOLET" : "MINT"));
    }

    private void row(DrawContext ctx, int mx, int my, int y, String title, String subtitle, boolean enabled, int id) {
        int x = contentLeft;
        int w = contentRight - contentLeft;
        boolean hovered = inside(mx, my, x, y, w, 25);
        ctx.fill(x, y, x + w, y + 25, hovered ? PANEL_HOVER : PANEL);
        ctx.drawText(textRenderer, Text.literal(title), x + 8, y + 3, TEXT, false);
        ctx.drawText(textRenderer, Text.literal(subtitle), x + 8, y + 14, MUTED, false);
        int sx = contentRight - 35;
        int sy = y + 7;
        ctx.fill(sx, sy, sx + 26, sy + 12, enabled ? ACCENT_DARK : 0xFF393545);
        ctx.fill(enabled ? sx + 15 : sx + 2, sy + 2, enabled ? sx + 24 : sx + 11, sy + 10, enabled ? 0xFFEDE5FF : 0xFFB7B1C4);
    }

    private void renderHud(DrawContext ctx, int mx, int my) {
        int x = contentLeft;
        int y = contentTop + 12;
        int w = contentRight - contentLeft;
        ctx.fill(x, y, x + w, y + 70, PANEL);
        ctx.fill(x, y, x + 3, y + 70, ACCENT);
        ctx.drawText(textRenderer, Text.literal("AETHER  /  VISUALS"), x + 12, y + 12, TEXT, false);
        ctx.drawText(textRenderer, Text.literal("VISUAL OVERLAY"), x + 12, y + 29, MUTED, false);
        ctx.drawText(textRenderer, Text.literal("FPS  " + (client == null ? "--" : client.getCurrentFps())), x + 12, y + 47, ACCENT, false);
        ctx.drawText(textRenderer, Text.literal("LIVE PREVIEW"), x + w - 80, y + 47, GREEN, false);
        row(ctx, mx, my, y + 84, "Show HUD", "Display the Aether status panel in-game", AetherVisualsClient.CONFIG.hud, 8);
        ctx.drawText(textRenderer, Text.literal("The HUD stays hidden when Minecraft's own HUD is hidden."),
                x, y + 125, MUTED, false);
    }

    private void smallButton(DrawContext ctx, int mx, int my, int x, int y, int w, String label) {
        boolean hovered = inside(mx, my, x, y, w, 20);
        ctx.fill(x, y, x + w, y + 20, hovered ? PANEL_HOVER : 0xFF211D30);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, y + 6, TEXT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (inside(mouseX, mouseY, panelLeft + 9, panelTop + 66, sideWidth - 18, 24)) { tab = Tab.VISUALS; return true; }
        if (inside(mouseX, mouseY, panelLeft + 9, panelTop + 96, sideWidth - 18, 24)) { tab = Tab.HUD; return true; }
        if (tab == Tab.VISUALS) {
            int y = contentTop;
            int[] ids = {0,1,2,3,4,5,6,7};
            for (int id : ids) {
                if (inside(mouseX, mouseY, contentLeft, y, contentRight - contentLeft, 25)) { toggle(id); return true; }
                y += 29;
            }
            int controlsY = Math.min(panelTop + panelHeight - 51, contentTop + 8 * 29 - 29 + 25 + 8);
            int half = (contentRight - contentLeft - 8) / 2;
            if (inside(mouseX, mouseY, contentLeft, controlsY, half, 20)) {
                AetherVisualsClient.CONFIG.particleDensity = AetherVisualsClient.CONFIG.particleDensity % 4 + 1;
                AetherVisualsClient.CONFIG.save(); return true;
            }
            if (inside(mouseX, mouseY, contentLeft + half + 8, controlsY, half, 20)) {
                AetherVisualsClient.CONFIG.softTheme = !AetherVisualsClient.CONFIG.softTheme;
                AetherVisualsClient.CONFIG.save(); return true;
            }
        } else {
            int y = contentTop + 12 + 84;
            if (inside(mouseX, mouseY, contentLeft, y, contentRight - contentLeft, 25)) {
                AetherVisualsClient.CONFIG.hud = !AetherVisualsClient.CONFIG.hud;
                AetherVisualsClient.CONFIG.save(); return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static void toggle(int id) {
        var c = AetherVisualsClient.CONFIG;
        switch (id) {
            case 0 -> c.movementTrail = !c.movementTrail;
            case 1 -> c.targetAura = !c.targetAura;
            case 2 -> c.hitParticles = !c.hitParticles;
            case 3 -> c.jumpCircle = !c.jumpCircle;
            case 4 -> c.targetRing3d = !c.targetRing3d;
            case 5 -> c.chinaHat = !c.chinaHat;
            case 6 -> c.orbitingStars = !c.orbitingStars;
            case 7 -> c.damageTint = !c.damageTint;
            case 8 -> c.hud = !c.hud;
        }
        c.save();
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override public boolean shouldPause() { return false; }
}
