package overlord;

import cinnamon.math.Maths;
import cinnamon.math.Rotation;
import cinnamon.math.collision.shape.Sphere;
import cinnamon.model.ModelManager;
import cinnamon.render.Camera;
import cinnamon.render.MatrixStack;
import cinnamon.render.model.ModelRenderer;
import cinnamon.sound.SoundCategory;
import cinnamon.utils.Resource;
import cinnamon.world.entity.living.LocalPlayer;
import cinnamon.world.world.WorldClient;
import org.joml.Math;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class Ship extends LocalPlayer {

    protected float maxTurn = 10f;
    protected float maxThrust = 2f;

    protected final ModelRenderer ship;
    protected Quaternionf oRotation = new Quaternionf(), rotation = new Quaternionf();
    protected float scale;

    protected float fuel = 1000f;
    protected int ammo = 1000;
    protected int credits = 0;

    public Ship(float scale) {
        super("player");
        this.scale = scale;
        ship = ModelManager.getRenderer(new Resource("overlord", "ship/ship.obj"));
        updateMovementFlags(false, false, true);
    }

    @Override
    public void preTick() {
        super.preTick();
        this.oRotation.set(rotation);
    }

    @Override
    protected void applyImpulse() {
        Vector3f impulse = new Vector3f(this.impulse);
        impulse.mul(getMoveSpeed());
        impulse.rotate(rotation);

        motion.add(impulse);
        this.impulse.mul(0.99f);
    }

    @Override
    protected void renderModel(Camera camera, MatrixStack matrices, float delta) {
        ship.render(matrices);
    }

    @Override
    protected void applyModelPose(Camera camera, MatrixStack matrices, float delta) {
        matrices.rotate(getRotation(delta));
        matrices.scale(scale);
    }

    @Override
    public void updateMovementFlags(boolean sneaking, boolean sprinting, boolean flying) {
        super.updateMovementFlags(false, sprinting, true);
    }

    @Override
    protected float clampPitch(float pitch) {
        return pitch;
    }

    @Override
    public void rotate(float pitch, float yaw, float roll) {
        pitch = Maths.clamp(pitch, -maxTurn, maxTurn);
        yaw = Maths.clamp(yaw, -maxTurn, maxTurn);

        super.rotate(pitch, yaw, roll);
        rotation.mul(Rotation.X.rotationDeg(-pitch));
        rotation.mul(Rotation.Y.rotationDeg(-yaw));
    }

    @Override
    public void impulse(float left, float up, float forwards) {
        if (fuel <= 0f) {
            forwards = 0f;
            ((World) getWorld()).fade("You ran out of fuel");
        }

        float l = Math.signum(left);
        rotation.mul(Rotation.Z.rotationDeg(-l * maxTurn * 0.25f));

        impulse.add(0, 0, -forwards * 0.1f);
        impulse.z = Maths.clamp(impulse.z, -maxThrust, 0f);

        fuel = Math.max(fuel - Math.abs(forwards) * (isSprinting() ? 1f : 0.2f), 0f);
    }

    public Quaternionf getRotation(float delta) {
        return oRotation.slerp(rotation, delta, new Quaternionf());
    }

    @Override
    public void calculateBounds() {
        aabb.set(getTransform().getPos()).inflate(scale * 1.5f);
    }

    @Override
    public boolean attackAction() {
        if (lastMouseTime > 0 || ammo <= 0 || isDead())
            return false;

        Laser l = new Laser(getUUID());

        Vector3f look = new Vector3f(0, 0, -1).rotate(rotation);
        l.rotateTo(Maths.dirToQuat(look));

        Vector3f pos = new Vector3f(getTransform().getPos());
        l.setPos(pos.add(look.mul(scale * 2)));

        getWorld().addEntity(l);
        lastMouseTime = 1;

        ammo -= 2;

        ((WorldClient) getWorld()).playSound(new Resource("overlord", "laser.ogg"), SoundCategory.ENTITY, getTransform().getPos()).pitch(Maths.range(0.5f, 1.5f));

        return true;
    }

    @Override
    protected void spawnDeathParticles() {
        getWorld().explode(new Sphere(getTransform().getPos(), scale), 20, this, true);
        ExplosionParticle particle = new ExplosionParticle(scale * 4f);
        particle.setPos(getTransform().getPos());
        ((WorldClient) getWorld()).addParticle(particle);
        ((WorldClient) getWorld()).playSound(new Resource("overlord", "explosion.ogg"), SoundCategory.ENTITY, getTransform().getPos());
    }

    @Override
    protected float getFlyingSprintMultiplier() {
        return 5f;
    }

    public float getAmmoProgress() {
        return ammo / 1000f;
    }

    public void giveAmmo(int ammo) {
        this.ammo = Math.min(this.ammo + ammo, 1000);
    }

    public float getFuelProgress() {
        return fuel / 1000f;
    }

    public void giveFuel(float fuel) {
        this.fuel = Math.min(this.fuel + fuel, 1000f);
    }

    public int getCredits() {
        return credits;
    }

    public void giveCredits(int amount) {
        credits += amount;
        ((WorldClient) getWorld()).playSound(new Resource("overlord", "money.ogg"), SoundCategory.ENTITY, getTransform().getPos()).maxDistance(128f);
    }
}
