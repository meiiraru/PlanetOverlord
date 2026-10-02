package overlord;

import cinnamon.math.Maths;
import cinnamon.math.collision.Hit;
import cinnamon.registry.EntityRegistry;
import cinnamon.utils.Resource;
import cinnamon.world.entity.PhysEntity;
import cinnamon.world.entity.projectile.Projectile;
import org.joml.Vector3f;

import java.util.UUID;

public class Laser extends Projectile {

    public Laser(UUID owner) {
        super(UUID.randomUUID(), new Resource("overlord", "laser/laser.obj"), 0, 100, 10, 0f, owner);
    }

    @Override
    public void tick() {
        this.impulse(0f, 0f, -1f);

        super.tick();

        Vector3f vec = new Vector3f(motion);
        if (vec.lengthSquared() > 0f)
            vec.normalize();

        this.rotateTo(Maths.dirToQuat(vec));
    }

    @Override
    public EntityRegistry getType() {
        return EntityRegistry.UNKNOWN;
    }

    @Override
    protected void motionFallout() {}

    @Override
    protected void applyForces() {}

    @Override
    protected void collideEntity(PhysEntity entity, Hit result, Vector3f toMove) {
        if (entity instanceof Planet p) {
            Hit hit = this.getAABB().sweep(p.getSphereBounds(), toMove);
            if ((hit != null && hit.tNear() > 0f && hit.tNear() < 1f) || this.getAABB().intersects(p.getSphereBounds())) {
                this.setPos(hit != null ? hit.position() : this.getTransform().getPos().add(toMove));
                this.remove();
                p.damage(15);
            }
        }
    }
}
