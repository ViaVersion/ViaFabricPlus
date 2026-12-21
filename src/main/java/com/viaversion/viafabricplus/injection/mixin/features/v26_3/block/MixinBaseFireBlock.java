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

package com.viaversion.viafabricplus.injection.mixin.features.v26_3.block;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BaseFireBlock.class)
public abstract class MixinBaseFireBlock extends Block {

    public MixinBaseFireBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void spawnDestroyByEntityParticles(final Level level, final @Nullable Entity entity, final BlockPos pos, final BlockState state) {
        // <= 26.3 didn't play the break effects locally, the server sends the extinguish sound to everyone
        if (ViaFabricPlus.api().targetVersion().newerThan(ProtocolVersion.v26_3)) {
            super.spawnDestroyByEntityParticles(level, entity, pos, state);
        }
    }

    @ModifyExpressionValue(method = "canBePlacedAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isInValidBounds(Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean ignoreWorldBounds(boolean original) {
        return original || ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v26_3);
    }

}
