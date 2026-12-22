package dev.santiagosantofimio.duskholm.registry;

import dev.santiagosantofimio.duskholm.platform.Platforms;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class WoodSet {

	private static final int BUTTON_TICKS = 30;

	private final Map<String, Supplier<Block>> parts = new LinkedHashMap<>();
	private final String wood;
	private final MapColor color;

	private WoodSet(String wood, MapColor color) {
		this.wood = wood;
		this.color = color;
	}

	public static WoodSet register(String wood, MapColor color, Supplier<Block> planks) {
		WoodSet set = new WoodSet(wood, color);
		set.add("stairs", 2.0F, properties -> new StairBlock(planks.get().defaultBlockState(), properties) {
		});
		set.add("slab", 2.0F, SlabBlock::new);
		set.add("fence", 2.0F, FenceBlock::new);
		set.add("fence_gate", 2.0F, properties -> new FenceGateBlock(WoodType.OAK, properties));
		set.add("door", 3.0F, properties -> new DoorBlock(BlockSetType.DEFAULT_WOOD, properties.noOcclusion().pushReaction(PushReaction.POPPED)) {
		});
		set.add("trapdoor", 3.0F, properties -> new TrapDoorBlock(BlockSetType.DEFAULT_WOOD,
				properties.noOcclusion().isValidSpawn((state, level, pos, type) -> false)) {
		});
		set.add("pressure_plate", 0.5F, properties -> new PressurePlateBlock(BlockSetType.DEFAULT_WOOD,
				properties.noCollision().pushReaction(PushReaction.POPPED)) {
		});
		set.add("button", 0.5F, properties -> new ButtonBlock(BlockSetType.DEFAULT_WOOD, BUTTON_TICKS,
				properties.noCollision().pushReaction(PushReaction.POPPED)) {
		});
		return set;
	}

	public Map<String, Supplier<Block>> parts() {
		return parts;
	}

	private void add(String part, float strength, Function<Properties, Block> factory) {
		String name = wood + "_" + part;
		parts.put(name, Platforms.get().registerBlock(name, () -> factory.apply(base(name).strength(strength, Math.max(0.5F, strength)))));
	}

	private Properties base(String name) {
		return ModBlocks.props(name).mapColor(color).sound(BlockSoundSets.WOOD);
	}
}
