package carpetextra.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;

/**
 * Base class for carpet-extra dispenser behaviors.
 * <p>
 * Since 26.4 vanilla dispenser behaviors return a {@link DispenserBehavior.Result} instead of the
 * old FallibleItemDispenserBehavior success flag. This class keeps the success flag style so the
 * individual behaviors only need to implement {@link #dispenseStack(BlockPointer, ItemStack)}.
 * <p>
 * These behaviors are selected by carpet-extra at runtime and are never serialized, so they are
 * not registered in the dispenser behavior type registry.
 */
public abstract class DispenserBehaviorHelper implements DispenserBehavior {
    private final MapCodec<DispenserBehaviorHelper> codec = MapCodec.unit(this);
    private boolean success = true;

    protected boolean isSuccess() {
        return this.success;
    }

    protected void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Dispenses the stack. Call {@link #setSuccess(boolean)} with {@code false} to signal a failure.
     *
     * @return the stack left in the dispenser slot
     */
    protected abstract ItemStack dispenseStack(BlockPointer pointer, ItemStack stack);

    @Override
    public final DispenserBehavior.Result dispenseSilently(BlockPointer pointer, ItemStack stack) {
        this.success = true;
        ItemStack result = this.dispenseStack(pointer, stack);
        return this.success ? DispenserBehavior.Result.consume(result) : DispenserBehavior.Result.fail();
    }

    @Override
    public MapCodec<? extends DispenserBehavior> getCodec() {
        return this.codec;
    }

    // adds new stack to dispenser inventory or dispenses if inventory is full
    protected ItemStack addOrDispense(BlockPointer pointer, ItemStack originalStack, ItemStack newStack) {
        // removes item from original stack
        originalStack.decrement(1);
        // check if original is now empty, if so return new stack in its place
        if (originalStack.isEmpty()) {
            return newStack;
        }
        // try to add new stack to inventory, if it can't be added, dispense
        ItemStack remainder = pointer.blockEntity().addToFirstFreeSlot(newStack);
        if (!remainder.isEmpty()) {
            // if the newStack still contains items, then the addToFirstFreeSlot()
            // did not drain the stack fully -> there are items left to be dispensed
            ItemDispenserBehavior.INSTANCE.dispenseSilently(pointer, remainder);
        }
        return originalStack;
    }
}
