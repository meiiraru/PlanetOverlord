package overlord;

import cinnamon.model.material.Material;
import cinnamon.registry.EntityRegistry;
import cinnamon.render.Camera;
import cinnamon.render.MatrixStack;
import cinnamon.sound.SoundCategory;
import cinnamon.utils.Maths;
import cinnamon.utils.Resource;
import cinnamon.world.DamageType;
import cinnamon.world.collisions.CollisionResult;
import cinnamon.world.entity.Entity;
import cinnamon.world.entity.PhysEntity;
import cinnamon.world.world.WorldClient;
import org.joml.Vector3f;

import java.util.UUID;

public class Planet extends PhysEntity {

    protected final Material material;
    protected float scale;

    protected int hp = 1_000;

    public Planet(Material material, float scale) {
        super(UUID.randomUUID(), new Resource("overlord", "planet/planet.obj"));
        this.material = material;
        this.scale = scale;
        updateAABB();
    }

    @Override
    public void tick() {
        super.tick();
        rotate(0, 0.2f);

        if (hp <= 0)
            explode();
    }

    @Override
    protected void tickPhysics() {
        tickEntityCollisions(new Vector3f());
    }

    @Override
    protected void renderModel(Camera camera, MatrixStack matrices, float delta) {
        if (model != null)
            model.render(matrices, material);
    }

    @Override
    protected void applyModelPose(MatrixStack matrices, float delta) {
        super.applyModelPose(matrices, delta);
        matrices.scale(scale);
        matrices.translate(0, -0.5f, 0);
    }

    @Override
    protected void updateAABB() {
        super.updateAABB();
        aabb.inflate((scale - 1) * 0.5f);
    }

    @Override
    public boolean shouldRenderText() {
        return false;
    }

    @Override
    public EntityRegistry getType() {
        return EntityRegistry.UNKNOWN;
    }

    @Override
    protected void collide(Entity entity, CollisionResult result, Vector3f toMove) {
        if (entity instanceof Ship s) {
            s.damage(this, DamageType.EXPLOSION, 2147483647, false);
            ((World) getWorld()).fade("You crashed into a planet");
        } else if (!(entity instanceof Planet)) {
            hp -= 1;
        }
    }

    protected void explode() {
        //getWorld().explode(getPos(), scale, 200, this, false);
        ExplosionParticle particle = new ExplosionParticle(scale * 4f);
        particle.setPos(getPos());
        getWorld().addParticle(particle);

        for (int i = 0; i < 10; i++) {
            Crate crate = new Crate();
            crate.setPos(getPos());
            getWorld().addEntity(crate);

            Vector3f dir = Maths.randomDir();
            crate.setMotion(dir.mul((float) (Math.random() * 2f)));
        }

        ((Ship) ((WorldClient) getWorld()).player).giveCredits(1000);

        Vector3f pos = ((WorldClient) getWorld()).player.getPos();
        getWorld().playSound(new Resource("overlord", "explosion.ogg"), SoundCategory.ENTITY, pos).maxDistance(128f);

        remove();
    }
}
