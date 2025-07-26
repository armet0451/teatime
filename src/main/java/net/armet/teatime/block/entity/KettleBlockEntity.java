package net.armet.teatime.block.entity;

import net.armet.teatime.block.custom.KettleBlock;
import net.armet.teatime.recipe.KettleRecipe;
import net.armet.teatime.recipe.KettleRecipeInput;
import net.armet.teatime.recipe.ModRecipes;
import net.armet.teatime.screen.custom.KettleMenu;
import net.armet.teatime.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

import static net.armet.teatime.block.custom.KettleBlock.FACING;
import static net.armet.teatime.block.custom.KettleBlock.LIT;

public class KettleBlockEntity extends BlockEntity implements MenuProvider {

    public final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if(!level.isClientSide()) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
        }
    };


    private static final int BASE_SLOT = 2;
    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 1;

    protected final ContainerData data;
    private int progress = 0;
    private int maxProgress = 72;

    public KettleBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.KETTLE_BE.get(), pos, blockState);
        data = new ContainerData() {
            @Override
            public int get(int i) {
                return switch (i) {
                    case 0 -> KettleBlockEntity.this.progress;
                    case 1 -> KettleBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int i, int value) {
                switch (i) {
                    case 0: KettleBlockEntity.this.progress = value;
                    case 1: KettleBlockEntity.this.maxProgress = value;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.teatime.kettle");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return new KettleMenu(i, inventory, this, this.data);
    }

    public void drops() {
        SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
        for (int i = 0; i < itemHandler.getSlots(); i++) {
            inventory.setItem(i, itemHandler.getStackInSlot(i));
        }

        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    @Override
    protected void saveAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        pTag.put("inventory", itemHandler.serializeNBT(pRegistries));
        pTag.putInt("kettle.progress", progress);
        pTag.putInt("kettle.max_progress", maxProgress);

        super.saveAdditional(pTag, pRegistries);
    }

    @Override
    protected void loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);

        itemHandler.deserializeNBT(pRegistries, pTag.getCompound("inventory"));
        progress = pTag.getInt("kettle.progress");
        maxProgress = pTag.getInt("kettle.max_progress");
    }

    public void tick(Level level, BlockPos blockPos, BlockState blockState) {
        boolean currentlyLit = blockState.getValue(KettleBlock.LIT);
        Direction facing = blockState.getValue(FACING);


        BlockPos belowPos = blockPos.below();
        BlockState belowState = level.getBlockState(belowPos);
        int speedMultiplier = 2;

        if (belowState.is(Blocks.FURNACE) || belowState.is(Blocks.BLAST_FURNACE) || belowState.is(Blocks.SMOKER)) {
            if (belowState.getValue(FurnaceBlock.LIT)){speedMultiplier += 2;};
        }

        if (belowState.is(Blocks.CAMPFIRE) || belowState.is(Blocks.SOUL_CAMPFIRE)) {
            if (belowState.getValue(CampfireBlock.LIT)){speedMultiplier += 1;};
        }

        if (belowState.is(Blocks.FIRE) || belowState.is(Blocks.SOUL_FIRE)) {
            speedMultiplier += 1;
        }



        if(hasRecipe()) {
            for (int i = 0; i < speedMultiplier; i++) {
                increaseCraftingProgress();
            }
            setChanged(level, blockPos, blockState);


            if (!currentlyLit) {
                level.setBlock(blockPos, blockState.setValue(LIT, true).setValue(FACING, facing), 3);
            }

            if(hasCraftingFinished()) {
                craftItem();
                resetProgress();
                level.playSound(null, blockPos, ModSounds.KETTLE_WHISTLE.get(), SoundSource.BLOCKS);


            }
        } else {
            resetProgress();
            if (currentlyLit) {
                level.setBlock(blockPos, blockState.setValue(LIT, false).setValue(FACING, facing), 3);
            }
        }
    }

    private void craftItem() {
        Optional<RecipeHolder<KettleRecipe>> recipe = getCurrentRecipe();
        ItemStack output = recipe.get().value().output();

        itemHandler.extractItem(INPUT_SLOT, 1, false);
        itemHandler.extractItem(BASE_SLOT, 1, false);

        int currentCount = itemHandler.getStackInSlot(OUTPUT_SLOT).getCount();
        ItemStack newStack = output.copy();
        newStack.setCount(currentCount+1);
        itemHandler.setStackInSlot(OUTPUT_SLOT, newStack);

    }






    private void resetProgress() {
        progress = 0;
        maxProgress = 1500;
    }

    private boolean hasCraftingFinished() {
        return this.progress >= this.maxProgress;
    }

    private void increaseCraftingProgress() {
        progress++;
    }

    private boolean hasRecipe() {
        Optional<RecipeHolder<KettleRecipe>> recipe = getCurrentRecipe();
        if(recipe.isEmpty()) {
            return false;
        }

        ItemStack output = recipe.get().value().output();
        return canInsertAmountIntoOutputSlot(output.getCount()) && canInsertItemIntoOutputSlot(output);
    }

    private Optional<RecipeHolder<KettleRecipe>> getCurrentRecipe() {
        return this.level.getRecipeManager()
                .getRecipeFor(ModRecipes.KETTLE_TYPE.get(), new KettleRecipeInput(itemHandler.getStackInSlot(INPUT_SLOT), itemHandler.getStackInSlot(BASE_SLOT)), level);
    }

    private boolean canInsertItemIntoOutputSlot(ItemStack output) {
        return itemHandler.getStackInSlot(OUTPUT_SLOT).isEmpty() ||
                itemHandler.getStackInSlot(OUTPUT_SLOT).getItem() == output.getItem();
    }

    private boolean canInsertAmountIntoOutputSlot(int count) {
        int maxCount = itemHandler.getStackInSlot(OUTPUT_SLOT).isEmpty() ? 64 : itemHandler.getStackInSlot(OUTPUT_SLOT).getMaxStackSize();
        int currentCount = itemHandler.getStackInSlot(OUTPUT_SLOT).getCount();

        return maxCount >= currentCount + count;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        return saveWithoutMetadata(pRegistries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public void clientTick(Level level1, BlockPos blockPos, BlockState blockState) {

        if (blockState.getValue(LIT)) {
            double x = blockPos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4;
            double y = blockPos.getY() + 1.0;
            double z = blockPos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4;

            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.01, 0.0);
           // level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.02, 0.0);
        }


    }
}
