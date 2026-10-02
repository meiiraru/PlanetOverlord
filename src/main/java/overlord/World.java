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
import cinnamon.world.Abilities;
import cinnamon.world.entity.Entity;
import cinnamon.world.particle.Particle;
import cinnamon.world.particle.StarParticle;
import cinnamon.world.sky.CubemapSky;
import cinnamon.world.world.WorldClient;
import org.joml.Vector3f;

public class World extends WorldClient {

    @Override
    protected void levelLoad() {
        Toast.clear(Toast.ToastType.WORLD);

        genPlanets();

        playSound(new Resource("overlord", "loop.ogg"), SoundCategory.AMBIENT, new Vector3f(0, 0, 0)).maxDistance(20000).loop(true);

        this.sky = new CubemapSky();
        ((CubemapSky) sky).setSkyBox(SkyBoxRegistry.SPACE.resource);

        WorldRenderer.renderDistance = 10000;
        WorldRenderer.entityRenderDistance = 10000;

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
            } while (p.getTransform().getPos().distance(playerEntity.getTransform().getPos()) < 200f);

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
        WorldRenderer.renderClouds = false;
        super.render(matrices, delta);
        if (((Ship) playerEntity).isSprinting() && ((Ship) playerEntity).getFuelProgress() > 0f)
            PostProcess.apply(PostProcess.SPEED_LINES);
    }

    @Override
    protected void updateSky(Camera camera, float delta) {
        this.setTime(6000);
        super.updateSky(camera, delta);
    }

    @Override
    protected void applySkyLights(float dayMinutes) {
        super.applySkyLights(dayMinutes);
        sky.fogStart = 10000f;
        sky.fogEnd = 10000f;
        sky.fogColor = 0xFF294243;
    }

    @Override
    protected void updateCamera(Camera sourceCamera, Entity camEntity, int cameraMode, float delta) {
        super.updateCamera(sourceCamera, camEntity, 1, delta);
        this.cameraMode = 1;
        Vector3f pos = camEntity.getPos(delta);
        WorldRenderer.camera.setPos(pos.x, pos.y, pos.z);
        WorldRenderer.camera.setRot(((Ship) camEntity).getRotation(delta));
        WorldRenderer.camera.move(0, 0.5f, 1f, true);
        WorldRenderer.camera.updateFrustum();
    }

    @Override
    public void respawn(boolean init) {
        playerEntity = new Ship(0.1f);
        ((Ship) playerEntity).getAbilities()
                .set(Abilities.Ability.CAN_FLY, true)
                .set(Abilities.Ability.CAN_BUILD, false)
                .set(Abilities.Ability.NOCLIP, false);
        this.addEntity(playerEntity);
    }

    public void fade(String reason) {
        if (((ShipHud) hud).hasFade())
            return;

        ((ShipHud) hud).setFade(reason);
        new Await(60, () -> client.setScreen(new RetryScreen(false)));
    }
}
