package io.github.zhuanli0719.slotchemistry;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.*;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import static io.github.zhuanli0719.slotchemistry.ChemistryEngine.*;

final class Effects {
    private static final ExplosionDamageCalculator COSMETIC = new ExplosionDamageCalculator() {
        @Override public boolean shouldDamageEntity(Explosion explosion, Entity entity) { return false; }
        @Override public float getKnockbackMultiplier(Entity entity) { return 0; }
    };
    static void sound(ServerPlayer p, SoundEvent sound) {
        p.level().playSound(null,p.blockPosition(),sound,SoundSource.PLAYERS,0.5f,1);
    }
    private static void particles(ServerPlayer p, ParticleOptions particle) {
        p.level().sendParticles(particle,p.getX(),p.getY()+1,p.getZ(),14,0.3,0.4,0.3,0.04);
    }
    private static boolean unchanged(Inventory inv, Slot[] snapshot, int index) {
        var stack = inv.getItem(index);
        return !stack.isEmpty() && snapshot[index].components() == ItemStack.hashItemAndComponents(stack);
    }
    static boolean apply(ServerPlayer p, Pair pair, Slot[] snapshot) {
        Inventory inv = p.getInventory();
        if (!unchanged(inv,snapshot,pair.a()) || !unchanged(inv,snapshot,pair.b())
            || pair.seed() >= 0 && !unchanged(inv,snapshot,pair.seed())) return false;
        var a = inv.getItem(pair.a());
        var b = inv.getItem(pair.b());
        var level = p.level();
        String id = snapshot[pair.b()].id();
        switch (pair.rule()) {
            case pocket_smelt -> {
                if (!Materials.safeToSmelt(b)) return false;
                var input = new SingleRecipeInput(b);
                var result = level.recipeAccess().getRecipeFor(RecipeType.SMELTING,input,level)
                    .map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
                if (result.isEmpty() || !produce(inv,result.copyWithCount(1),b,1)) return false;
                particles(p,ParticleTypes.FLAME);
                sound(p,SoundEvents.LAVA_EXTINGUISH);
            }
            case wet_concrete -> {
                int n = Math.min(4,b.getCount());
                var output = new ItemStack(Materials.item(id.replace("_powder","")),n);
                if (!produce(inv,output,b,n)) return false;
                sound(p,SoundEvents.GENERIC_SPLASH);
            }
            case pocket_farm -> {
                var seeds = inv.getItem(pair.seed());
                if (!produce(inv,new ItemStack(Items.WHEAT),seeds,p.getRandom().nextBoolean()?1:0)) return false;
            }
            case craft_firework -> {
                var rocket = new ItemStack(Items.FIREWORK_ROCKET);
                rocket.set(DataComponents.FIREWORKS,new Fireworks(1,List.of()));
                if (a.getCount() == 1) {
                    if (!produce(inv,rocket,a,1)) return false;
                    b.shrink(1);
                } else {
                    if (!produce(inv,rocket,b,1)) return false;
                    a.shrink(1);
                }
            }
            case bone_bloom -> {
                String log = Materials.log(id);
                if (!produce(inv,log == null ? b.copyWithCount(1) : new ItemStack(Materials.item(log),2),a,1))
                    return false;
            }
            case ice_chill -> {
                if (inv.getFreeSlot() < 0 || !produce(inv,new ItemStack(Items.ICE),a,0)) return false;
            }
            case pocket_tnt -> {
                a.shrink(1);
                level.explode(p,null,COSMETIC,p.position(),1.2f,false,Level.ExplosionInteraction.NONE);
                p.push(0,0.65,0);
                p.connection.send(new ClientboundSetEntityMotionPacket(p));
                p.hurtServer(level,level.damageSources().explosion(null,null),4.0f);
            }
            case ender_warp -> {
                if (!warp(p)) return false;
                a.shrink(1);
            }
            case melt_ice -> {
                b.shrink(1);
                particles(p,ParticleTypes.CLOUD);
                sound(p,SoundEvents.FIRE_EXTINGUISH);
            }
            case static_shock -> {
                p.hurtServer(level,level.damageSources().magic(),1.0f);
                p.addEffect(new MobEffectInstance(MobEffects.SPEED,40,1));
                particles(p,ParticleTypes.ELECTRIC_SPARK);
                sound(p,SoundEvents.LIGHTNING_BOLT_THUNDER);
            }
        }
        inv.setChanged();
        return true;
    }
    // Reserve enough room before consuming anything, including the released input slot.
    private static boolean produce(Inventory inv, ItemStack out, ItemStack input, int cost) {
        if (out.isEmpty()) return false;
        if (inv.getFreeSlot() < 0 && cost < input.getCount()) {
            int room = 0;
            for (int i=0;i<36;i++) {
                var current = inv.getItem(i);
                if (ItemStack.isSameItemSameComponents(current,out))
                    room += current.getMaxStackSize()-current.getCount();
            }
            if (room < out.getCount()) return false;
        }
        input.shrink(cost);
        inv.add(out);
        return true;
    }
    private static boolean warp(ServerPlayer p) {
        var level = p.level();
        var origin = p.blockPosition();
        var targets = new ArrayList<BlockPos>();
        for (int x=-8;x<=8;x++) for (int z=-8;z<=8;z++) {
            if (x*x+z*z > 81 || x*x+z*z < 9) continue;
            for (int y=-3;y<=3;y++) {
                var pos = origin.offset(x,y,z);
                double d = p.distanceToSqr(pos.getX()+0.5,pos.getY(),pos.getZ()+0.5);
                if (d<16 || d>64 || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) continue;
                var floor = level.getBlockState(pos.below());
                if (floor.isCollisionShapeFullBlock(level,pos.below()) && !floor.is(Blocks.MAGMA_BLOCK)
                    && !floor.is(Blocks.CACTUS) && floor.getFluidState().isEmpty()) targets.add(pos);
            }
        }
        if (targets.isEmpty()) return false;
        var dest = targets.get(p.getRandom().nextInt(targets.size()));
        particles(p,ParticleTypes.PORTAL);
        p.teleportTo(dest.getX()+0.5,dest.getY(),dest.getZ()+0.5);
        sound(p,SoundEvents.ENDERMAN_TELEPORT);
        particles(p,ParticleTypes.PORTAL);
        return true;
    }
}
