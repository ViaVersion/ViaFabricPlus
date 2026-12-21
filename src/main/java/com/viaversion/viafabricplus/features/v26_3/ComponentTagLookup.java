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

package com.viaversion.viafabricplus.features.v26_3;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;

/**
 * Older servers can omit tags required by 26.4 item component initializers.
 * Resolve those tags locally for this build only, without rebinding the server's registries.
 */
public final class ComponentTagLookup<T> implements HolderLookup.RegistryLookup.Delegate<T> {

    private final HolderLookup.RegistryLookup<T> parent;
    private final Map<TagKey<T>, HolderSet.Named<T>> restored = new HashMap<>();
    private Map<TagKey<T>, List<Holder<T>>> defaults;

    private ComponentTagLookup(final HolderLookup.RegistryLookup<T> parent) {
        this.parent = parent;
    }

    public static HolderLookup.Provider wrap(final HolderLookup.Provider provider) {
        return HolderLookup.Provider.create(provider.listRegistries().map(ComponentTagLookup::new));
    }

    @Override
    public HolderLookup.RegistryLookup<T> parent() {
        return parent;
    }

    @Override
    public Optional<HolderSet.Named<T>> get(final TagKey<T> key) {
        final var existing = parent.get(key);
        if (existing.isPresent() || !Identifier.DEFAULT_NAMESPACE.equals(key.location().getNamespace())) {
            return existing;
        }
        if (defaults == null) {
            final var pack = ServerPacksSource.createVanillaPackSource().fullResources();
            try (final var resources = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(pack))) {
                defaults = TagLoader.loadTagsForRegistry(resources, key.registry(),
                        TagLoader.ElementLookup.fromGetters(key.registry(), parent, parent));
            }
        }
        final var entries = defaults.get(key);
        if (entries == null) {
            return Optional.empty();
        }
        return Optional.of(restored.computeIfAbsent(key, tag -> {
            LogUtils.getLogger().warn("Using vanilla defaults for missing component tag {}", tag);
            return new ComponentTag<>(parent, tag, entries);
        }));
    }

    // Named.contains normally checks the holder's server tags, which lack this key.
    private static final class ComponentTag<T> extends HolderSet.Named<T> {

        private final List<Holder<T>> entries;

        private ComponentTag(final HolderLookup.RegistryLookup<T> owner, final TagKey<T> key, final List<Holder<T>> entries) {
            super(owner, key);
            this.entries = List.copyOf(entries);
        }

        @Override
        protected List<Holder<T>> contents() {
            return entries;
        }

        @Override
        public boolean isBound() {
            return true;
        }

        @Override
        public boolean contains(final Holder<T> holder) {
            return entries.contains(holder);
        }

    }

}
