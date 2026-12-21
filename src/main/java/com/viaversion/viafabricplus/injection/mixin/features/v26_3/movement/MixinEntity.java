/*
 * This file is part of ViaFabricPlus - https://github.com/ViaVersion/ViaFabricPlus
 * Copyright (C) 2021-2027 the original authors
 *                         - Florian Reuth <git@florianreuth.de>
 *                         - RK_01/RaphiMC
 * Copyright (C) 2023-2027 ViaVersion and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.viaversion.viafabricplus.injection.mixin.features.v26_3.movement;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viafabricplus.features.v1_21_11.IEntityFluidInteraction;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MixinEntity {

    @Shadow
    public boolean firstTick;

    @Inject(method = "isInLava", at = @At("RETURN"), cancellable = true)
    private void addFirstTickCheck(CallbackInfoReturnable<Boolean> cir) {
        if (this.firstTick && ViaFabricPlus.api().targetVersion().betweenInclusive(ProtocolVersion.v1_14, ProtocolVersion.v26_3)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", shift = At.Shift.AFTER))
    private void addSecondFluidUpdate(MoverType moverType, Vec3 delta, CallbackInfo ci) {
        final Entity entity = (Entity) (Object) this;
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v26_3) && entity.isLocalInstanceAuthoritative() && !entity.isInWater()) {
            // <= 26.3 updated fluids again after colliding through LivingEntity#checkFallDamage, which these entities overrode without calling super
            if (!(entity instanceof LivingEntity) || entity instanceof HappyGhast || entity instanceof Strider && entity.isInLava()) {
                return;
            }

            if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v1_21_11)) {
                ((IEntityFluidInteraction) entity.fluidInteraction).viaFabricPlus$onlyFlowWater(entity::updateFluidInteraction);
            } else {
                entity.updateFluidInteraction();
            }
        }
    }

    @WrapOperation(method = "updateSwimming", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isEyeInFluid(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean useLastUnderwaterState(Entity instance, TagKey<Fluid> type, Operation<Boolean> original) {
        // <= 26.3 used isUnderWater, which is the state from the previous fluid update for the local player
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v26_3)) {
            return instance.isUnderWater();
        } else {
            return original.call(instance, type);
        }
    }

}
