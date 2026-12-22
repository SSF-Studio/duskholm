package dev.santiagosantofimio.duskholm.registry;

import net.minecraft.world.level.material.Material;
import dev.santiagosantofimio.duskholm.platform.Platforms;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WoodButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MaterialColor;

public final class WoodSet {

	private final Map<String, Supplier<Block>> parts = new LinkedHashMap<>();
	private final String wood;
	private final MaterialColor color;

	private WoodSet(String wood, MaterialColor color) {
		this.wood = wood;
		this.color = color;
	}

	public static WoodSet register(String wood, MaterialColor color, Supplier<Block> planks) {
		WoodSet set = new WoodSet(wood, color);
		set.add("stairs", 2.0F, properties -> new StairBlock(planks.get().defaultBlockState(), properties) {
		});
		set.add("slab", 2.0F, SlabBlock::new);
		set.add("fence", 2.0F, FenceBlock::new);
		set.add("fence_gate", 2.0F, properties -> new FenceGateBlock(properties));
		set.add("door", 3.0F, properties -> new DoorBlock(properties.noOcclusion()) {
		});
		set.add("trapdoor", 3.0F, properties -> new TrapDoorBlock(properties.noOcclusion().isValidSpawn((state, level, pos, type) -> false)) {
		});
		set.add("pressure_plate", 0.5F, properties -> new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING,
				properties.noCollission()) {
		});
		set.add("button", 0.5F, properties -> new WoodButtonBlock(properties.noCollission()) {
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
		return Properties.of(name.endsWith("_button") ? Material.DECORATION : Material.WOOD, color).sound(SoundType.WOOD);
	}
}
