package br.com.maresindomitos.ui;

import br.com.maresindomitos.character.ModAttachments;
import br.com.maresindomitos.character.PlayerData;
import br.com.maresindomitos.factions.Faction;
import br.com.maresindomitos.network.Net;
import br.com.maresindomitos.races.Race;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;

public class CharacterScreen extends Screen {
    private static final int W = 300, H = 200;
    private static final long SPIN_MS = 5000;

    private int left, top;
    private Faction faction = Faction.PIRATA;
    private Button confirm;
    private boolean waiting;
    private long spinStart = -1;
    private Race result;
    private int lastSector = -1;
    private boolean finished;

    public CharacterScreen() {
        super(Component.translatable("screen.maresindomitos.title"));
    }

    private PlayerData data() { return minecraft.player.getData(ModAttachments.DATA); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        confirm = null;
        if (data().created() && result == null) return; // modo ficha
        for (Faction f : Faction.values()) {
            Button b = Button.builder(f.title(), x -> faction = f)
                    .bounds(left + 8, top + 22 + f.ordinal() * 22, 80, 20).build();
            b.active = !waiting && result == null;
            addRenderableWidget(b);
        }
        confirm = addRenderableWidget(Button.builder(Component.translatable("screen.maresindomitos.spin"), b -> {
            if (result != null) { onClose(); return; }
            waiting = true;
            PacketDistributor.sendToServer(new Net.Create(faction.ordinal()));
            rebuildWidgets();
        }).bounds(left + 160, top + H - 26, 132, 20).build());
        confirm.active = !waiting && result == null || finished;
        if (finished) confirm.setMessage(Component.translatable("gui.done"));
    }

    public void spin(int race) {
        result = Race.byId(race);
        spinStart = Util.getMillis();
        rebuildWidgets();
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(left, top, left + W, top + H, 0xD0101822);
        g.renderOutline(left, top, W, H, 0xFFE0B04A);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.drawCenteredString(font, title, left + W / 2, top + 7, 0xFFE0B04A);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, left + 92, top + 22, left + 152, top + 120,
                38, 0.0625F, mouseX, mouseY, minecraft.player);

        if (data().created() && result == null) {
            Race race = Race.byId(data().race());
            Faction f = Faction.byId(data().faction());
            g.drawString(font, race.title(), left + 165, top + 40, race.color);
            if (f != null) g.drawString(font, f.title(), left + 165, top + 54, 0xFFFFFFFF);
            g.drawString(font, Component.translatable("screen.maresindomitos.bounty", data().bounty()),
                    left + 165, top + 68, 0xFFFFD766);
            g.drawWordWrap(font, Component.translatable("race.maresindomitos." + race.key + ".desc"),
                    left + 12, top + 130, W - 24, 0xFFCCCCCC);
            return;
        }

        g.drawWordWrap(font, faction.description(), left + 8, top + 124, 144, 0xFFCCCCCC);

        // aceleracao e desaceleracao suaves (smootherstep)
        float t = spinStart < 0 ? 0 : Math.min(1F, (Util.getMillis() - spinStart) / (float) SPIN_MS);
        float eased = t * t * t * (t * (t * 6 - 15) + 10);
        float rotation = result == null ? 0 : eased * (360 * 6 - (result.ordinal() * 72 + 36));
        int cx = left + 226, cy = top + 78;
        drawWheel(g, cx, cy, 50, rotation);

        if (spinStart >= 0) {
            int sector = (int) (((360 - rotation % 360) % 360) / 72) % 5;
            if (sector != lastSector && !finished) {
                lastSector = sector;
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.8F));
            }
            if (t < 1) sparks(g, cx, cy, 55, 16, result.color);
            if (t >= 1 && !finished) {
                finished = true;
                minecraft.getSoundManager().play(
                        SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1F));
                rebuildWidgets();
            }
        }
        if (finished) {
            long age = Util.getMillis() - spinStart - SPIN_MS;
            if (age < 1500) sparks(g, cx, cy, 20 + (int) (age / 20), 40, result.color);
            g.drawCenteredString(font, result.title(), cx, top + 136, result.color);
        }
        for (Race race : Race.values()) {
            g.drawString(font, Component.literal("").append(race.title()).append(" " + race.chance + "%"),
                    left + (race.ordinal() < 3 ? 8 : 90), top + 158 + (race.ordinal() % 3) * 11, race.color);
        }
    }

    private void drawWheel(GuiGraphics g, int cx, int cy, int radius, float rotation) {
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f m = g.pose().last().pose();
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        ring(buf, m, cx, cy, radius + 4, -90, 360, 0xFFE0B04A);
        for (Race race : Race.values()) {
            ring(buf, m, cx, cy, radius, -90 + race.ordinal() * 72 + rotation, 72, race.color);
            ring(buf, m, cx, cy, radius, -90 + race.ordinal() * 72 + rotation, 1.5F, 0xFF101822);
        }
        ring(buf, m, cx, cy, 10, 0, 360, 0xFF101822);
        // ponteiro
        vertex(buf, m, cx - 7, cy - radius - 10, 0xFFFFFFFF);
        vertex(buf, m, cx, cy - radius + 6, 0xFFFF4040);
        vertex(buf, m, cx + 7, cy - radius - 10, 0xFFFFFFFF);
        BufferUploader.drawWithShader(buf.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        for (Race race : Race.values()) {
            double a = Math.toRadians(-90 + race.ordinal() * 72 + 36 + rotation);
            String letter = race.title().getString().substring(0, 2);
            g.drawCenteredString(font, letter, cx + (int) (Math.cos(a) * radius * 0.65),
                    cy + (int) (Math.sin(a) * radius * 0.65) - 4, 0xFFFFFFFF);
        }
    }

    private static void ring(BufferBuilder buf, Matrix4f m, int cx, int cy, float r, float start, float sweep, int color) {
        int steps = Math.max(1, (int) (sweep / 6));
        for (int i = 0; i < steps; i++) {
            double a = Math.toRadians(start + sweep * i / steps);
            double b = Math.toRadians(start + sweep * (i + 1) / steps);
            vertex(buf, m, cx, cy, color);
            vertex(buf, m, cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, color);
            vertex(buf, m, cx + (float) Math.cos(b) * r, cy + (float) Math.sin(b) * r, color);
        }
    }

    private static void vertex(BufferBuilder buf, Matrix4f m, float x, float y, int color) {
        buf.addVertex(m, x, y, 0).setColor(color);
    }

    private static void sparks(GuiGraphics g, int cx, int cy, int radius, int count, int color) {
        double time = Util.getMillis() / 300.0;
        for (int i = 0; i < count; i++) {
            double a = i * 2.399 + time;
            double r = radius + Math.sin(time * 3 + i) * 5;
            int x = cx + (int) (Math.cos(a) * r), y = cy + (int) (Math.sin(a) * r);
            g.fill(x, y, x + 2, y + 2, color);
        }
    }
}
