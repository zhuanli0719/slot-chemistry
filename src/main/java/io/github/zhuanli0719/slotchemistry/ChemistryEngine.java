package io.github.zhuanli0719.slotchemistry;

import java.util.*;
import java.util.function.*;

final class ChemistryEngine {
    enum Rule {
        pocket_smelt(3), wet_concrete(1), pocket_farm(6), craft_firework(2), bone_bloom(3), ice_chill(5),
        pocket_tnt(), ender_warp(), melt_ice(), static_shock();
        final int ticks;
        final boolean danger;
        Rule(int seconds) { ticks = seconds * 20; danger = false; }
        Rule() { ticks = 60; danger = true; }
    }
    record Slot(String id, boolean smelt, boolean plant, int components) {}
    record Pair(Rule rule, int a, int b, int seed) {}
    record Timer(Slot a, Slot b, Slot seed, int start, int lastWarning) {}
    private final Map<Pair, Timer> timers = new LinkedHashMap<>();
    private int nextScan;
    void tick(int now, Config config, boolean creative, Supplier<Slot[]> read, BiPredicate<Integer,Slot> present,
              BiConsumer<Pair,Integer> warn, Consumer<Pair> finish) {
        // Only revalidate occupied reaction slots between discovery scans.
        timers.entrySet().removeIf(e -> {
            Pair p = e.getKey();
            Timer t = e.getValue();
            return !config.allows(p.rule, creative) || !present.test(p.a,t.a) || !present.test(p.b,t.b)
                || (p.seed >= 0 && !present.test(p.seed,t.seed));
        });
        boolean discover = now >= nextScan;
        if (!discover && timers.values().stream().noneMatch(t -> (now - t.start) % 20 == 0)) return;
        Slot[] slots = read.get();
        if (discover) {
            nextScan = now + config.scanIntervalTicks;
            for (int a = 0; a < 36; a++) {
                if (slots[a] == null) continue;
                for (int b : SlotGrid.NEAR[a]) {
                    if (slots[b] == null) continue;
                    Rule rule = match(slots[a].id, slots[b]);
                    if (rule == null || !config.allows(rule, creative)) continue;
                    if (rule == Rule.pocket_farm) {
                        for (int s : SlotGrid.NEAR[b])
                            if (slots[s] != null && slots[s].id.equals("wheat_seeds"))
                                start(new Pair(rule,a,b,s), slots, now);
                    } else start(new Pair(rule,a,b,-1), slots, now);
                }
            }
        }
        timers.entrySet().removeIf(entry -> {
            Pair p = entry.getKey();
            Timer t = entry.getValue();
            if (!config.allows(p.rule, creative) || !same(t,p,slots)) return true;
            int left = p.rule.ticks - (now - t.start);
            if (left <= 0) {
                finish.accept(p);
                // Rediscover on the following scan for a fresh danger countdown.
                if (p.rule.danger) return true;
                entry.setValue(new Timer(t.a,t.b,t.seed,now,0));
            } else if (p.rule.danger && t.lastWarning != (left+19)/20) {
                int seconds = (left+19)/20;
                warn.accept(p,seconds);
                entry.setValue(new Timer(t.a,t.b,t.seed,t.start,seconds));
            }
            return false;
        });
    }
    private static boolean same(Timer t, Pair p, Slot[] slots) {
        return t.a.equals(slots[p.a]) && t.b.equals(slots[p.b])
            && (p.seed < 0 || t.seed.equals(slots[p.seed]));
    }
    private void start(Pair p, Slot[] slots, int now) {
        Timer old = timers.get(p);
        if (old == null || !same(old,p,slots))
            timers.put(p,new Timer(slots[p.a],slots[p.b],p.seed < 0 ? null : slots[p.seed],now,0));
    }
    private static Rule match(String a, Slot b) {
        String id = b.id;
        return switch (a) {
            case "lava_bucket" -> id.equals("ice") ? Rule.melt_ice : b.smelt ? Rule.pocket_smelt : null;
            case "torch" -> id.equals("ice") ? Rule.melt_ice : null;
            case "water_bucket" -> id.equals("dirt") ? Rule.pocket_farm :
                id.endsWith("_concrete_powder") ? Rule.wet_concrete : null;
            case "gunpowder" -> id.equals("paper") ? Rule.craft_firework : null;
            case "bone_meal" -> b.plant ? Rule.bone_bloom : null;
            case "blue_ice" -> id.equals("water_bucket") ? Rule.ice_chill : null;
            case "tnt" -> Set.of("flint_and_steel","torch","lava_bucket").contains(id) ? Rule.pocket_tnt : null;
            case "ender_pearl" -> id.equals("blaze_powder") ? Rule.ender_warp : null;
            case "redstone" -> id.equals("copper_ingot") || id.equals("lightning_rod") ? Rule.static_shock : null;
            default -> null;
        };
    }
}
