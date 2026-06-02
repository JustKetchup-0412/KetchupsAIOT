package com.justketchup.ketchupsaiot.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

// EN: Every vanilla tool class comes with baggage.
// Making a universal tool ended up being easier than fighting inheritance.
// ZH: 继承任何一个特定的原版工具类都会导致另外几种工具的功能受影响（或者我不知道可以用某种更好的办法实现），
// 所以这边只能进行一个超绝手写，自己做一个全能工具类出来。
public class AiotItem extends TieredItem {

    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    private static final float COBWEB_DESTROY_SPEED = 15.0F;
    private static final float SWORD_EFFICIENT_SPEED = 1.5F;
    private static final float DEFAULT_DESTROY_SPEED = 1.0F;

    private static final Set<ToolAction> ALL_ACTIONS = Set.of(
            ToolActions.SWORD_SWEEP, ToolActions.SWORD_DIG,
            ToolActions.PICKAXE_DIG,
            ToolActions.AXE_DIG, ToolActions.AXE_STRIP, ToolActions.AXE_WAX_OFF, ToolActions.AXE_SCRAPE,
            ToolActions.SHOVEL_DIG, ToolActions.SHOVEL_FLATTEN,
            ToolActions.HOE_DIG, ToolActions.HOE_TILL
    );

