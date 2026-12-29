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

package com.viaversion.viafabricplus.features.v1_20;

import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.Vec3;

public final class EntityRidingOffsetsPre1_20_2 {

    public static Vec3 getMountedHeightOffset(final Entity entity, final Entity passenger) {
        double yOffset = entity.getBbHeight() * 0.75F;

        switch (entity) {
            case AbstractBoat abstractBoatEntity -> {
                if (!abstractBoatEntity.hasPassenger(passenger)) return Vec3.ZERO;

                if (ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v1_8)) {
                    yOffset = -0.3F;
                    final double xOffset = Mth.cos(abstractBoatEntity.getYRot() * Mth.PI / 180F);
                    final double zOffset = Mth.sin(abstractBoatEntity.getYRot() * Mth.PI / 180F);

                    return new Vec3(0.4F * xOffset, yOffset, 0.4F * zOffset);
                } else {
                    if (abstractBoatEntity.isRemoved()) {
                        yOffset = 0.01F;
                    } else {
                        yOffset = abstractBoatEntity.getType() == EntityTypes.BAMBOO_RAFT || abstractBoatEntity.getType() == EntityTypes.BAMBOO_CHEST_RAFT ? 0.25F : -0.1F;
                    }

                    double xOffset = abstractBoatEntity instanceof AbstractChestBoat ? 0.15F : 0F;
                    if (abstractBoatEntity.getPassengers().size() > 1) {
                        final int idx = abstractBoatEntity.getPassengers().indexOf(passenger);
                        if (idx == 0) {
                            xOffset = 0.2F;
                        } else {
                            xOffset = -0.6F;
                        }

                        if (passenger instanceof Animal) xOffset += 0.2F;
                    }

                    return new Vec3(xOffset, yOffset, 0F).yRot(-(float) (Math.PI / 2));
                }
            }
            case Camel camelEntity -> {
                if (!camelEntity.hasPassenger(passenger)) return Vec3.ZERO;

                final boolean firstPassenger = camelEntity.getPassengers().indexOf(passenger) == 0;
                yOffset = camelEntity.getDimensions(camelEntity.isCamelSitting() ? Pose.SITTING : Pose.STANDING).height() - (camelEntity.isBaby() ? 0.35F : 0.6F);
                if (camelEntity.isRemoved()) {
                    yOffset = 0.01F;
                } else {
                    yOffset = camelEntity.getBodyAnchorAnimationYOffset(firstPassenger, 0F, EntityDimensions.fixed(0F, (float) ((0.375F * camelEntity.getAgeScale()) + yOffset)), camelEntity.getAgeScale());
                }

                double zOffset = 0.5F;
                if (camelEntity.getPassengers().size() > 1) {
                    if (!firstPassenger) zOffset = -0.7F;
                    if (passenger instanceof Animal) zOffset += 0.2F;
                }

                return new Vec3(0, yOffset, zOffset);
            }
            case Chicken chickenEntity -> {
                return new Vec3(0, chickenEntity.getY(0.5D) - chickenEntity.getY(), -0.1F);
            }
            case EnderDragon enderDragonEntity -> yOffset = enderDragonEntity.body.getBbHeight();
            case Hoglin hoglinEntity -> yOffset = hoglinEntity.getBbHeight() - (hoglinEntity.isBaby() ? 0.2F : 0.15F);
            case Llama _ -> {
                return new Vec3(0, entity.getBbHeight() * 0.6F, -0.3F);
            }
            case Phantom _ -> yOffset = entity.getEyeHeight();
            case Piglin _ -> yOffset = entity.getBbHeight() * 0.92F;
            case Ravager _ -> yOffset = 2.1F;
            case SkeletonHorse _ -> yOffset -= 0.1875F;
            case Sniffer _ -> yOffset = 1.8F;
            case Spider _ -> yOffset = entity.getBbHeight() * 0.5F;
            case Strider striderEntity -> {
                final float speed = Math.min(0.25F, striderEntity.walkAnimation.speed());
                final float animationProgress = striderEntity.walkAnimation.position();
                yOffset = striderEntity.getBbHeight() - 0.19F + (0.12F * Mth.cos(animationProgress * 1.5F) * 2F * speed);
            }
            case Zoglin zoglinEntity -> yOffset = zoglinEntity.getBbHeight() - (zoglinEntity.isBaby() ? 0.2F : 0.15F);
            case AbstractChestedHorse _ -> yOffset -= 0.25F;
            case AbstractMinecart _ -> yOffset = 0F;
            default -> {
            }
        }

        if (entity instanceof AbstractHorse abstractHorseEntity) {
            if (abstractHorseEntity.standAnimO > 0.0F) {
                return new Vec3(0, yOffset + 0.15F * abstractHorseEntity.standAnimO, -0.7F * abstractHorseEntity.standAnimO);
            }
        }

        return new Vec3(0, yOffset, 0);
    }

    public static double getHeightOffset(final Entity entity) {
        return switch (entity) {
            case Allay _, Vex _ ->
                ViaFabricPlus.api().targetVersion().olderThanOrEqualTo(ProtocolVersion.v1_19_1) ? 0D : 0.4D;
            case ArmorStand armorStandEntity -> armorStandEntity.isMarker() ? 0D : 0.1D;
            case Endermite _, Silverfish _ -> 0.1D;
            case Shulker shulkerEntity -> {
                final Entity vehicle = shulkerEntity.getVehicle();
                yield !(vehicle instanceof Boat) && vehicle.getType() != EntityTypes.MINECART ? 0D : 0.1875D - getMountedHeightOffset(vehicle, null).y;
            }
            case ZombifiedPiglin zombifiedPiglinEntity -> zombifiedPiglinEntity.isBaby() ? -0.05D : -0.45D;
            case Zombie zombieEntity -> zombieEntity.isBaby() ? 0D : -0.45D;
            case Animal _ -> 0.14D;
            case PatrollingMonster _ -> -0.45D;
            case Player _ -> -0.35D;
            case AbstractPiglin abstractPiglinEntity -> abstractPiglinEntity.isBaby() ? -0.05D : -0.45D;
            case AbstractSkeleton _ -> -0.6D;
            default -> 0D;
        };
    }

}
