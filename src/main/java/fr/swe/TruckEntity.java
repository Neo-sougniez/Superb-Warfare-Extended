package fr.swe;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;

public class TruckEntity extends Entity {
    private final SimpleContainer cargo = new SimpleContainer(27);
    private int fuel;
    public TruckEntity(EntityType<?> type, Level level) { super(type, level); }
    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        fuel = Math.max(0, tag.getInt("Fuel"));
        cargo.fromTag(tag.getList("Cargo", 10));
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Fuel", fuel);
        tag.put("Cargo", cargo.createTag());
    }
    @Override protected boolean canAddPassenger(Entity passenger) { return getPassengers().size() < 2; }
    @Override public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity living ? living : null;
    }
    @Override public boolean isControlledByLocalInstance() { return !level().isClientSide; }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean isPushable() { return true; }
    @Override public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.COAL) || stack.is(Items.LAVA_BUCKET)) {
            if (!level().isClientSide && fuel < 24000) {
                fuel = Math.min(24000, fuel + (stack.is(Items.COAL) ? 1600 : 12000));
                player.displayClientMessage(Component.literal("Carburant : " + fuel + " / 24000"), true);
                if (!player.getAbilities().instabuild) {
                    if (stack.is(Items.LAVA_BUCKET)) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                    else stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isShiftKeyDown()) {
            if (!level().isClientSide) player.openMenu(new SimpleMenuProvider(
                (id, inventory, p) -> ChestMenu.threeRows(id, inventory, cargo),
                Component.translatable("entity.swe.transport_truck")));
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide) player.startRiding(this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        Vec3 v = getDeltaMovement();
        double x = 0, z = 0;
        if (getFirstPassenger() instanceof Player p && (fuel > 0 || p.getAbilities().instabuild)) {
            setYRot(p.getYRot());
            double forward = p.zza * 0.24;
            double angle = Math.toRadians(getYRot());
            x = -Math.sin(angle) * forward;
            z = Math.cos(angle) * forward;
            if (Math.abs(forward) > 0.01 && !p.getAbilities().instabuild) fuel--;
        }
        setDeltaMovement(x, Math.max(-1.5, v.y - 0.08), z);
        move(MoverType.SELF, getDeltaMovement());
        if (onGround()) setDeltaMovement(x, 0, z);
    }
}
