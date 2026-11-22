package rights.engine;

import java.nio.file.Path;
import rights.io.AirportTable;
import rights.io.DataPaths;
import rights.rules.ExactlyOneEvaluator;
import rights.rules.RulePack;

/** The one place where the normal engine is put together from the shipped files. */
public final class EngineFactory {

    private EngineFactory() {
    }

    /** The normal engine over the shipped rule pack and airport file, read from the repo root. */
    public static Engine standard(Path repoRoot) {
        RulePack pack = RulePack.load(repoRoot.resolve(DataPaths.RULE_PACK));
        AirportTable airports = AirportTable.load(repoRoot.resolve(DataPaths.AIRPORTS));
        return new Engine(pack, airports, new GreatCircle(), new StandardBucketer(), new ExactlyOneEvaluator());
    }
}
