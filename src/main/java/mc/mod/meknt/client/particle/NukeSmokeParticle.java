package mc.mod.meknt.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class NukeSmokeParticle extends TextureSheetParticle {

    protected NukeSmokeParticle(ClientLevel level, double x, double y, double z,
                                double xd, double yd, double zd, float scale) {
        super(level, x, y, z, xd, yd, zd);
        this.quadSize = scale;
        this.lifetime = 60 + level.random.nextInt(40);
        this.hasPhysics = false;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        this.xd *= 0.98;
        this.yd *= 0.96;
        this.zd *= 0.98;

        this.x += this.xd;
        this.y += this.yd;
        this.z += this.zd;

        float life = 1f - (float) this.age / this.lifetime;
        this.alpha = life < 0.3f ? life / 0.3f : 1f;
    }

    public static class Provider implements ParticleProvider<net.minecraft.core.particles.SimpleParticleType> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @SuppressWarnings("null")
        @Override
        public Particle createParticle(net.minecraft.core.particles.SimpleParticleType type,
                                       ClientLevel level, double x, double y, double z,
                                       double xd, double yd, double zd) {
            NukeSmokeParticle p = new NukeSmokeParticle(level, x, y, z, xd, yd, zd, 1.6f);
            p.pickSprite(this.sprites);
            return p;
        }
    }
}