package com.spcheats;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;

/** Decides which entities ESP / tracers apply to, and in which colour. */
public final class Targets {
	public static final int COLOR_PLAYER = 0xFFFF5555;
	public static final int COLOR_HOSTILE = 0xFFFFAA00;
	public static final int COLOR_PASSIVE = 0xFF55FF55;
	public static final int COLOR_ITEM = 0xFF55FFFF;

	private Targets() {
	}

	/** @return ARGB colour, or 0 if the entity is not a target. */
	public static int color(Minecraft mc, Entity e) {
		if (e == mc.player) return 0;

		if (e instanceof Player) {
			return Config.targetPlayers ? COLOR_PLAYER : 0;
		}
		if (e instanceof ItemEntity) {
			return Config.targetItems ? COLOR_ITEM : 0;
		}
		if (e instanceof LivingEntity) {
			MobCategory category = e.getType().getCategory();
			if (category == MobCategory.MONSTER) {
				return Config.targetHostile ? COLOR_HOSTILE : 0;
			}
			if (category == MobCategory.MISC) {
				return 0; // armor stands and similar
			}
			return Config.targetPassive ? COLOR_PASSIVE : 0;
		}
		return 0;
	}
}
