package fr.swe;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.item.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.network.chat.Component;
import com.atsuishio.superbwarfare.entity.vehicle.TruckEntity;

@Mod("swe")
public final class SuperbWarfareExtended {
    public SuperbWarfareExtended() { MinecraftForge.EVENT_BUS.register(this); }

    @SubscribeEvent
    public void interact(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof TruckEntity truck)) return;
        var player = event.getEntity();
        var stack = event.getItemStack();
        boolean coal = stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
        boolean lava = stack.is(Items.LAVA_BUCKET);
        boolean repair = stack.is(Items.IRON_INGOT);
        if (!coal && !lava && !repair) return;
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        event.setCanceled(true);
        if (player.level().isClientSide) return;
        if (repair) {
            if (truck.getHealth() >= truck.getMaxHealth()) return;
            truck.setHealth(Math.min(truck.getMaxHealth(), truck.getHealth()+30));
        } else {
            if (truck.getEnergy() >= truck.getMaxEnergy()) return;
            truck.setEnergy((int)Math.min((long)truck.getMaxEnergy(), (long)truck.getEnergy()+(lava?1200000:160000)));
        }
        if (!player.getAbilities().instabuild) {
            if (lava) player.setItemInHand(event.getHand(),new ItemStack(Items.BUCKET));
            else stack.shrink(1);
        }
        player.displayClientMessage(Component.literal("Energie : "+truck.getEnergy()+" / "+truck.getMaxEnergy()+" | Etat : "+(int)truck.getHealth()+" / "+(int)truck.getMaxHealth()),true);
    }

    @SubscribeEvent
    public void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        var player = event.player;
        if (!(player.getVehicle() instanceof TruckEntity truck) || truck.getFirstPassenger()!=player) return;
        if (player.getAbilities().instabuild && truck.getEnergy()<truck.getMaxEnergy()/2) truck.setEnergy(truck.getMaxEnergy());
        if (player.tickCount % 10 == 0) player.displayClientMessage(Component.literal(
            String.format(java.util.Locale.ROOT,"%.1f km/h | Energie %d%% | Etat %d%%",
                truck.getDeltaMovement().horizontalDistance()*72,
                100L*truck.getEnergy()/Math.max(1,truck.getMaxEnergy()),
                (int)(100*truck.getHealth()/Math.max(1,truck.getMaxHealth())))),true);
    }
}
