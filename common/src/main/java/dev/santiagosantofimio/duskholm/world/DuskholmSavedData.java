package dev.santiagosantofimio.duskholm.world;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class DuskholmSavedData extends SavedData {

	private static final String NAME = "duskholm";
	private static final String KEY_BOSS_DEFEATED = "bossDefeatedCount";

	private static final String KEY_SKY_EVENT = "skyEvent";
	private static final String KEY_SKY_ACTIVE = "skyActive";
	private static final String KEY_SKY_TICKS = "skyTicks";

	private int bossDefeatedCount;
	private SkyCalendar sky = new SkyCalendar();

	public static DuskholmSavedData get(MinecraftServer server) {
		return server.overworld().getDataStorage()
				.computeIfAbsent(new Factory<>(DuskholmSavedData::new, DuskholmSavedData::load, null), NAME);
	}

	private static DuskholmSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
		DuskholmSavedData data = new DuskholmSavedData();
		data.bossDefeatedCount = tag.getInt(KEY_BOSS_DEFEATED);
		data.sky = new SkyCalendar(SkyEvent.byIndex(tag.getInt(KEY_SKY_EVENT)), tag.getBoolean(KEY_SKY_ACTIVE), tag.getInt(KEY_SKY_TICKS));
		return data;
	}

	public int bossDefeatedCount() {
		return bossDefeatedCount;
	}

	public SkyCalendar sky() {
		return sky;
	}

	public void markBossDefeated() {
		bossDefeatedCount++;
		setDirty();
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
		tag.putInt(KEY_BOSS_DEFEATED, bossDefeatedCount);
		tag.putInt(KEY_SKY_EVENT, sky.event().ordinal());
		tag.putBoolean(KEY_SKY_ACTIVE, sky.isActive());
		tag.putInt(KEY_SKY_TICKS, sky.ticksLeft());
		return tag;
	}
}
