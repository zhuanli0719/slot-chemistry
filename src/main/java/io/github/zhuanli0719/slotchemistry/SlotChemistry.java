package io.github.zhuanli0719.slotchemistry;

import java.io.IOException;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import static io.github.zhuanli0719.slotchemistry.ChemistryEngine.*;

public final class SlotChemistry implements ModInitializer {
    private final Map<ServerPlayer,ChemistryEngine> engines = new HashMap<>();
    private Config config;

    public void onInitialize() {
        try {
            config = Config.load(FabricLoader.getInstance().getConfigDir().resolve("slot_chemistry.json"));
        } catch (IOException | RuntimeException ex) {
            System.err.println("[SlotChemistry] " + ex);
            config = new Config();
            config.safeModeOnly = true;
        }
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            var players = server.getPlayerList().getPlayers();
            engines.keySet().removeIf(p -> !players.contains(p) || !p.isAlive() || p.isSpectator());
            for (var p : players) if (p.isAlive() && !p.isSpectator())
                tick(p, server.getTickCount());
        });
    }
    private void tick(ServerPlayer player, int now) {
        var engine = engines.computeIfAbsent(player, ignored -> new ChemistryEngine());
        var feedback = new Feedback();
        var slots = new Slot[36];
        engine.tick(now, config, player.isCreative(), () -> {
            for (int i=0; i<36; i++) {
                var stack = player.getInventory().getItem(i);
                if (!stack.isEmpty()) slots[i] = Materials.describe(player.level(),stack);
            }
            return slots;
        }, (index,expected) -> {
            var stack = player.getInventory().getItem(index);
            return !stack.isEmpty() && expected.components() == net.minecraft.world.item.ItemStack.hashItemAndComponents(stack);
        }, (pair,left) -> {
            feedback.warnings.merge(pair.rule(),left,Math::min);
        }, pair -> {
            if (Effects.apply(player,pair,slots)) feedback.done.add(pair.rule());
        });
        if (!feedback.warnings.isEmpty()) {
            Effects.sound(player,SoundEvents.CREEPER_PRIMED);
            int soonest = Collections.min(feedback.warnings.values());
            var names = Component.empty();
            for (var entry : feedback.warnings.entrySet()) {
                if (!names.getSiblings().isEmpty()) names.append(" / ");
                names.append(Component.translatable("slot_chemistry." + entry.getKey()));
                if (entry.getValue() != soonest) names.append(" (" + entry.getValue() + "s)");
            }
            player.sendOverlayMessage(Component.translatable("slot_chemistry.warning",names,soonest)
                .withStyle(ChatFormatting.RED));
        } else if (!feedback.done.isEmpty()) {
            var names = Component.empty();
            for (Rule rule : feedback.done) {
                if (!names.getSiblings().isEmpty()) names.append(" / ");
                names.append(Component.translatable("slot_chemistry." + rule));
            }
            player.sendOverlayMessage(Component.translatable("slot_chemistry.done",names)
                .withStyle(ChatFormatting.AQUA));
        }
    }
    private static final class Feedback {
        final EnumSet<Rule> done = EnumSet.noneOf(Rule.class);
        final EnumMap<Rule,Integer> warnings = new EnumMap<>(Rule.class);
    }
}
