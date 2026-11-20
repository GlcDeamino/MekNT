package mc.mod.meknt.entity;

import javax.annotation.Nullable;

import mc.mod.meknt.event.NuclearExplosion;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;

public class PrimedNuke extends Entity implements TraceableEntity {
    @SuppressWarnings("null")
    private static final EntityDataAccessor<Integer> DATA_FUSE_ID = SynchedEntityData.defineId(PrimedNuke.class, EntityDataSerializers.INT);
    @SuppressWarnings("null")
    private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(PrimedNuke.class, EntityDataSerializers.BLOCK_STATE);
    public static final String TAG_FUSE = "fuse";
    @Nullable
    private LivingEntity owner;
    @SuppressWarnings("unused")
    private boolean usedPortal;

    public PrimedNuke(EntityType<? extends PrimedNuke> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public PrimedNuke(Level level, double x, double y, double z, @Nullable LivingEntity owner) {
        this(MekNTEntity.NUKE.get(), level);
        this.setPos(x, y, z);
        double d0 = level.random.nextDouble() * (float) (Math.PI * 2);
        this.setDeltaMovement(-Math.sin(d0) * 0.02, 0.2F, -Math.cos(d0) * 0.02);
        this.setFuse(80);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.owner = owner;
    }

    @SuppressWarnings("null")
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_FUSE_ID, 80);
        builder.define(DATA_BLOCK_STATE_ID, MekNTBlock.NUKE.defaultState());
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @SuppressWarnings("null")
    @Override
    public void tick() {
        this.handlePortal();
        this.applyGravity();
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
        }

        int i = this.getFuse() - 1;
        this.setFuse(i);
        if (i <= 0) {
            this.discard();
            if (!this.level().isClientSide) {
                this.explode();
            }
        } else {
            this.updateInWaterStateAndDoFluidPushing();
            if (this.level().isClientSide) {
                this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 0.0, 0.0, 0.0);
            }
        }
    }

    protected void explode() {
        NuclearExplosion explode = new NuclearExplosion(this.level(), this.getX(), this.getY(), this.getZ(), 50);
        explode.detonate();
    }

    @SuppressWarnings("null")
    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putShort("fuse", (short)this.getFuse());
        tag.put("block_state", NbtUtils.writeBlockState(this.getBlockState()));
    }

    @SuppressWarnings("null")
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setFuse(tag.getShort("fuse"));
        if (tag.contains("block_state", 10)) {
            this.setBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), tag.getCompound("block_state")));
        }
    }

    @Nullable
    public LivingEntity getOwner() {
        return this.owner;
    }

    @SuppressWarnings("null")
    @Override
    public void restoreFrom(Entity e) {
        super.restoreFrom(e);
        if (e instanceof PrimedNuke primednuke) {
            this.owner = primednuke.owner;
        }
    }

    @SuppressWarnings("null")
    public void setFuse(int val) {
        this.entityData.set(DATA_FUSE_ID, val);
    }

    @SuppressWarnings("null")
    public int getFuse() {
        return this.entityData.get(DATA_FUSE_ID);
    }

    @SuppressWarnings("null")
    public void setBlockState(BlockState bs) {
        this.entityData.set(DATA_BLOCK_STATE_ID, bs);
    }

    @SuppressWarnings("null")
    public BlockState getBlockState() {
        return this.entityData.get(DATA_BLOCK_STATE_ID);
    }

    private void setUsedPortal(boolean val) {
        this.usedPortal = val;
    }

    @Nullable
    @Override
    public Entity changeDimension(@SuppressWarnings("null") DimensionTransition trans) {
        @SuppressWarnings("null")
        Entity entity = super.changeDimension(trans);
        if (entity instanceof PrimedNuke primednuke) {
            primednuke.setUsedPortal(true);
        }

        return entity;
    }
}
