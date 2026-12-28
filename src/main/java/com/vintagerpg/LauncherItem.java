package com.vintagerpg;

import com.vintagerpg.client.LauncherClientExtensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.List;
import java.util.function.Consumer;

public class LauncherItem extends Item {
    public static final int RELOAD_TICKS = 50;
    private static final String LOADED = "Loaded";

    public LauncherItem(Properties properties) {
        super(properties);
    }

    public static boolean isLoaded(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().getBoolean(LOADED);
    }

    public static void setLoaded(ItemStack stack, boolean value) {
        stack.getOrCreateTag().putBoolean(LOADED, value);
    }

    public static int countRockets(Player player) {
        int total = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(VintageRpg.ROCKET.get())) total += s.getCount();
        }
        return total;
    }

    private static void takeRocket(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.is(VintageRpg.ROCKET.get())) {
                s.shrink(1);
                return;
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (isLoaded(stack)) {
            // выстрел на ЛКМ, ПКМ только заряжает
            return InteractionResultHolder.fail(stack);
        }
        if (player.getAbilities().instabuild || countRockets(player) > 0) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        play(level, player, VintageRpg.EMPTY.get(), 1.0F);
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.fail(stack);
    }

    /** Вызывается на сервере по нажатию ЛКМ. */
    public void tryFire(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() != this || player.isSpectator() || !player.isAlive() || !isLoaded(stack)
                || player.getCooldowns().isOnCooldown(this)) return;

        Level level = player.level();
        ServerLevel server = player.serverLevel();
        Vec3 look = player.getLookAngle();
        RocketEntity rocket = new RocketEntity(level, player);
        rocket.shoot(look.x, look.y, look.z, 1.8F, 0.2F);
        level.addFreshEntity(rocket);
        setLoaded(stack, false);

        // дым из сопла позади стрелка и у дульного среза
        Vec3 eye = player.getEyePosition();
        Vec3 back = eye.subtract(look.scale(1.6));
        server.sendParticles(ParticleTypes.LARGE_SMOKE, back.x, back.y - 0.2, back.z, 30, 0.25, 0.2, 0.25, 0.08);
        server.sendParticles(ParticleTypes.FLAME, back.x, back.y - 0.2, back.z, 15, 0.1, 0.1, 0.1, 0.1);
        Vec3 front = eye.add(look.scale(1.8));
        server.sendParticles(ParticleTypes.CLOUD, front.x, front.y - 0.2, front.z, 8, 0.15, 0.15, 0.15, 0.02);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                VintageRpg.SHOOT.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
        player.getCooldowns().addCooldown(this, 20);
    }

    // не ломать блоки левой кнопкой с гранатомётом в руке
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide || !(entity instanceof Player player) || isLoaded(stack)) return;
        int elapsed = getUseDuration(stack) - remaining;
        if (elapsed == 1) {
            playForAll(level, player, VintageRpg.RELOAD_START.get());
        } else if (elapsed == RELOAD_TICKS / 2) {
            playForAll(level, player, VintageRpg.RELOAD_INSERT.get());
        } else if (elapsed >= RELOAD_TICKS) {
            if (!player.getAbilities().instabuild) {
                if (countRockets(player) == 0) return;
                takeRocket(player);
            }
            setLoaded(stack, true);
            playForAll(level, player, VintageRpg.RELOAD_LOCK.get());
        }
    }

    private static void play(Level level, Player player, SoundEvent sound, float volume) {
        // с игроком в первом аргументе: сам стрелок слышит звук сразу на клиенте
        level.playSound(player, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, 1.0F);
    }

    private static void playForAll(Level level, Player player, SoundEvent sound) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    // удерживать долго: после зарядки выстрел происходит только по новому нажатию
    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(isLoaded(stack) ? "tooltip.vintagerpg.loaded" : "tooltip.vintagerpg.empty"));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new LauncherClientExtensions());
    }
}
