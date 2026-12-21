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

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityFluidInteraction.class)
public abstract class MixinEntityFluidInteraction {

    @Definition(id = "lengthSquared", method = "Lnet/minecraft/util/Mth;lengthSquared(DD)D")
    @Expression("lengthSquared(?, ?) < ?")
    @ModifyExpressionValue(method = "applyCurrentsTo", at = @At("MIXINEXTRAS:EXPRESSION"))
    private boolean checkOldMovementOnly(boolean original, @Local(name = "oldMovement") Vec3 oldMovement, @Local(name = "min") double min) {
        // <= 26.3 ignored the impulse in the minimum impulse check, the now unused min local is the old threshold
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v26_3)) {
            return Math.abs(oldMovement.x) < min && Math.abs(oldMovement.z) < min;
        } else {
            return original;
        }
    }

    @ModifyConstant(method = "applyCurrentsTo", constant = @Constant(doubleValue = 1.0E-5F))
    private double removeMinimumImpulseLength(double constant) {
        // <= 26.3 had no lower bound, Vec3#normalize still turns impulses below it into zero
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v26_3)) {
            return 0.0;
        } else {
            return constant;
        }
    }

}
