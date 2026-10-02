package overlord;

import cinnamon.math.Maths;
import cinnamon.math.collision.Hit;
import cinnamon.math.collision.shape.Sphere;
import cinnamon.model.GeometryHelper;
import cinnamon.model.material.Material;
import cinnamon.registry.EntityRegistry;
import cinnamon.render.Camera;
import cinnamon.render.MatrixStack;
import cinnamon.render.batch.VertexConsumer;
import cinnamon.sound.SoundCategory;
import cinnamon.utils.Resource;
import cinnamon.world.entity.DamageType;
import cinnamon.world.entity.PhysEntity;
import cinnamon.world.world.WorldClient;
import org.joml.Vector3f;

import java.util.UUID;

import static org.lwjgl.opengl.GL11.GL_CULL_FACE;
import static org.lwjgl.opengl.GL11.glDisable;
import static org.lwjgl.opengl.GL11.glEnable;

public class Planet extends PhysEntity {

    private final Sphere sphere = new Sphere();

    protected final Material material;
    protected float scale;

    protected int hp = 1_000;

    public Planet(Material material, float scale) {
        super(UUID.randomUUID(), new Resource("overlord", "planet/planet.obj"));
        this.material = material;
        this.scale = scale;
        getTransform().setScale(scale);
    }

    @Override
    public void tick() {
        super.tick();
        rotate(0f, 0.2f, 0f);

        if (hp <= 0)
            explode();
    }

    @Override
    protected void tickPhysics() {
        tickEntityCollisions(getAABB(), new Vector3f());
    }

    protected void renderModel(Camera camera, MatrixStack matrices, float delta) {
        if (model != null) {
            glDisable(GL_CULL_FACE);
            model.render(matrices, material);
            glEnable(GL_CULL_FACE);
        }
    }

    @Override
    public void renderDebugHitbox(MatrixStack matrices, float delta) {
        super.renderDebugHitbox(matrices, delta);
        Vector3f pos = sphere.getCenter();
        float radius = sphere.getRadius() + 0.01f;
        VertexConsumer.LINES.consume(GeometryHelper.sphere(matrices, pos.x, pos.y, pos.z, radius, 24, 0xFF00FF00));
    }

    @Override
    public void calculateBounds() {
        super.calculateBounds();
        sphere.setInside(aabb);
    }

    @Override
    public boolean shouldRenderText(Camera camera) {
        return false;
    }

    @Override
    public EntityRegistry getType() {
        return EntityRegistry.UNKNOWN;
    }

    @Override
    protected void collideEntity(PhysEntity entity, Hit result, Vector3f toMove) {
        if (entity instanceof Ship s && s.getAABB().collide(sphere) != null) {
            s.damage(this, DamageType.EXPLOSION, 7, false);
            if (s.getHealth() <= 0) {
                ((World) getWorld()).fade("You crashed into a planet");
            }
        }
    }

    public Sphere getSphereBounds() {
        return sphere;
    }

    public void damage(int amount) {
        hp -= amount;
    }

    protected void explode() {
        ExplosionParticle particle = new ExplosionParticle(scale * 4f);
        particle.setPos(sphere.getCenter());
        ((WorldClient) getWorld()).addParticle(particle);

        for (int i = 0; i < 10; i++) {
            Crate crate = new Crate();
            crate.setPos(sphere.getCenter());
            getWorld().addEntity(crate);

            Vector3f dir = Maths.randomDir();
            crate.setMotion(dir.mul((float) (Math.random() * 2f)));
        }

        ((Ship) ((WorldClient) getWorld()).playerEntity).giveCredits(1000);

        Vector3f pos = ((WorldClient) getWorld()).playerEntity.getTransform().getPos();
        ((WorldClient) getWorld()).playSound(new Resource("overlord", "explosion.ogg"), SoundCategory.ENTITY, pos).maxDistance(128f);

        remove();
    }
}
