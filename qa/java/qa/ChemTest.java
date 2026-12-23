package qa;

import io.github.zhuanli0719.slotchemistry.Materials;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.InteractionHand;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.core.component.DataComponents;
import static net.minecraft.world.item.Items.*;

public class ChemTest implements FabricClientGameTest {
    private static Item lookup(String name) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(name));
    }
    private static final Item RED_CONCRETE = lookup("red_concrete");
    private static final Item RED_CONCRETE_POWDER = lookup("red_concrete_powder");
    private static void put(Inventory inv,int i, Item item, int count) {
        inv.setItem(i,new ItemStack(item,count));
    }
    private static void check(boolean ok,String label) {
        if (!ok) throw new AssertionError(label);
        System.out.println("CHEM_PASS " + label);
    }
    private static void waitTicks(TestServerContext server,int ticks) {
        int start = server.computeOnServer(s -> s.getTickCount());
        server.waitFor(s -> s.getTickCount()-start >= ticks,ticks+160);
    }
    private static void edges(TestServerContext server) {
        server.runOnServer(s -> {
            var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
            inv.clearContent();
            for (int i=0;i<36;i++) put(inv,i,STONE,64);
            put(inv,9,LAVA_BUCKET,1);
            put(inv,10,RAW_IRON,2);
            put(inv,12,WATER_BUCKET,1);
            put(inv,13,BLUE_ICE,1);
            put(inv,14,ICE,1);
            put(inv,16,GUNPOWDER,2);
            put(inv,17,PAPER,2);
            // Leave at least two after the first merge: spending a final unit
            // would legitimately release a slot for a second batch.
            put(inv,27,BONE_MEAL,3);
            put(inv,28,BIRCH_SAPLING,1);
            put(inv,29,BIRCH_LOG,63);
        });
        waitTicks(server,125);
        server.runOnServer(s -> {
            var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
            check(inv.getFreeSlot()<0 && inv.countItem(RAW_IRON)==2 && inv.countItem(IRON_INGOT)==0,
                "full no smelting loss");
            check(inv.countItem(ICE)==1,"full no free ice even with stack space");
            check(inv.countItem(GUNPOWDER)==2 && inv.countItem(PAPER)==2,"full no firework loss");
            check(inv.countItem(BIRCH_LOG)==63 && inv.countItem(BONE_MEAL)==3,"full no partial output");
            put(inv,10,RAW_IRON,1);
            put(inv,29,BIRCH_LOG,62);
            put(inv,17,PAPER,1);
        });
        waitTicks(server,70);
        server.runOnServer(s -> {
            var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
            check(inv.getFreeSlot()<0 && inv.countItem(IRON_INGOT)==1 && inv.countItem(RAW_IRON)==0,
                "full reuse last input slot");
            check(inv.countItem(BIRCH_LOG)==64 && inv.countItem(BONE_MEAL)==2,
                "full exact merge logs="+inv.countItem(BIRCH_LOG)+" meal="+inv.countItem(BONE_MEAL)
                +" max="+inv.getItem(29).getMaxStackSize()+" saplings="+inv.countItem(BIRCH_SAPLING));
            check(inv.countItem(FIREWORK_ROCKET)==1 && inv.countItem(GUNPOWDER)==1,"full reuse second input");
            inv.clearContent();
            put(inv,9,PAPER,1);
            put(inv,10,GUNPOWDER,1);
            put(inv,11,PAPER,1);
            put(inv,14,RAW_IRON,1);
            put(inv,15,LAVA_BUCKET,1);
            put(inv,16,RAW_IRON,1);
            put(inv,27,TORCH,1);
            put(inv,28,ICE,1);
            put(inv,29,TORCH,1);
        });
        waitTicks(server,90);
        server.runOnServer(s -> {
            var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
            check(inv.countItem(FIREWORK_ROCKET)==1 && inv.countItem(PAPER)==1 && inv.countItem(GUNPOWDER)==0,
                "one shared reagent only one rocket");
            check(inv.countItem(IRON_INGOT)==2 && inv.countItem(LAVA_BUCKET)==1,"shared catalyst two outputs");
            check(inv.countItem(ICE)==0 && inv.countItem(TORCH)==2,"shared ice consumed once");
            inv.clearContent();
            put(inv,9,TNT,1);
            put(inv,10,TORCH,1);
            put(inv,11,ICE,1);
            put(inv,13,ENDER_PEARL,1);
            put(inv,14,BLAZE_POWDER,1);
            put(inv,16,REDSTONE,1);
            put(inv,17,COPPER_INGOT,1);
        });
        waitTicks(server,32);
        server.runOnServer(s -> {
            var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
            for(int i : new int[]{10,14,17}) inv.setItem(i,ItemStack.EMPTY);
        });
        waitTicks(server,2);
        server.runOnServer(s -> {
            var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
            put(inv,10,TORCH,1);
            put(inv,14,BLAZE_POWDER,1);
            put(inv,17,COPPER_INGOT,1);
        });
        waitTicks(server,48);
        server.runOnServer(s -> {
            var p = s.getPlayerList().getPlayers().getFirst();
            var inv = p.getInventory();
            check(inv.countItem(TNT)==1 && inv.countItem(ICE)==1 && inv.countItem(ENDER_PEARL)==1
                && p.getHealth()==20 && !p.hasEffect(net.minecraft.world.effect.MobEffects.SPEED),
                "brief interruption cancels all four original deadlines");
            inv.clearContent();
        });
    }
    private static void protections(TestServerContext server) {
        server.runOnServer(s -> {
            var p = s.getPlayerList().getPlayers().getFirst();
            var inv = p.getInventory();
            inv.clearContent();
            put(inv,9,IRON_PICKAXE,1);
            put(inv,10,LAVA_BUCKET,1);
            put(inv,11,IRON_CHESTPLATE,1);
            put(inv,19,RAW_IRON,1);
            inv.getItem(19).enchant(s.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.UNBREAKING),1);
            put(inv,15,BONE_MEAL,1);
            put(inv,16,WITHER_ROSE,1);
            check(!Materials.participates(p.level(),inv.getItem(9))
                && !Materials.participates(p.level(),inv.getItem(11))
                && !Materials.participates(p.level(),inv.getItem(19))
                && !Materials.participates(p.level(),inv.getItem(16)),"protected items excluded from tooltip");
        });
        waitTicks(server,100);
        server.runOnServer(s -> {
            var p = s.getPlayerList().getPlayers().getFirst();
            var inv = p.getInventory();
            check(inv.countItem(IRON_PICKAXE)==1 && inv.countItem(IRON_CHESTPLATE)==1
                && inv.countItem(IRON_NUGGET)==0,"tool and armor not smelted");
            check(inv.getItem(19).getItem()==RAW_IRON && inv.getItem(19).isEnchanted()
                && inv.countItem(IRON_INGOT)==0,"enchanted raw iron not smelted");
            check(inv.countItem(BONE_MEAL)==1 && inv.countItem(WITHER_ROSE)==1,"wither rose not cloned");
            inv.clearContent();
            p.setGameMode(GameType.CREATIVE);
            check(p.isCreative(),"creative mode active");
            put(inv,9,TNT,1);
            put(inv,10,TORCH,1);
            put(inv,11,ICE,1);
            put(inv,13,ENDER_PEARL,1);
            put(inv,14,BLAZE_POWDER,1);
            put(inv,16,REDSTONE,1);
            put(inv,17,COPPER_INGOT,1);
            put(inv,27,GUNPOWDER,1);
            put(inv,0,PAPER,1);
        });
        waitTicks(server,100);
        server.runOnServer(s -> {
            var p = s.getPlayerList().getPlayers().getFirst();
            var inv = p.getInventory();
            check(inv.countItem(TNT)==1 && inv.countItem(ICE)==1 && inv.countItem(ENDER_PEARL)==1
                && !p.hasEffect(net.minecraft.world.effect.MobEffects.SPEED),"creative suppresses all hazards");
            check(inv.countItem(FIREWORK_ROCKET)==1,"creative keeps utility");
            inv.clearContent();
            p.setGameMode(GameType.SURVIVAL);
        });
    }
    public void runTest(ClientGameTestContext ctx) {
        try (var world = ctx.worldBuilder().create()) {
            world.getConnection().waitForChunksDownload();
            var server = world.getServer();
            server.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                p.setGameMode(GameType.SURVIVAL);
                check(!p.isCreative() && !p.isSpectator(),"survival baseline");
            });
            if (Boolean.getBoolean("chem.safeQA")) {
                var origin = server.computeOnServer(s -> {
                    var p = s.getPlayerList().getPlayers().getFirst();
                    var inv = p.getInventory();
                    inv.clearContent();
                    p.setHealth(20);
                    p.getFoodData().setFoodLevel(14);
                    put(inv,9,TNT,1);
                    put(inv,10,TORCH,1);
                    put(inv,11,ICE,1);
                    put(inv,13,ENDER_PEARL,1);
                    put(inv,14,BLAZE_POWDER,1);
                    put(inv,16,REDSTONE,1);
                    put(inv,17,COPPER_INGOT,1);
                    put(inv,27,GUNPOWDER,1);
                    put(inv,0,PAPER,1);
                    return p.position();
                });
                waitTicks(server,125);
                server.runOnServer(s -> {
                    var p = s.getPlayerList().getPlayers().getFirst();
                    var inv = p.getInventory();
                    check(inv.countItem(TNT)==1 && inv.countItem(ICE)==1,"safe TNT and melt disabled");
                    check(inv.countItem(ENDER_PEARL)==1 && p.position().distanceTo(origin)<1,"safe warp disabled");
                    check(p.getHealth()==20 && !p.hasEffect(net.minecraft.world.effect.MobEffects.SPEED),"safe shock disabled");
                    check(inv.countItem(FIREWORK_ROCKET)==1,"safe useful recipe enabled");
                });
                return;
            }
            protections(server);
            edges(server);
            server.runOnServer(s -> {
                var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
                inv.clearContent();
                put(inv,9,LAVA_BUCKET,1);
                put(inv,10,RAW_IRON,1);
                put(inv,12,WATER_BUCKET,1);
                put(inv,13,RED_CONCRETE_POWDER,4);
                put(inv,21,DIRT,1);
                put(inv,22,WHEAT_SEEDS,1);
                put(inv,11,BLUE_ICE,1);
                put(inv,27,GUNPOWDER,1);
                put(inv,0,PAPER,1);
                put(inv,16,BONE_MEAL,1);
                put(inv,17,BIRCH_SAPLING,1);
                put(inv,6,TORCH,1);
                put(inv,7,ICE,1);
            });
            server.waitFor(s -> s.getPlayerList().getPlayers().getFirst().getInventory().countItem(WHEAT)>0,300);
            server.runOnServer(s -> {
                var inv = s.getPlayerList().getPlayers().getFirst().getInventory();
                check(inv.countItem(IRON_INGOT)==1 && inv.countItem(LAVA_BUCKET)==1,"smelt");
                check(inv.countItem(RED_CONCRETE)==4,"concrete");
                check(inv.countItem(WHEAT)==1 && inv.countItem(DIRT)==1,"farm");
                check(inv.countItem(BIRCH_LOG)==2 && inv.countItem(BONE_MEAL)==0,"bloom");
                check(inv.countItem(ICE)==1 && inv.getItem(7).getItem()!=ICE,"chill and melt");
                boolean rocket=false;
                for(int i=0;i<36;i++) {
                    var stack=inv.getItem(i);
                    if(stack.getItem()==FIREWORK_ROCKET) rocket=stack.get(DataComponents.FIREWORKS).flightDuration()==1;
                }
                check(rocket && inv.countItem(PAPER)==0 && inv.countItem(GUNPOWDER)==0,"rocket across hotbar");
            });
            ctx.waitFor(mc -> mc.player != null && mc.player.getInventory().countItem(WHEAT)==1,100);
            ctx.runOnClient(mc -> check(Materials.participates(mc.level,new ItemStack(RAW_IRON)),"client smelting tooltip eligibility"));
            var origin = server.computeOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                var inv = p.getInventory();
                inv.clearContent();
                put(inv,9,ENDER_PEARL,1);
                put(inv,10,BLAZE_POWDER,1);
                return p.position();
            });
            server.waitFor(s -> s.getPlayerList().getPlayers().getFirst().getInventory().countItem(ENDER_PEARL)==0,160);
            server.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                double distance = p.position().distanceTo(origin);
                check(distance>=4 && distance<=8 && !p.level().isEmptyBlock(p.blockPosition().below()),"warp");
                var inv = p.getInventory();
                inv.clearContent();
                p.setHealth(20);
                p.getFoodData().setFoodLevel(14);
                put(inv,9,TNT,1);
                put(inv,10,TORCH,1);
            });
            server.waitFor(s -> s.getPlayerList().getPlayers().getFirst().getInventory().countItem(TNT)==0,160);
            server.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                var inv = p.getInventory();
                check(p.getHealth()==16 && inv.countItem(TORCH)==1 && p.getLastDamageSource()!=null,
                    "TNT vanilla damage hp="+p.getHealth());
                inv.clearContent();
                put(inv,15,REDSTONE,1);
                put(inv,16,COPPER_INGOT,1);
            });
            server.waitFor(s -> s.getPlayerList().getPlayers().getFirst()
                .hasEffect(net.minecraft.world.effect.MobEffects.SPEED),160);
            server.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                var inv = p.getInventory();
                check(p.getHealth()==15 && p.getLastDamageSource()!=null,"shock vanilla damage hp="+p.getHealth());
                var speed=p.getEffect(net.minecraft.world.effect.MobEffects.SPEED);
                check(speed!=null && speed.getAmplifier()==1 && inv.countItem(REDSTONE)==1
                    && inv.countItem(COPPER_INGOT)==1,"speed II and retained catalysts");
                inv.clearContent();
                p.setHealth(1);
                p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(TOTEM_OF_UNDYING));
                put(inv,9,TNT,1);
                put(inv,10,TORCH,1);
            });
            server.waitFor(s -> s.getPlayerList().getPlayers().getFirst().getInventory().countItem(TNT)==0,160);
            server.runOnServer(s -> {
                var p = s.getPlayerList().getPlayers().getFirst();
                check(p.isAlive() && p.getHealth()>0 && p.getOffhandItem().isEmpty()
                    && p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION),"lethal TNT activates totem");
            });
        }
    }
}
