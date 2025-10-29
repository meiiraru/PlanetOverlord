package overlord;

import cinnamon.registry.EntityRegistry;
import cinnamon.utils.Maths;
import cinnamon.utils.Resource;
import cinnamon.world.entity.projectile.Projectile;
import org.joml.Vector3f;

import java.util.UUID;

public class Laser extends Projectile {

    public Laser(UUID owner) {
        super(UUID.randomUUID(), new Resource("overlord", "laser/laser.obj"), 0, 100, 10, 0f, owner);
    }

    @Override
    public void tick() {
        super.tick();

        Vector3f vec = new Vector3f(motion);
        if (vec.lengthSquared() > 0f)
            vec.normalize();

        this.rotateTo(Maths.dirToRot(vec));
    }

    @Override
    public EntityRegistry getType() {
        return EntityRegistry.UNKNOWN;
    }

    @Override
    protected void motionFallout() {}

    @Override
    protected void applyForces() {}
}
