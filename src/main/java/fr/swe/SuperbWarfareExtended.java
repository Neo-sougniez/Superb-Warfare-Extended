package fr.swe;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import net.minecraft.world.entity.*;
@Mod("swe")
public final class SuperbWarfareExtended {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,"swe");
    public static final RegistryObject<EntityType<TruckEntity>> TRUCK = ENTITIES.register("transport_truck",
        () -> EntityType.Builder.<TruckEntity>of(TruckEntity::new,MobCategory.MISC).sized(1.8f,1.8f).clientTrackingRange(10).build("swe:transport_truck"));
    public SuperbWarfareExtended() { ENTITIES.register(FMLJavaModLoadingContext.get().getModEventBus()); }
}
