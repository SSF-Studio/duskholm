package dev.santiagosantofimio.duskholm.item;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.entity.EquipmentSlot;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import dev.santiagosantofimio.duskholm.world.SilkHook;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class SilkHookItem extends Item {

	public SilkHookItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel serverLevel) {
			if (!SilkHook.cast(serverLevel, player)) {
				player.displayClientMessage(Component.translatable("message.duskholm.silk_hook_missed"), true);
				return InteractionResult.FAIL;
			}
			level.playSound(null, player.blockPosition(), ModSounds.SILK_HOOK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
			player.getCooldowns().addCooldown(stack, DuskholmConfig.get().silkHookCooldownTicks());
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
		if (entity instanceof Player player) {
			SilkHook.tick(level, player);
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.duskholm.silk_hook").withStyle(ChatFormatting.GRAY));
	}
}
