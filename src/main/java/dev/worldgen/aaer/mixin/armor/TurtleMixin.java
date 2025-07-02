package dev.worldgen.aaer.mixin.armor;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Turtle.class)
public abstract class TurtleMixin extends Animal {
    protected TurtleMixin() {
        super(null, null);
    }


    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.BRUSH) && !this.isBaby()) {
            Level level = this.level();
            if (level instanceof ServerLevel serverLevel) {
                this.spawnAtLocation(serverLevel, new ItemStack(Items.TURTLE_SCUTE));
                this.gameEvent(GameEvent.ENTITY_INTERACT);
                this.playSound(SoundEvents.ARMADILLO_BRUSH);
            }

            stack.hurtAndBreak(16, player, getSlotForHand(hand));
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }
}
