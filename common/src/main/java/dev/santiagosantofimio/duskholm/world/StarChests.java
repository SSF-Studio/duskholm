package dev.santiagosantofimio.duskholm.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

final class StarChests {

	private static final int REACH = 2;

	private StarChests() {
	}

	static BlockPos unopened(ServerLevel level, ChunkPos corner, String target) {
		String table = "duskholm:chests/" + target;
		for (int dx = 0; dx <= REACH; dx++) {
			for (int dz = 0; dz <= REACH; dz++) {
				for (BlockEntity entity : level.getChunk(corner.x + dx, corner.z + dz).getBlockEntities().values()) {
					if (table.equals(entity.save(new CompoundTag()).getString("LootTable"))) {
						return entity.getBlockPos();
					}
				}
			}
		}
		return null;
	}
}
