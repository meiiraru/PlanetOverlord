package overlord;

import cinnamon.Cinnamon;
import cinnamon.Client;
import cinnamon.gui.Screen;

public class Main {

    public static void main(String[] args) {
        Client.mainScreen = Launch::new;
        new Cinnamon(args).run();
    }

    private static class Launch extends Screen {
        @Override
        public void init() {
            Client.getInstance().queueTick(() -> new World().init());
        }
    }
}
