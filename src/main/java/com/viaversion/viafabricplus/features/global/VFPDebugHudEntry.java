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

package com.viaversion.viafabricplus.features.global;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viafabricplus.features.v1_7_6.ISneakDecay;
import com.viaversion.viafabricplus.screen.base.VFPScreen;
import com.viaversion.viaversion.api.connection.ProtocolInfo;
import com.viaversion.viaversion.api.connection.UserConnection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.raphimc.vialegacy.api.LegacyProtocolVersion;
import net.raphimc.vialegacy.protocol.classic.c0_30cpetoc0_28_30.storage.ExtensionProtocolMetadataStorage;
import net.raphimc.vialegacy.protocol.release.r1_1tor1_2_1_3.storage.SeedStorage;
import net.raphimc.vialegacy.protocol.release.r1_7_6_10tor1_8.storage.EntityTracker;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public final class VFPDebugHudEntry implements DebugScreenEntry {

    public static final ResourceKey<DebugScreenEntry> KEY = ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, Identifier.fromNamespaceAndPath("viafabricplus", "viafabricplus"));
    private static final DebugGroup GROUP = DebugGroup.Builder.titled("ViaFabricPlus").withAccentColor(VFPScreen.ACCENT_COLOR).build();

    @Override
    public void display(final @NonNull DebugScreenDisplayer lines, @Nullable final Level world, @Nullable final LevelChunk clientChunk, @Nullable final LevelChunk chunk) {
        lines.addFactToGroup(GROUP, "Version", fact -> fact.value(ViaFabricPlus.api().version()));

        final UserConnection connection = ViaFabricPlus.api().userConnection();
        if (connection == null) {
            return;
        }

        final ProtocolInfo info = connection.getProtocolInfo();
        lines.addFactToGroup(GROUP, "Pipes", fact -> fact.value(info.getPipeline().pipes().size()));
        lines.addFactToGroup(GROUP, "Client version", fact -> fact.value(info.protocolVersion().toString()));
        lines.addFactToGroup(GROUP, "Server version", fact -> fact.value(info.serverProtocolVersion().toString()));
        final EntityTracker entityTracker1_7_10 = connection.get(EntityTracker.class);
        if (entityTracker1_7_10 != null) {
            lines.addFactToGroup(GROUP, "1.7 entities", fact -> fact.value(entityTracker1_7_10.getTrackedEntities().size()));
            lines.addFactToGroup(GROUP, "Virtual holograms", fact -> fact.value(entityTracker1_7_10.getVirtualHolograms().size()));

            final Player player = Minecraft.getInstance().player;
            if (player != null) {
                lines.addFactToGroup(GROUP, "1.7 eye height", fact -> fact.value(String.valueOf((((ISneakDecay) player).viaFabricPlus$getEyeHeight()))));
            }
        }
        final SeedStorage seedStorage = connection.get(SeedStorage.class);
        if (seedStorage != null && info.serverProtocolVersion().newerThanOrEqualTo(LegacyProtocolVersion.a1_2_0toa1_2_1_1)) {
            lines.addFactToGroup(GROUP, "World seed", fact -> fact.value(seedStorage.getSeed()));
        }
        final ExtensionProtocolMetadataStorage extensionProtocolMetadataStorage = connection.get(ExtensionProtocolMetadataStorage.class);
        if (extensionProtocolMetadataStorage != null) {
            lines.addFactToGroup(GROUP, "CPE extensions", fact -> fact.value(extensionProtocolMetadataStorage.getExtensionCount()));
        }
    }

    @Override
    public boolean isAllowed(final boolean reducedDebugInfo) {
        return true;
    }

}
