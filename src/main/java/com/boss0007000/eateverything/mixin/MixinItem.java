package com.boss0007000.eateverything.mixin;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin targeting the base {@link Item} class to make every non-food item edible.
 *
 * <p>Four injection points are used:</p>
 * <ul>
 *   <li>{@code getUseDuration} – returns the standard 32-tick eating time.</li>
 *   <li>{@code getUseAnimation} – returns the EAT animation so the hand moves.</li>
 *   <li>{@code use} – starts the eating action when the player right-clicks.</li>
 *   <li>{@code finishUsingItem} – restores a small amount of hunger and consumes
 *       one item from the stack when the eating animation completes.</li>
 * </ul>
 *
 * <p>All injections are guarded by {@code !item.isEdible()} so vanilla food items
 * are completely unaffected.  Items that override {@code use()} in their own class
 * (e.g. Bow, Shield, BucketItem) will continue to use their own behaviour and
 * will not be intercepted here.</p>
 */
@Mixin(Item.class)
public class MixinItem {

    // --------------------------------------------------------------------- //
    // Eating duration – 32 ticks (same as a vanilla food item)
    // --------------------------------------------------------------------- //

    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void eatEverything_getUseDuration(ItemStack stack,
            CallbackInfoReturnable<Integer> cir) {
        Item self = (Item) (Object) this;
        if (!self.isEdible()) {
            cir.setReturnValue(32);
        }
    }

    // --------------------------------------------------------------------- //
    // Eating animation – play the hand-to-mouth EAT animation
    // --------------------------------------------------------------------- //

    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void eatEverything_getUseAnimation(ItemStack stack,
            CallbackInfoReturnable<UseAnim> cir) {
        Item self = (Item) (Object) this;
        if (!self.isEdible()) {
            cir.setReturnValue(UseAnim.EAT);
        }
    }

    // --------------------------------------------------------------------- //
    // Start eating – intercept right-click and begin the use animation.
    // We only override the result when the vanilla logic would return PASS
    // (i.e. the item has no other right-click behaviour of its own).
    // --------------------------------------------------------------------- //

    @Inject(method = "use", at = @At("RETURN"), cancellable = true)
    private void eatEverything_use(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        // Only intercept when the item has no dedicated use behaviour (PASS result)
        if (cir.getReturnValue().getResult() != InteractionResult.PASS) {
            return;
        }
        Item self = (Item) (Object) this;
        if (!self.isEdible()) {
            ItemStack stack = player.getItemInHand(hand);
            player.startUsingItem(hand);
            cir.setReturnValue(InteractionResultHolder.consume(stack));
        }
    }

    // --------------------------------------------------------------------- //
    // Finish eating – award nutrition and consume one item from the stack.
    // Non-food items give 2 food points (one drumstick) and a small
    // saturation boost so the effect is meaningful but not overpowered.
    // --------------------------------------------------------------------- //

    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
    private void eatEverything_finishUsingItem(ItemStack stack, Level level,
            LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        Item self = (Item) (Object) this;
        if (self.isEdible()) {
            // Leave vanilla food logic untouched
            return;
        }
        if (!(entity instanceof Player player)) {
            // Non-player entities simply have the stack consumed with no effect
            if (!entity.level().isClientSide()) {
                stack.shrink(1);
            }
            cir.setReturnValue(stack);
            return;
        }

        if (!level.isClientSide()) {
            // Restore one drumstick of hunger (foodLevel += 2) with light saturation
            player.getFoodData().eat(2, 0.1f);
        }

        // Consume one item (creative mode is not affected)
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        // Record the statistic so advancements / stat-tracking works correctly
        player.awardStat(Stats.ITEM_USED.get(self));

        cir.setReturnValue(stack);
    }
}
