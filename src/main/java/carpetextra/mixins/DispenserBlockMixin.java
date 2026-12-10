package carpetextra.mixins;

import carpetextra.CarpetExtraSettings;
import carpetextra.utils.PlaceBlockDispenserBehavior;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.DispenserBehaviorLists;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin
{
    // this is old code to keep dispenserPlacesBlocks working as is
    // new behaviors should go in CarpetExtraDispenserBehaviors class
    @Inject(method = "getBehaviorsForItem", at = @At("RETURN"), cancellable = true)
    private void getBehaviorsForItem(ServerWorld world, ItemStack stack, CallbackInfoReturnable<List<DispenserBehavior>> cir)
    {
        if (!CarpetExtraSettings.dispenserPlacesBlocks
                || !(stack.getItem() instanceof BlockItem blockItem)
                || !stack.isItemEnabled(world.getEnabledFeatures())
                || !PlaceBlockDispenserBehavior.canPlace(blockItem.getBlock()))
        {
            return;
        }

        // only items without a specific vanilla (or datapack) behavior, i.e. the ones that would just be dropped
        RegistryEntry<List<DispenserBehavior>> behaviors = stack.get(DataComponentTypes.DISPENSE_BEHAVIOR);
        if (behaviors == null || !behaviors.matchesKey(DispenserBehaviorLists.DEFAULT))
        {
            return;
        }

        // keep the other default behaviors, but place the block instead of dropping the item
        cir.setReturnValue(cir.getReturnValue().stream()
                .map(behavior -> behavior instanceof ItemDispenserBehavior ? (DispenserBehavior) PlaceBlockDispenserBehavior.getInstance() : behavior)
                .toList());
    }
}
