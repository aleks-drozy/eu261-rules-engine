package rights.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import rights.io.CaseFile;
import rights.io.CaseFile.CaseRow;
import rights.io.DataPaths;
import rights.model.CaseFacts;
import rights.rules.ExactlyOneEvaluator;
import rights.rules.RulePack;

class ExplainTest {

    private static final String C001_GOLDEN = """
            Case C001: DELAY DUB -> MAD
            Distance 1452.5 km, band SHORT
            scope row SC1: Art 3(1)(a)
              The flight leaves an airport in the zone so it is covered on any carrier.
            compensation row CP03: Art 7(1)(a); Sturgeon para 61; Nelson para 40
              Arrival three hours or more late on a flight of 1500 km or less.
            care row CA04: Art 6(1)(a), Art 6(1)(i), Art 9(1)(a), Art 9(2)
              Departure delay at or over the care line of the short band: meals and refreshments in reasonable \
            relation to the waiting time and two calls or messages.
            refund row RF1: Art 6(1)(iii)
              The departure delay is under five hours so there is no right to a refund.
            In scope: yes
            Compensation: EUR 250
            Care: MEALS_AND_CALLS
            Refund: NONE
            """;

    private final Engine engine = EngineFactory.standard(Path.of(""));

    @Test
    void theDublinToMadridDelayIsExplainedLineByLine() {
        CaseFacts c001 = theCase("C001");
        assertEquals(C001_GOLDEN, new Explain(engine).format(c001, engine.decide(c001)));
    }

    @Test
    void aCharacterOutsideAsciiInTheDataIsPrintedAsAnEscape() {
        RulePack patched = engine.rulePack().withPatch("refund.csv", "RF1", "note", "caf\u00e9 note");
        Engine other = new Engine(patched, engine.airports(), new GreatCircle(), new StandardBucketer(),
                new ExactlyOneEvaluator());
        CaseFacts c001 = theCase("C001");
        String text = new Explain(other).format(c001, other.decide(c001));
        assertTrue(text.contains("  caf\\u00e9 note\n"), text);
        assertTrue(text.chars().allMatch(c -> c < 128), text);
    }

    private static CaseFacts theCase(String id) {
        for (CaseRow row : CaseFile.load(Path.of(DataPaths.CASES))) {
            if (row.facts().id().equals(id)) {
                return row.facts();
            }
        }
        throw new IllegalArgumentException("no case " + id);
    }
}
