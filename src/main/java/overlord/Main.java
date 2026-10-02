package overlord;

import cinnamon.Cinnamon;
import cinnamon.Client;
import cinnamon.gui.Screen;
import cinnamon.render.shader.Shaders;

public class Main {

    public static void main(String[] args) {
        Client.mainScreen = Launch::new;
        new Cinnamon(args).run();
    }

    private static class Launch extends Screen {
        @Override
        public void init() {
            Shaders.MAIN.getShader().use();
            Client.getInstance().queueTick(() -> new World().init());
        }
    }
}
