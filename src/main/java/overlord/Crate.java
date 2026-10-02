package overlord;

import cinnamon.registry.EntityRegistry;
import cinnamon.registry.MaterialRegistry;
import cinnamon.render.Camera;
import cinnamon.render.MatrixStack;
import cinnamon.utils.Resource;
import cinnamon.world.entity.PhysEntity;
import cinnamon.world.entity.collectable.Collectable;

import java.util.UUID;

public class Crate extends Collectable {

    private final int effect;

    public Crate() {
        super(UUID.randomUUID(), new Resource("models/terrain/box/box.obj"));
        this.effect = (int) (Math.random() * 4);
    }

    @Override
    protected boolean onPickUp(PhysEntity entity) {
        if (!(entity instanceof Ship ship))
            return false;

        switch (effect) {
            case 0 -> ship.heal(50);
            case 1 -> ship.giveAmmo(50);
            case 2 -> ship.giveFuel(100);
            case 3 -> ship.giveCredits(200);
        }

        return true;
    }

    @Override
    protected void applyForces() {
        //super.applyForces();
    }

    @Override
    protected void renderModel(Camera camera, MatrixStack matrices, float delta) {
        if (model != null)
            model.render(matrices, MaterialRegistry.CRATE.material);
    }

    @Override
    public EntityRegistry getType() {
        return EntityRegistry.UNKNOWN;
    }

    @Override
    public boolean shouldRenderOutline() {
        return true;
    }

    @Override
    public int getOutlineColor() {
        return switch (effect) {
            case 0 -> 0xFFFF0000; //Health - Red
            case 1 -> 0xFF0000FF; //Ammo   - Blue
            case 2 -> 0xFFFFFF00; //Fuel   - Yellow
            case 3 -> 0xFF00FF00; //Money  - Green
            default -> 0xFFFFFFFF;
        };
    }
}
