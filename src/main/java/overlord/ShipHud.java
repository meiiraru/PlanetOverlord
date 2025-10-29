package overlord;

import cinnamon.Client;
import cinnamon.gui.widgets.types.ProgressBar;
import cinnamon.model.GeometryHelper;
import cinnamon.model.Vertex;
import cinnamon.render.MatrixStack;
import cinnamon.render.Window;
import cinnamon.render.batch.VertexConsumer;
import cinnamon.text.Style;
import cinnamon.text.Text;
import cinnamon.utils.Alignment;
import cinnamon.utils.Colors;
import cinnamon.utils.UIHelper;
import cinnamon.world.Hud;
import org.joml.Math;

import static org.lwjgl.opengl.GL11.glDepthMask;

public class ShipHud extends Hud {

    protected ProgressBar ammo, fuel;

    protected float fade = 0f, fadeTarget = 0f;
    protected String reason = "";

    @Override
    public void init() {
        super.init();
        health.setWidth(100);

        ammo = new ProgressBar(0, 0, 100, 8, 1f);
        ammo.setColor(Colors.BLUE);
        ammo.setStyle(HUD_STYLE);

        fuel = new ProgressBar(0, 0, 100, 8, 1f);
        fuel.setColor(Colors.ORANGE);
        fuel.setStyle(HUD_STYLE);
    }

    @Override
    public void render(MatrixStack matrices, float delta) {
        Client c = Client.getInstance();
        Ship s = (Ship) c.world.player;
        Window w = Client.getInstance().window;

        float width = health.getWidth() + 10;
        float x = 10f;
        float y = w.getGUIHeight() - 10f;

        renderProgressBar(matrices, x, y, health, "\u2764", s.getHealthProgress(), Colors.RED.argb);
        x += width + 10f;

        renderProgressBar(matrices, x, y, ammo, "\u2604", s.getAmmoProgress(), Colors.BLUE.argb);
        x += width + 10f;

        renderProgressBar(matrices, x, y, fuel, "\u2318", s.getFuelProgress(), Colors.ORANGE.argb);
        x += width + 10f;

        Text.empty().withStyle(Style.EMPTY.outlined(true).guiStyle(HUD_STYLE))
                .append("\u20A2").withStyle(Style.EMPTY.color(Colors.GREEN.argb))
                .append(" ")
                .append(s.getCredits())
                .render(VertexConsumer.MAIN, matrices, x, y, Alignment.TOP_LEFT);

        Text.of(reason)
                .withStyle(Style.EMPTY.outlined(true).guiStyle(HUD_STYLE))
                .render(VertexConsumer.MAIN, matrices,
                        c.window.getGUIWidth() / 2f,
                        c.window.getGUIHeight() / 2f - 30f,
                        Alignment.CENTER);

        VertexConsumer.finishAllBatches(c.camera);

        if (fadeTarget <= 0f)
            return;

        float dt = UIHelper.tickDelta(0.8f);
        fade = Math.lerp(fade, fadeTarget, dt);
        int color = ((int) (fade * 0xFF) << 24);

        Vertex[] vertices = GeometryHelper.quad(
                matrices,
                0, 0,
                c.window.getGUIWidth(), c.window.getGUIHeight()
        );

        for (Vertex vertex : vertices)
            vertex.color(color);

        glDepthMask(false);
        VertexConsumer.MAIN.consume(vertices);
        VertexConsumer.MAIN.finishBatch(c.camera);
        glDepthMask(true);

        VertexConsumer.finishAllBatches(c.camera);
    }

    protected void renderProgressBar(MatrixStack matrices, float x, float y, ProgressBar bar, String label, float progress, int color) {
        matrices.pushMatrix();
        matrices.translate(x, y, 0);

        Text.empty().withStyle(Style.EMPTY.outlined(true).guiStyle(HUD_STYLE))
                .append(label).withStyle(Style.EMPTY.color(color))
                .append(" ")
                .append((int) (progress * 100) + "%")
                .render(VertexConsumer.MAIN, matrices, 0, -1, Alignment.BOTTOM_LEFT);

        bar.setProgress(progress);
        bar.render(matrices, Client.getInstance().window.mouseX, Client.getInstance().window.mouseY, 0);

        matrices.popMatrix();
    }

    public void setFade(String reason) {
        this.reason = reason;
        this.fadeTarget = 1f;
    }

    public boolean hasFade() {
        return fadeTarget > 0f;
    }
}
