package overlord;

import cinnamon.gui.Screen;
import cinnamon.gui.widgets.types.Button;
import cinnamon.render.MatrixStack;
import cinnamon.text.Text;

public class RetryScreen extends Screen {

    private final boolean pause;

    public RetryScreen(boolean pause) {
        //super();
        this.pause = pause;
    }

    @Override
    public void init() {
        super.init();

        if (pause) {
            this.addWidget(new Button((width - 180) / 2, height / 2 + 8, 180, 20, Text.of("resume"), button -> close()) {
                @Override
                protected void renderBackground(MatrixStack matrices, int mouseX, int mouseY, float delta) {
                    //super.renderBackground(matrices, mouseX, mouseY, delta);
                }
            });
        } else {
            this.addWidget(new Button((width - 180) / 2, height / 2 + 8, 180, 20, Text.of("respawn"), button -> new World().init()) {
                @Override
                protected void renderBackground(MatrixStack matrices, int mouseX, int mouseY, float delta) {
                    //super.renderBackground(matrices, mouseX, mouseY, delta);
                }
            });
        }

        this.addWidget(new Button((width - 180) / 2, height / 2 + 8 + 20 + 8, 180, 20, Text.of("exit"), button -> client.window.exit()) {
            @Override
            protected void renderBackground(MatrixStack matrices, int mouseX, int mouseY, float delta) {
                //super.renderBackground(matrices, mouseX, mouseY, delta);
            }
        });
    }

    @Override
    protected void renderBackground(MatrixStack matrices, float delta, int color1, int color2, float size) {
        //super.renderBackground(matrices, delta, color1, color2, size);
    }

    @Override
    public void close() {
        super.close();
        if (pause && client.world != null)
            client.world.setPaused(false);
    }
}
