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

package com.viaversion.viafabricplus.injection.mixin.features.v1_21_5;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener {

    @Redirect(method = "sendUnattendedCommand", at = @At(value = "INVOKE", target = "Lnet/minecraft/commands/SuggestionBox;verifyCommand(Ljava/lang/String;Lnet/minecraft/commands/suggestions/SuggestionContext;Lnet/minecraft/commands/suggestions/SuggestionContext;)Lnet/minecraft/commands/SuggestionBox$CommandCheckResult;"))
    private SuggestionBox.CommandCheckResult dontOpenConfirmationScreens(SuggestionBox instance, String command, SuggestionContext suggestionsProvider, SuggestionContext restrictedSuggestionsProvider) {
        final SuggestionBox.CommandCheckResult result = instance.verifyCommand(command, suggestionsProvider, restrictedSuggestionsProvider);
        if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v1_21_5)) {
            return result == SuggestionBox.CommandCheckResult.PARSE_ERRORS || result == SuggestionBox.CommandCheckResult.PERMISSIONS_REQUIRED ? SuggestionBox.CommandCheckResult.NO_ISSUES : result;
        } else {
            return result;
        }
    }

}
