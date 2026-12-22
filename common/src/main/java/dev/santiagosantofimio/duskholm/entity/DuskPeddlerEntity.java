package dev.santiagosantofimio.duskholm.entity;

import dev.santiagosantofimio.duskholm.registry.ModSounds;
import dev.santiagosantofimio.duskholm.config.DuskholmConfig;
import dev.santiagosantofimio.duskholm.registry.ModItems;
import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

public class DuskPeddlerEntity extends AbstractVillager {

	private static final float PRICE_MULTIPLIER = 0.05F;

	public DuskPeddlerEntity(EntityType<? extends DuskPeddlerEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return AbstractVillager.createMobAttributes()
				.add(Attributes.MAX_HEALTH, DuskholmConfig.get().peddlerHealth())
				.add(Attributes.MOVEMENT_SPEED, 0.5);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
		goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		goalSelector.addGoal(2, new LookAtTradingPlayerGoal(this));
		goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.35));
		goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
		goalSelector.addGoal(6, new RandomLookAroundGoal(this));
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (!isAlive() || isTrading() || isBaby()) {
			return super.mobInteract(player, hand);
		}
		if (!level().isClientSide()) {
			if (getOffers().isEmpty()) {
				return InteractionResult.CONSUME;
			}
			setTradingPlayer(player);
			openTradingScreen(player, getDisplayName(), 1);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void updateTrades(ServerLevel serverLevel) {
		int uses = DuskholmConfig.get().peddlerMaxUses();
		MerchantOffers offers = getOffers();
		sell(offers, ModItems.STARROOT.get(), 4, ModItems.DUSK_SHARD.get(), 1, uses);
		sell(offers, ModItems.DUSKGRAIN_SEEDS.get(), 4, ModItems.DUSK_SHARD.get(), 1, uses);
		sell(offers, ModItems.STARROOT_SKEWER.get(), 1, ModItems.DUSK_SHARD.get(), 2, uses);
		sell(offers, ModItems.DUSKGRAIN_LOAF.get(), 2, ModItems.DUSK_SHARD.get(), 2, uses);
		sell(offers, ModItems.GLOW_BLOOM.get(), 3, ModItems.DUSK_SHARD.get(), 1, uses);
		buy(offers, ModItems.STARROOT.get(), 10, ModItems.DUSK_SHARD.get(), 1, uses);
		buy(offers, ModItems.DUSKGRAIN.get(), 12, ModItems.DUSK_SHARD.get(), 1, uses);
	}

	private static void sell(MerchantOffers offers, Item product, int amount, Item price, int cost, int uses) {
		offers.add(new MerchantOffer(new ItemCost(price, cost), Optional.empty(), new ItemStack(product, amount), uses, 1, PRICE_MULTIPLIER));
	}

	private static void buy(MerchantOffers offers, ItemLike product, int amount, Item payment, int reward, int uses) {
		offers.add(new MerchantOffer(new ItemCost(product, amount), Optional.empty(), new ItemStack(payment, reward), uses, 1, PRICE_MULTIPLIER));
	}

	@Override
	protected void rewardTradeXp(MerchantOffer offer) {
	}

	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return null;
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ModSounds.DUSK_PEDDLER.ambient().get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.DUSK_PEDDLER.hurt().get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.DUSK_PEDDLER.death().get();
	}

	@Override
	protected SoundEvent getTradeUpdatedSound(boolean success) {
		return success ? ModSounds.DUSK_PEDDLER.ambient().get() : ModSounds.DUSK_PEDDLER.hurt().get();
	}
}
