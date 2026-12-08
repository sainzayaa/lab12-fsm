package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Хэсэг C: хязгаартай model checker.
 * Event: insertCoin, ejectCoin, turnCrank, refill(2). Эхний бохь: 0, 1, 3. Гүн: 0..5.
 * Гүнийг нэмэгдүүлэн (iterative deepening) бүх дарааллыг шалгадаг тул
 * олдсон эхний эсрэг жишээ нь хамгийн богино нь байна.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIALS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int ev) {
        switch (ev) {
            case 0: m.insertCoin(); break;
            case 1: m.ejectCoin(); break;
            case 2: m.turnCrank(); break;
            default: m.refill(2); break;
        }
    }

    /** Зөрчигдсөн invariant-ын нэр, эсвэл null. */
    static String violated(GumballMachine m) {
        if (m.getGumballs() < 0) {
            return "I1: gumballs >= 0";
        }
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) {
            return "I2: state == SOLD_OUT <=> gumballs == 0";
        }
        if (m.hasCoin() != (m.getState() == State.READY)) {
            return "I3: hasCoin <=> state == READY";
        }
        return null;
    }

    @Test
    void exploreAllSequences() {
        List<String> counterexamples = new ArrayList<>();
        long executions = 0;

        for (int init : INITIALS) {
            boolean found = false;
            for (int depth = 0; depth <= MAX_DEPTH && !found; depth++) {
                long total = 1;
                for (int i = 0; i < depth; i++) {
                    total *= EVENTS.length;
                }
                long violating = 0;
                String first = null;
                for (long code = 0; code < total; code++) {
                    // code-ийг 4-тын тооллоор event дараалал болгон задлах
                    int[] seq = new int[depth];
                    long c = code;
                    for (int i = depth - 1; i >= 0; i--) {
                        seq[i] = (int) (c % EVENTS.length);
                        c /= EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(init);
                    executions++;
                    String v = violated(m);
                    StringBuilder path = new StringBuilder();
                    for (int i = 0; v == null && i < depth; i++) {
                        apply(m, seq[i]);
                        path.append(i == 0 ? "" : ", ").append(EVENTS[seq[i]]);
                        v = violated(m);
                    }
                    if (v != null) {
                        violating++;
                        if (first == null) {
                            first = "initial=" + init + " events=[" + path + "] -> "
                                    + v + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
                System.out.println("CHECKER: initial=" + init + " depth=" + depth
                        + " sequences=" + total + " violating=" + violating);
                if (first != null) {
                    System.out.println("CHECKER: SHORTEST COUNTEREXAMPLE (length " + depth + "): " + first);
                    counterexamples.add(first);
                    found = true;
                }
            }
        }
        System.out.println("CHECKER: total executions=" + executions
                + ", counterexamples=" + counterexamples.size());
        assertTrue(counterexamples.isEmpty(), "Invariant зөрчигдсөн: " + counterexamples);
    }
}