    public AiotItem(Tier tier, int durability, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, properties.durability(durability));
        
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Tool modifier", attackDamage, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Tool modifier", attackSpeed, AttributeModifier.Operation.ADDITION));
        this.defaultModifiers = builder.build();
    }

    @Override
    public @NotNull Multimap<Attribute, AttributeModifier> getAttributeModifiers(@NotNull EquipmentSlot slot, @NotNull ItemStack stack) {
        return slot == EquipmentSlot.MAINHAND ? this.defaultModifiers : super.getAttributeModifiers(slot, stack);
    }

    @Override
    public int getEnchantmentValue() {
        return this.getTier().getEnchantmentValue();
    }

    // EN: Sword enchants, tool enchants, breakable enchants.
    // The question was "can I enchant this with that?"
    // ZH: 全能工具可以使用剑类、工具类以及通用类附魔，这得花不少经验值，先生。
    @Override
    public boolean canApplyAtEnchantingTable(@NotNull ItemStack stack, @NotNull Enchantment enchantment) {
        EnchantmentCategory category = enchantment.category;
        return category == EnchantmentCategory.WEAPON ||
                category == EnchantmentCategory.DIGGER ||
                category == EnchantmentCategory.BREAKABLE;
    }

    @Override
    public boolean isCorrectToolForDrops(@NotNull ItemStack stack, @NotNull BlockState state) {
        if (!state.requiresCorrectToolForDrops()) return true;

        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) ||
                state.is(BlockTags.MINEABLE_WITH_AXE) ||
                state.is(BlockTags.MINEABLE_WITH_SHOVEL) ||
                state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return TierSortingRegistry.isCorrectTierForDrops(this.getTier(), state);
        }

        return state.is(Blocks.COBWEB) || state.is(Blocks.BAMBOO);
    }

    @Override
    public float getDestroySpeed(@NotNull ItemStack stack, @NotNull BlockState state) {
        if (state.is(Blocks.COBWEB)) return COBWEB_DESTROY_SPEED;

        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) ||
                state.is(BlockTags.MINEABLE_WITH_AXE) ||
                state.is(BlockTags.MINEABLE_WITH_SHOVEL) ||
                state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return this.getTier().getSpeed();
        }

        if (state.is(BlockTags.SWORD_EFFICIENT)) return SWORD_EFFICIENT_SPEED;

        return DEFAULT_DESTROY_SPEED;
    }

    @Override
    public boolean canPerformAction(@NotNull ItemStack stack, @NotNull ToolAction toolAction) {
        return ALL_ACTIONS.contains(toolAction) || super.canPerformAction(stack, toolAction);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        BlockState state = level.getBlockState(pos);

        if (player == null) return InteractionResult.PASS;

        BlockState strippedState = state.getToolModifiedState(context, ToolActions.AXE_STRIP, false);
        if (strippedState != null) {
            return applyBlockChange(context, player, strippedState, SoundEvents.AXE_STRIP, Items.IRON_AXE, null);
        }

        BlockState unwaxedState = state.getToolModifiedState(context, ToolActions.AXE_WAX_OFF, false);
        if (unwaxedState != null) {
            return applyBlockChange(context, player, unwaxedState, SoundEvents.AXE_WAX_OFF, Items.IRON_AXE, ParticleTypes.WAX_OFF);
        }

        BlockState scrapedState = state.getToolModifiedState(context, ToolActions.AXE_SCRAPE, false);
        if (scrapedState != null) {
            return applyBlockChange(context, player, scrapedState, SoundEvents.AXE_SCRAPE, Items.IRON_AXE, ParticleTypes.SCRAPE);
        }

        // EN: Use sneak to till; regular right-clicks are already crowded enough.
        // Also, hoes can turn dirt paths back into farmland, AIOT should know that trick too.
        // Farmers deserve nice things too =D.
        // ZH: 把锄地拆到潜行时右键这里，因为正常状态下的右键要给铲子和斧头的功能用，
        // 冷知识，土径其实可以用锄头右键变成耕地，全能工具当然也能这么做！老农民们不用担心全能工具的右键用错了。
        if (player.isCrouching()) {
            BlockState tilledState = state.getToolModifiedState(context, ToolActions.HOE_TILL, false);
            if (tilledState != null) {
                if (!tilledState.is(Blocks.FARMLAND) || level.getBlockState(pos.above()).isAir()) {
                    return applyBlockChange(context, player, tilledState, SoundEvents.HOE_TILL, Items.IRON_HOE, null);
                }
            }
        } else {
            // EN: Mojang says shovels can't do this from below.Don't ask me, I'm just following the rules.
            // Of course, you should check out the Wiki.
            // ZH: 我不明白为什么ojng要设定铲子不能对着方块底部互动，而我实测锄头斧头对着任意面都行，
            // 但原版都这样了，那我照着写就完了呗，详见以下Wiki页面。
            // https://minecraft.wiki/w/Shovel#Usage
            if (context.getClickedFace() != Direction.DOWN) {
                BlockState pathState = state.getToolModifiedState(context, ToolActions.SHOVEL_FLATTEN, false);
                if (pathState != null && level.getBlockState(pos.above()).isAir()) {
                    return applyBlockChange(context, player, pathState, SoundEvents.SHOVEL_FLATTEN, Items.IRON_SHOVEL, null);
                }

                if (state.getBlock() instanceof CampfireBlock && state.hasProperty(CampfireBlock.LIT) && state.getValue(CampfireBlock.LIT)) {
                    if (!level.isClientSide()) {
                        level.levelEvent(null, 1009, pos, 0);
                    }
                    CampfireBlock.dowse(player, level, pos, state);
                    BlockState unlitState = state.setValue(CampfireBlock.LIT, false);
                    level.setBlock(pos, unlitState, 11);
                    context.getItemInHand().hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(context.getHand()));
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }

        return InteractionResult.PASS;
    }

    private InteractionResult applyBlockChange(UseOnContext context, @NotNull Player player, BlockState newState, net.minecraft.sounds.SoundEvent sound, @Nullable Item mockItem, @Nullable ParticleOptions particle) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack actualStack = context.getItemInHand();

        // EN: Nothing to see here, definitely a real vanilla tool.
        // ZH: 成就系统判定太严格了，当初没继承 AxeItem 导致现在除蜡不给成就，这边直接通过外部注册单例生成假工具骗一下系统。
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack triggerStack = mockItem != null ? mockItem.getDefaultInstance() : actualStack;
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, triggerStack);
        }

        level.setBlock(pos, newState, 11);
        level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);

        if (particle != null && level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 30, 0.3, 0.3, 0.3, 0.1);
        }

        actualStack.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(context.getHand()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        EquipmentSlot slot = attacker.getMainHandItem() == stack ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        stack.hurtAndBreak(1, attacker, (p) -> p.broadcastBreakEvent(slot));
        return true;
    }

    @Override
    public boolean mineBlock(@NotNull ItemStack stack, @NotNull Level level, @NotNull BlockState state, @NotNull BlockPos pos, @NotNull LivingEntity miner) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
            EquipmentSlot slot = miner.getMainHandItem() == stack ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            stack.hurtAndBreak(1, miner, (p) -> p.broadcastBreakEvent(slot));
        }
        return true;
    }
}
