package io.github.zhuanli0719.slotchemistry;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SlotGridTest {
    @Test void allPairs() {
        int edges=0;
        for (int x=0;x<36;x++) for(int y=0;y<36;y++) {
            boolean expected = Math.abs(x-y)==9 || Math.abs(x-y)==1 && x/9==y/9;
            assertEquals(expected,SlotGrid.adjacent((x+9)%36,(y+9)%36));
            if(expected) edges++;
        }
        assertEquals(118,edges);
    }
    @Test void boundaries() {
        for(int i=0;i<9;i++) {
            assertTrue(SlotGrid.adjacent(27+i,i));
            assertFalse(SlotGrid.adjacent(i,9+i));
        }
        assertFalse(SlotGrid.adjacent(-1,0));
        assertFalse(SlotGrid.adjacent(35,36));
        assertFalse(SlotGrid.adjacent(17,18));
    }
}
