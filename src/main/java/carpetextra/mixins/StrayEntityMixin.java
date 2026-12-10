package carpetextra.mixins;

import carpetextra.CarpetExtraSettings;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityTypes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureKeys;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// since 26.4 stray spawn rules live in HostileEntity.canSpawnFrozenMob, which is shared with other frozen mobs
@Mixin(HostileEntity.class)
public abstract class StrayEntityMixin
{
    @WrapOperation(method = "canSpawnFrozenMob", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/ServerWorldAccess;isSkyVisible(Lnet/minecraft/util/math/BlockPos;)Z"))
    private static boolean isSkylightOrIglooVisible(ServerWorldAccess world, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true) EntityType<? extends HostileEntity> type)
    {
        boolean skyVisible = original.call(world, pos);
        if (skyVisible || !CarpetExtraSettings.straySpawningInIgloos || type != EntityTypes.STRAY) {
            return skyVisible;
        }
        Structure structure = world.getRegistryManager().getOrThrow(RegistryKeys.STRUCTURE).get(StructureKeys.IGLOO);
        return !((ServerWorld)world).getStructureAccessor().getStructureAt(pos,structure).getChildren().isEmpty();
    }
}
