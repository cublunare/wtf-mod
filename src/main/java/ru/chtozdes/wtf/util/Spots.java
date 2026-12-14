package ru.chtozdes.wtf.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class Spots {
	private Spots() {
	}

	/** Свободное место на твёрдом полу в кольце вокруг игрока или null. */
	public static BlockPos floorNear(ServerPlayer player, int minRadius, int maxRadius) {
		ServerLevel level = player.level();
		BlockPos center = player.blockPosition();
		for (int attempt = 0; attempt < 30; attempt++) {
			double angle = Math.random() * Math.PI * 2;
			double radius = minRadius + Math.random() * (maxRadius - minRadius);
			BlockPos column = center.offset((int) Math.round(Math.cos(angle) * radius), 0, (int) Math.round(Math.sin(angle) * radius));
			if (!level.isLoaded(column)) continue;
			for (int dy = 3; dy >= -4; dy--) {
				BlockPos pos = column.above(dy);
				if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())
						&& !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) {
					return pos;
				}
			}
		}
		return null;
	}
}
