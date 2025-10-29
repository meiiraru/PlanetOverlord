package overlord;

import cinnamon.events.Await;
import cinnamon.gui.Toast;
import cinnamon.registry.SkyBoxRegistry;
import cinnamon.render.Camera;
import cinnamon.render.MatrixStack;
import cinnamon.render.WorldRenderer;
import cinnamon.render.shader.PostProcess;
import cinnamon.sound.SoundCategory;
import cinnamon.utils.Resource;
import cinnamon.world.entity.Entity;
import cinnamon.world.particle.Particle;
import cinnamon.world.particle.StarParticle;
import cinnamon.world.world.WorldClient;
import org.joml.Vector3f;

public class World extends WorldClient {

    @Override
    protected void tempLoad() {
        Toast.clear(Toast.ToastType.WORLD);

        genPlanets();

        playSound(new Resource("overlord", "loop.ogg"), SoundCategory.AMBIENT, new Vector3f(0, 0, 0)).maxDistance(20000).loop(true);

        sky.setSkyBox(SkyBoxRegistry.SPACE.resource);

        WorldRenderer.renderDistance = 10000;
        WorldRenderer.entityRenderDistance = 10000;
        sky.fogStart = 9900f;
        sky.fogEnd = 10000f;
        sky.fogColor = 0xFF294243;

        bottomOfTheWorld = -2000000;
        //Camera.FAR_PLANE = 100000;

        hud = new ShipHud();
        hud.init();

        pauseScreen = () -> new RetryScreen(true);
        deathScreen = () -> null;
    }

    protected void genPlanets() {
        for (int i = 0; i < 10; i++) {
            Planet p = new Planet(PlanetType.get(String.valueOf((i % 5) + 1)), 50f + (float) (Math.random() * 150f));

            do {
                p.setPos((float) ((Math.random() - 0.5f) * 1000f),
                         (float) ((Math.random() - 0.5f) * 1000f),
                         (float) ((Math.random() - 0.5f) * 1000f));
            } while (p.getPos().distance(player.getPos()) < 200f);

            addEntity(p);
        }
    }

    @Override
    public void tick() {
        super.tick();

        for (int i = 0; i < 2; i++) {
            Particle p = new StarParticle(300, 0xFFFFFFFF);
            Vector3f pos = client.camera.getPos();
            p.setPos(pos.x + (float) ((Math.random() - 0.5f) * 100),
                    pos.y + (float) ((Math.random() - 0.5f) * 100),
                    pos.z + (float) ((Math.random() - 0.5f) * 100));
            p.setEmissive(true);
            p.setMotion(0, 0, 0);
            addParticle(p);
        }
    }

    @Override
    public void render(MatrixStack matrices, float delta) {
        super.render(matrices, delta);
        if (player.isSprinting() && ((Ship) player).getFuelProgress() > 0f)
            PostProcess.apply(PostProcess.SPEED_LINES);
    }

    @Override
    protected void updateSky(float worldTime) {
        super.updateSky(6000);
    }

    @Override
    protected void updateCamera(Entity camEntity, int cameraMode, float delta) {
        this.cameraMode = 1;
        client.camera.setEntity(camEntity);
        Vector3f pos = camEntity.getPos(delta);
        client.camera.setPos(pos.x, pos.y, pos.z);
        client.camera.setRot(((Ship) camEntity).getRotation(delta));
        client.camera.move(0, 0.5f, 1f);
        client.camera.updateFrustum();
    }

    @Override
    public void respawn(boolean init) {
        player = new Ship(0.1f);
        player.getAbilities().canFly(true).canBuild(false).noclip(false);
        this.addEntity(player);
    }

    public void fade(String reason) {
        if (((ShipHud) hud).hasFade())
            return;

        ((ShipHud) hud).setFade(reason);
        new Await(60, () -> client.setScreen(new RetryScreen(false)));
    }
}
