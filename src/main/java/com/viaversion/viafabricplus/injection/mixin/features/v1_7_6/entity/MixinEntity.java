/*
 * This file is part of ViaFabricPlus - https://github.com/ViaVersion/ViaFabricPlus
 * Copyright (C) 2021-2026 the original authors
 *                         - Florian Reuth <git@florianreuth.de>
 *                         - RK_01/RaphiMC
 * Copyright (C) 2023-2026 ViaVersion and contributors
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

package com.viaversion.viafabricplus.injection.mixin.features.v1_7_6.entity;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viafabricplus.features.v1_7_6.ISneakDecay;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PositionPath;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntity implements ISneakDecay {

    @Shadow
    private float eyeHeight;

    @Shadow
    public abstract void tick();

    @Unique
    private float viaFabricPlus$sneakDecay;

    @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiling/Profiler;get()Lnet/minecraft/util/profiling/ProfilerFiller;", shift = At.Shift.AFTER))
    private void tickSneakDecay(final MoverType moverType, final Vec3 delta, final CallbackInfo ci) {
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v1_7_6)) {
            this.viaFabricPlus$setSneakDecay(this.viaFabricPlus$sneakDecay * 0.4F);
        }
    }

    @Inject(method = "moveOrInterpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/InterpolationHandler;interpolateTo(Lnet/minecraft/world/entity/PositionPath;FFZ)Z", shift = At.Shift.AFTER))
    private void resetSneakDecay(final PositionPath position, final float yRot, final float xRot, final boolean hasRotation, final CallbackInfo ci) {
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v1_7_6)) {
            this.viaFabricPlus$setSneakDecay(0.0F);
        }
    }

    @Redirect(method = {"getEyeY", "getEyeHeight()F"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;eyeHeight:F", opcode = Opcodes.GETFIELD))
    private float decayedEyeHeight(final Entity instance) {
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v1_7_6)) {
            return this.viaFabricPlus$getEyeHeight();
        } else {
            return this.eyeHeight;
        }
    }

    @Override
    public float viaFabricPlus$getSneakDecay() {
        return this.viaFabricPlus$sneakDecay;
    }

    @Override
    public void viaFabricPlus$setSneakDecay(final float decay) {
        this.viaFabricPlus$sneakDecay = decay;
    }

}
