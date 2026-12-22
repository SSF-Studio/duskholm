package dev.santiagosantofimio.duskholm.world;

import dev.santiagosantofimio.duskholm.DuskholmMod;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class StarMaps {

	public static final List<String> TARGETS = List.of("watchtower", "ruined_library", "sunken_graveyard", "matriarch_nest", "fortress", "mist_lair");
	private static final byte SCALE = 2;

	private StarMaps() {
	}

	public static BlockPos find(ServerLevel level, BlockPos origin, String target, int radius, boolean unvisited) {
		TagKey<Structure> tag = TagKey.create(Registries.STRUCTURE, DuskholmMod.id("star_map/" + target));
		return level.findNearestMapStructure(tag, origin, radius, unvisited);
	}

	public static ItemStack chart(ServerLevel level, BlockPos place, String target) {
		ItemStack map = MapItem.create(level, place.getX(), place.getZ(), SCALE, true, true);
		StarChart.draw(level, MapItem.getSavedData(map, level));
		MapItemSavedData.addTargetDecoration(map, place, "+", MapDecorationTypes.RED_X);
		map.set(DataComponents.ITEM_NAME, Component.translatable("map.duskholm." + target));
		return map;
	}
}
