package dev.santiagosantofimio.duskholm.world;

import dev.santiagosantofimio.duskholm.registry.ModItems;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class FallingStar {

	private static final int TRAIL_POINTS = 4;
	private static final float SECOND_FRAGMENT_CHANCE = 0.25F;

	private final Vec3 start;
	private final Vec3 end;
	private final int flightTicks;
	private final boolean lands;
	private int flown;

	public FallingStar(Vec3 start, Vec3 end, int flightTicks, boolean lands) {
		this.start = start;
		this.end = end;
		this.flightTicks = Math.max(1, flightTicks);
		this.lands = lands;
	}

	public boolean fly(ServerLevel level) {
		for (int point = 0; point < TRAIL_POINTS; point++) {
			double progress = (flown + point / (double) TRAIL_POINTS) / flightTicks;
			Vec3 at = start.add(end.subtract(start).scale(progress));
			SkyBridge.farParticles(level, ParticleTypes.END_ROD, at, 1, 0.04, 0.0);
			if (lands) {
				SkyBridge.farParticles(level, ParticleTypes.FIREWORK, at, 1, 0.1, 0.01);
			}
		}
		if (++flown < flightTicks) {
			return false;
		}
		if (lands) {
			land(level);
		}
		return true;
	}

	private void land(ServerLevel level) {
		SkyBridge.farParticles(level, ParticleTypes.FIREWORK, end, 40, 0.2, 0.18);
		SkyBridge.farParticles(level, ParticleTypes.END_ROD, end, 16, 0.3, 0.08);
		level.playSound(null, new BlockPos((int) Math.floor(end.x), (int) Math.floor(end.y), (int) Math.floor(end.z)),
				ModSounds.STAR_IMPACT.get(), SoundSource.AMBIENT, 2.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
		int count = level.getRandom().nextFloat() < SECOND_FRAGMENT_CHANCE ? 2 : 1;
		ItemEntity fragment = new ItemEntity(level, end.x, end.y + 0.3, end.z, new ItemStack(ModItems.STAR_FRAGMENT.get(), count));
		fragment.setDefaultPickUpDelay();
		fragment.setGlowingTag(true);
		level.addFreshEntity(fragment);
	}
}
