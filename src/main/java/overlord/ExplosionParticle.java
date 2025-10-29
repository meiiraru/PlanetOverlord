package overlord;

import cinnamon.registry.ParticlesRegistry;
import cinnamon.render.WorldRenderer;
import cinnamon.utils.Resource;
import cinnamon.world.particle.SpriteParticle;

public class ExplosionParticle extends SpriteParticle {

    public ExplosionParticle(float scale) {
        super(new Resource("overlord", "explode.png"), 20, 0xFFFFFFFF);
        this.scale = scale;
        this.emissive = true;
    }

    @Override
    protected int getRenderDistance() {
        return WorldRenderer.entityRenderDistance * WorldRenderer.entityRenderDistance;
    }

    @Override
    public ParticlesRegistry getType() {
        return null;
    }

    @Override
    public int getFrameCount() {
        return 17;
    }
}
