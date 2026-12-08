package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Хэсэг B: FSM-ийн шилжилт бүрд тусдаа тест.
 * Тест бүр: тухайн төлөвт хүргэх бэлтгэл + event + assert (төлөв, буцаах утга, үлдэгдэл, dispensed).
 */
class GumballMachineTest {

    private GumballMachine idle(int gumballs) {
        return new GumballMachine(gumballs);
    }

    private GumballMachine ready(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        assertTrue(m.insertCoin());
        return m;
    }

    private GumballMachine soldOut() {
        return new GumballMachine(0);
    }

    @Test
    void init_positiveGumballs_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void init_zeroGumballs_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void init_negativeGumballs_throws() {
        assertThrows(IllegalArgumentException.class, () -> new GumballMachine(-1));
    }

    @Test
    void idle_insertCoin_goesToReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_isIgnored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void idle_turnCrank_isIgnored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_addsGumballs_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test
    void ready_insertCoin_isIgnored_extraCoinReturned() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test
    void ready_ejectCoin_goesToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_turnCrank_withMoreThanOneGumball_goesToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_withExactlyOneGumball_goesToSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_addsGumballs_staysReady() {
        GumballMachine m = ready(2);
        assertTrue(m.refill(3));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    @Test
    void soldOut_insertCoin_isIgnored_coinReturned() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOut_ejectCoin_isIgnored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
    }

    @Test
    void soldOut_turnCrank_isIgnored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_goesToIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    @Test
    void idle_refillNonPositive_isIgnored() {
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_refillNonPositive_isIgnored() {
        GumballMachine m = ready(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void soldOut_refillNonPositive_isIgnored() {
        GumballMachine m = soldOut();
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    // ---- Regression: model checker (хэсэг C) олсон алдаа ----

    @Test
    void regression_lastGumball_leavesNoCoinInSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());   // I3: hasCoin <=> state == READY
    }
}
