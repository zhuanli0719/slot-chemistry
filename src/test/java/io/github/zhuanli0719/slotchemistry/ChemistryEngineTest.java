package io.github.zhuanli0719.slotchemistry;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import static io.github.zhuanli0719.slotchemistry.ChemistryEngine.*;

class ChemistryEngineTest {
    final ChemistryEngine engine = new ChemistryEngine();
    final Config config = new Config();
    final Slot[] slots = new Slot[36];
    final List<Integer> warnings = new ArrayList<>();
    final List<Rule> fired = new ArrayList<>();
    Slot slot(String id) {
        return new Slot(id,id.equals("sand"),id.equals("oak_sapling") || id.equals("poppy"),0);
    }
    boolean creative;
    void run(int from,int to) {
        for(int i=from;i<=to;i++)
            engine.tick(i,config,creative,()->slots,(index,expected)->expected.equals(slots[index]),
                (p,s)->warnings.add(s),p->fired.add(p.rule()));
    }
    @ParameterizedTest
    @CsvSource({
        "lava_bucket,sand,pocket_smelt,60",
        "water_bucket,green_concrete_powder,wet_concrete,20",
        "water_bucket,dirt,pocket_farm,120",
        "gunpowder,paper,craft_firework,40",
        "bone_meal,oak_sapling,bone_bloom,60",
        "bone_meal,poppy,bone_bloom,60",
        "blue_ice,water_bucket,ice_chill,100"
    })
    void useful(String a,String b,Rule expected,int duration) {
        config.safeModeOnly=true;
        slots[27]=slot(a);
        slots[0]=slot(b);
        slots[1]=slot("wheat_seeds");
        run(0,duration-1);
        assertTrue(fired.isEmpty());
        run(duration,duration);
        assertEquals(List.of(expected),fired);
        assertTrue(warnings.isEmpty());
    }
    @ParameterizedTest
    @CsvSource({
        "tnt,torch,pocket_tnt","tnt,flint_and_steel,pocket_tnt","tnt,lava_bucket,pocket_tnt",
        "ender_pearl,blaze_powder,ender_warp","torch,ice,melt_ice","lava_bucket,ice,melt_ice",
        "redstone,copper_ingot,static_shock","redstone,lightning_rod,static_shock"
    })
    void danger(String a,String b,Rule expected) {
        slots[5]=slot(a);
        slots[6]=slot(b);
        config.safeModeOnly=true;
        run(0,79);
        config.safeModeOnly=false;
        config.enabledReactions.put(expected.name(),false);
        run(80,159);
        assertTrue(warnings.isEmpty());
        config.enabledReactions.put(expected.name(),true);
        run(160,199);
        slots[6]=null;
        run(200,219);
        slots[6]=slot(b);
        run(220,279);
        assertTrue(fired.isEmpty());
        assertEquals(List.of(3,2,3,2,1),warnings);
        run(280,280);
        assertEquals(List.of(expected),fired);
    }
    @ParameterizedTest
    @CsvSource({"tnt,torch","ender_pearl,blaze_powder","torch,ice","redstone,copper_ingot"})
    void briefInterruption(String a,String b) {
        slots[0]=slot(a);
        slots[1]=slot(b);
        run(0,48);
        slots[1]=null;
        run(49,49);
        slots[1]=slot(b);
        run(50,119);
        assertTrue(fired.isEmpty(),"stale timer survived a one-tick removal");
        assertEquals(List.of(3,2,1,3,2,1),warnings);
        run(120,120);
        assertEquals(1,fired.size());
    }
    @Test void safetySwitchCancelsActiveTimer() {
        slots[0]=slot("redstone");
        slots[1]=slot("lightning_rod");
        run(0,39);
        config.safeModeOnly=true;
        run(40,100);
        config.safeModeOnly=false;
        run(101,179);
        assertTrue(fired.isEmpty());
        run(180,180);
        assertEquals(List.of(Rule.static_shock),fired);
    }
    @Test void noFarmWithoutChain() {
        slots[9]=slot("water_bucket");
        slots[10]=slot("dirt");
        slots[18]=slot("wheat_seeds");
        run(0,160);
        assertTrue(fired.isEmpty());
    }
    @Test void changedComponentsAndCustomInterval() {
        config.scanIntervalTicks=7;
        slots[1]=slot("tnt");
        slots[2]=slot("torch");
        run(0,20);
        slots[1]=new Slot("tnt",false,false,1);
        run(21,80);
        assertTrue(fired.isEmpty());
        run(81,81);
        assertEquals(List.of(Rule.pocket_tnt),fired);
    }
    @ParameterizedTest
    @CsvSource({"tnt,torch","ender_pearl,blaze_powder","torch,ice","redstone,copper_ingot"})
    void creativeCancelsAndPreventsDanger(String a,String b) {
        slots[9]=slot(a);
        slots[10]=slot(b);
        run(0,19);
        assertEquals(List.of(3),warnings);
        creative=true;
        run(20,159);
        assertEquals(List.of(3),warnings);
        assertTrue(fired.isEmpty());
        creative=false;
        run(160,219);
        assertTrue(fired.isEmpty());
        run(220,220);
        assertEquals(1,fired.size());
    }
    @Test void creativeKeepsUsefulRecipes() {
        creative=true;
        slots[27]=slot("gunpowder");
        slots[0]=slot("paper");
        run(0,40);
        assertEquals(List.of(Rule.craft_firework),fired);
    }
}
