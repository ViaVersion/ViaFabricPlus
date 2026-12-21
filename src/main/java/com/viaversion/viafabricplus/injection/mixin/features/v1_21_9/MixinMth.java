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

package com.viaversion.viafabricplus.injection.mixin.features.v1_21_9;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mth.class)
public abstract class MixinMth {

    @Shadow
    @Final
    private static float[] SIN;

    @Inject(method = "sin", at = @At("HEAD"), cancellable = true)
    private static void changeSinScaling(double i, CallbackInfoReturnable<Float> cir) {
        final ProtocolVersion version = ViaFabricPlus.api().targetVersion();
        if (version.olderThanOrEqualTo(ProtocolVersion.v1_21_9)) {
            final float index = (float) i; // Convert back as float; the game still passes the same types
            cir.setReturnValue(SIN[(int) (index * 10430.378F) & 65535]);
        } else if (version.olderThanOrEqualTo(ProtocolVersion.v26_3)) {
            cir.setReturnValue(viaFabricPlus$lookup(i, 0.0));
        }
    }

    @Inject(method = "cos", at = @At("HEAD"), cancellable = true)
    private static void changeCosScaling(double i, CallbackInfoReturnable<Float> cir) {
        final ProtocolVersion version = ViaFabricPlus.api().targetVersion();
        if (version.olderThanOrEqualTo(ProtocolVersion.v1_21_9)) {
            final float index = (float) i;
            cir.setReturnValue(SIN[(int) (index * 10430.378F + 16384.0F) & 65535]);
        } else if (version.olderThanOrEqualTo(ProtocolVersion.v26_3)) {
            cir.setReturnValue(viaFabricPlus$lookup(i, 16384.0));
        }
    }

    @Unique
    private static float viaFabricPlus$lookup(final double angle, final double offset) {
        // Before 26.4 the cast truncated the signed index after applying the cosine offset.
        final int index = (int) ((long) (angle * (65536.0 / (2.0 * Math.PI)) + offset) & 65535L);
        // 26.4 also overwrites the table entry at pi with exact zero.
        return index == 32768 ? (float) Math.sin(Math.PI) : SIN[index];
    }

}
