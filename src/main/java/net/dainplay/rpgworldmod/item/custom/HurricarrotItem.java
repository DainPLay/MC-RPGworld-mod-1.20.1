package net.dainplay.rpgworldmod.item.custom;

import net.dainplay.rpgworldmod.enchantment.ModEnchantments;
import net.dainplay.rpgworldmod.entity.projectile.ThrownHurricarrot;
import net.dainplay.rpgworldmod.sounds.RPGSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Vanishable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.util.List;

public class HurricarrotItem extends Item implements Vanishable, RPGtooltip {

    public HurricarrotItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return;

        int chargeTime = this.getUseDuration(stack) - timeLeft;
        if (chargeTime < 10) return; 

        if (!level.isClientSide) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));

            ThrownHurricarrot projectile = new ThrownHurricarrot(level, player, stack);
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);

            if (player.getAbilities().instabuild) {
                projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }

            level.addFreshEntity(projectile);
            level.playSound((Player) null, projectile, RPGSounds.HURRICARROT_THROW.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

            if (!player.getAbilities().instabuild) {
                player.getInventory().removeItem(stack);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(net.dainplay.rpgworldmod.item.ModItems.COILCARROT.get()) || super.isValidRepairItem(stack, repair);
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }


    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return (enchantment == ModEnchantments.COLLECTION.get() ||
                enchantment == Enchantments.UNBREAKING ||
                enchantment == Enchantments.MOB_LOOTING ||
                enchantment == ModEnchantments.APPETITE.get() ||
                enchantment == ModEnchantments.TARGETING.get() ||
                super.canApplyAtEnchantingTable(stack, enchantment));
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return (EnchantmentHelper.getEnchantments(book).containsKey(ModEnchantments.COLLECTION.get()) ||
                EnchantmentHelper.getEnchantments(book).containsKey(Enchantments.UNBREAKING) ||
                EnchantmentHelper.getEnchantments(book).containsKey(Enchantments.MOB_LOOTING) ||
                EnchantmentHelper.getEnchantments(book).containsKey(ModEnchantments.APPETITE.get()) ||
                EnchantmentHelper.getEnchantments(book).containsKey(ModEnchantments.TARGETING.get()) ||
                EnchantmentHelper.getEnchantments(book).containsKey(Enchantments.MENDING) ||
                super.isBookEnchantable(stack, book));
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientRPGtooltipHandler.appendHoverText(pStack, pLevel, pTooltip, pFlag, this)
        );
    }
}