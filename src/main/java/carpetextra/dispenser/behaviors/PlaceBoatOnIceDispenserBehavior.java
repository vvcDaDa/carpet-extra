package carpetextra.dispenser.behaviors;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import carpetextra.dispenser.DispenserBehaviorHelper;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.TypedEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class PlaceBoatOnIceDispenserBehavior extends DispenserBehaviorHelper {

    @Override
    protected ItemStack dispenseStack(BlockPointer pointer, ItemStack stack) {
        this.setSuccess(true);
        ServerWorld world = pointer.world();
        Direction facing = pointer.state().get(DispenserBlock.FACING);
        
        // since 26.4 the boat entity type is stored on the stack
        EntityType<?> boatType = TypedEntityData.fromStack(stack);
        if (boatType == null) {
            this.setSuccess(false);
            return stack;
        }

        Vec3d vec3d = pointer.centerPos();
        double d = 0.5625 + boatType.getWidth() / 2.0;
        double x = vec3d.getX() + facing.getOffsetX() * d;
        double y = vec3d.getY() + facing.getOffsetY() * 1.125F;
        double z = vec3d.getZ() + facing.getOffsetZ() * d;

        BlockPos frontBlockPos = pointer.pos().offset(facing);
        Block frontBlock = world.getBlockState(frontBlockPos).getBlock();
        BlockState stateBelowFront = world.getBlockState(frontBlockPos.down());

        if (frontBlock == Blocks.AIR && stateBelowFront.isIn(BlockTags.ICE)) {
            if (!(boatType.create(world, SpawnReason.DISPENSER) instanceof AbstractBoatEntity boatEntity)) {
                this.setSuccess(false);
                return stack;
            }

            boatEntity.initPosition(x, y, z);
            EntityType.<AbstractBoatEntity>copier(world, stack, null).initialize(boatEntity);
            boatEntity.setYaw(facing.getPositiveHorizontalDegrees());

            world.spawnEntity(boatEntity);
            stack.decrement(1);
            return stack;
        }

        // fail to dispense
        this.setSuccess(false);
        return stack;
    }
}
