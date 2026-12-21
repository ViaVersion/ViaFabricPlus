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

package com.viaversion.viafabricplus.injection.mixin.features.v26_3;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mth.class)
public abstract class MixinMth {

    @Shadow
    @Final
    private static float[] SIN;

    @Inject(method = "sin", at = @At("HEAD"), cancellable = true)
    private static void truncateSinIndex(double i, CallbackInfoReturnable<Float> cir) {
        // 26.4 rounds the table index instead of truncating it, see v1_21_9/MixinMth for older versions
        if (ViaFabricPlus.api().targetVersion().betweenInclusive(ProtocolVersion.v1_21_11, ProtocolVersion.v26_3)) {
            cir.setReturnValue(SIN[(int) ((long) (i * 10430.378350470453) & 65535L)]);
        }
    }

    @Inject(method = "cos", at = @At("HEAD"), cancellable = true)
    private static void truncateCosIndex(double i, CallbackInfoReturnable<Float> cir) {
        if (ViaFabricPlus.api().targetVersion().betweenInclusive(ProtocolVersion.v1_21_11, ProtocolVersion.v26_3)) {
            cir.setReturnValue(SIN[(int) ((long) (i * 10430.378350470453 + 16384.0) & 65535L)]);
        }
    }

}
