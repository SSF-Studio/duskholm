package dev.santiagosantofimio.duskholm.item;

import net.minecraft.network.chat.TranslatableComponent;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModSounds;
import dev.santiagosantofimio.duskholm.world.SilkHook;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel serverLevel) {
			if (!SilkHook.cast(serverLevel, player)) {
				player.displayClientMessage(new TranslatableComponent("message.duskholm.silk_hook_missed"), true);
				return InteractionResultHolder.fail(stack);
			}
			level.playSound(null, player.blockPosition(), ModSounds.SILK_HOOK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
			player.getCooldowns().addCooldown(this, DuskholmConfig.get().silkHookCooldownTicks());
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if (level instanceof ServerLevel serverLevel && entity instanceof Player player) {
			SilkHook.tick(serverLevel, player);
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, Level world, List<Component> lines, TooltipFlag flag) {
		lines.add(new TranslatableComponent("tooltip.duskholm.silk_hook").withStyle(ChatFormatting.GRAY));
	}
}
