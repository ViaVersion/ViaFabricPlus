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

package com.viaversion.viafabricplus.injection.mixin.compat.fabricapi;

import com.viaversion.viafabricplus.ViaFabricPlusImpl;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.impl.networking.client.ClientNetworkingImpl;
import net.minecraft.network.Connection;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientConfigurationNetworking.class)
public abstract class MixinClientConfigurationNetworking {

    @Unique
    private static final Identifier viaFabricPlus$supportedSerializers = Identifier.fromNamespaceAndPath("fabric", "recipe_sync/supported_serializers");

    @Inject(method = "canSend(Lnet/minecraft/resources/Identifier;)Z", at = @At("RETURN"), cancellable = true, remap = false)
    private static void skipIncompatibleRecipeSync(Identifier channel, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() || !viaFabricPlus$supportedSerializers.equals(channel)) {
            return;
        }

        // The saved server entry can override the global version during configuration.
        final var addon = ClientNetworkingImpl.getClientConfigurationAddon();
        if (addon != null && addon.getChannelInfoHolder() instanceof Connection connection && !connection.isMemoryConnection()
                && ProtocolVersion.v26_2.equals(ViaFabricPlusImpl.impl().protocolTranslation().targetVersion(connection))) {
            // Opt out before the 26.2 server sends recipes with incompatible item component data.
            cir.setReturnValue(false);
        }
    }

}
