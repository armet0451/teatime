package net.armet.teatime.block.entity;

import net.armet.teatime.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, net.armet.teatime.Teatime.MOD_ID);

    public static final Supplier<BlockEntityType<KettleBlockEntity>> KETTLE_BE =
            BLOCK_ENTITIES.register("kettle_be", () -> BlockEntityType.Builder.of(
                    KettleBlockEntity::new, ModBlocks.KETTLE.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
