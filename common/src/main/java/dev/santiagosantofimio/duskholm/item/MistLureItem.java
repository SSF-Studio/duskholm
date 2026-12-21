package dev.santiagosantofimio.duskholm.item;

import net.minecraft.world.item.component.TooltipDisplay;
import dev.santiagosantofimio.duskholm.entity.MistWeaverEntity;
import dev.santiagosantofimio.duskholm.registry.ModEntities;
import dev.santiagosantofimio.duskholm.world.DuskholmDimensions;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

public class MistLureItem extends Item {

	public MistLureItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!(context.getLevel() instanceof ServerLevel level)) {
			return InteractionResult.SUCCESS;
		}
		if (!level.dimension().equals(DuskholmDimensions.DUSKHOLM) || context.getPlayer() == null) {
			return InteractionResult.FAIL;
		}
		BlockPos spawn = context.getClickedPos().relative(context.getClickedFace());
		if (!level.getEntitiesOfClass(MistWeaverEntity.class, new net.minecraft.world.phys.AABB(spawn).inflate(64.0)).isEmpty()) {
			return InteractionResult.FAIL;
		}
		MistWeaverEntity weaver = ModEntities.MIST_WEAVER.get().create(level, EntitySpawnReason.MOB_SUMMONED);
		if (weaver == null) {
			return InteractionResult.FAIL;
		}
		weaver.snapTo(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, context.getPlayer().getYRot() + 180.0F, 0.0F);
		weaver.finalizeSpawn(level, level.getCurrentDifficultyAt(spawn), EntitySpawnReason.MOB_SUMMONED, null);
		level.addFreshEntity(weaver);
		level.playSound(null, spawn, SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 2.0F, 0.5F);
		if (!context.getPlayer().isCreative()) {
			context.getItemInHand().shrink(1);
		}
		return InteractionResult.CONSUME;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.duskholm.mist_lure").withStyle(ChatFormatting.GRAY));
	}
}
