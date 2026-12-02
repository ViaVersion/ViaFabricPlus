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

package com.viaversion.viafabricplus.features.v1_12_2;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.nbt.tag.IntTag;
import com.viaversion.nbt.tag.MixedListTag;
import com.viaversion.nbt.tag.Tag;
import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viafabricplus.protocoltranslator.impl.ViaFabricPlusMappingDataLoader;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Map;

import static com.viaversion.viaversion.api.protocol.version.ProtocolVersion.v1_20;

public final class RenderableGlyphDiff {

    private static final Int2ObjectMap<ProtocolVersion> RENDERABLE_GLYPH_DIFF_LEGACY = new Int2ObjectOpenHashMap<>();
    private static final Int2ObjectMap<ProtocolVersion> RENDERABLE_GLYPH_DIFF = new Int2ObjectOpenHashMap<>();

    public static void init() {
        final CompoundTag glyphs = ViaFabricPlusMappingDataLoader.INSTANCE.loadNBT("renderable-glyphs.nbt");
        fill(glyphs.getCompoundTag("legacy"), RENDERABLE_GLYPH_DIFF_LEGACY);
        fill(glyphs.getCompoundTag("unihex"), RENDERABLE_GLYPH_DIFF);
    }

    private static void fill(final CompoundTag glyphs, final Int2ObjectMap<ProtocolVersion> map) {
        for (final Map.Entry<String, Tag> entry : glyphs) {
            final ProtocolVersion version = ProtocolVersion.getClosest(entry.getKey());
            if (version == null) {
                throw new IllegalStateException("Unknown protocol version: " + entry.getKey());
            }

            final MixedListTag list = (MixedListTag) entry.getValue();
            for (final Tag i : list) {
                if (i instanceof final IntTag intTag) {
                    map.put(intTag.asInt(), version);
                } else if (i instanceof CompoundTag compoundTag) {
                    final int from = compoundTag.getInt("from");
                    final int to = compoundTag.getInt("to");
                    for (int j = from; j <= to; j++) {
                        map.put(j, version);
                    }
                }
            }
        }
    }

    // Text layout asks for every drawn character, and comparing a special target version runs its comparator.
    private static volatile Target target = new Target(null, false);

    public static boolean isGlyphRenderable(final int codePoint) {
        final ProtocolVersion version = ViaFabricPlus.api().targetVersion();
        Target current = target;
        if (current.version != version) {
            current = new Target(version, version.newerThanOrEqualTo(v1_20));
            target = current;
        }
        if (current.unihex) { // 1.20 switched to using Unihex as a main font
            final ProtocolVersion added = RENDERABLE_GLYPH_DIFF.get(codePoint);
            return added == null || version.newerThanOrEqualTo(added);
        } else {
            final ProtocolVersion added = RENDERABLE_GLYPH_DIFF_LEGACY.get(codePoint);
            return added != null && version.newerThanOrEqualTo(added);
        }
    }

    private record Target(ProtocolVersion version, boolean unihex) {
    }

}
