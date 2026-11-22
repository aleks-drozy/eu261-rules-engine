package rights.planted;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import rights.engine.Bucketer;
import rights.engine.DistanceCalculator;
import rights.engine.Engine;
import rights.engine.EngineFactory;
import rights.engine.GreatCircle;
import rights.engine.StandardBucketer;
import rights.io.Csv;
import rights.io.DataPaths;
import rights.rules.ExactlyOneEvaluator;
import rights.rules.TableEvaluator;

/**
 * Every planted bug, in register order. A data bug is the shipped pack with one cell changed by
 * RulePack.withPatch. A code bug is the normal engine with one part swapped for a wrong class of this package.
 */
public final class PlantedCatalogue {

    /**
     * One planted bug: a deliberately wrong engine, built from the repo root. The first five parts are the spec's.
     * The last two come from the planted folder: the reason the register gives when it marks the bug equivalent
     * (empty otherwise), and the check the checks owner predicted would catch it.
     */
    public record PlantedBug(String id, String kind, String description, String authoring,
            Function<Path, Engine> build, String equivalentReason, String predicted) {
    }

    private PlantedCatalogue() {
    }

    public static List<PlantedBug> all(Path repoRoot) {
        Map<String, Map<String, String>> cells = byId(repoRoot.resolve(DataPaths.PLANTED_MUTANTS));
        Map<String, Map<String, String>> predictions = byId(repoRoot.resolve(DataPaths.PLANTED_PREDICTIONS));
        List<PlantedBug> bugs = new ArrayList<>();
        for (Map<String, String> row : Csv.read(repoRoot.resolve(DataPaths.PLANTED_REGISTER))) {
            String id = row.get("id");
            Function<Path, Engine> build = cells.containsKey(id) ? root -> dataBug(root, cells.get(id)) : codeBug(id);
            Map<String, String> prediction = Objects.requireNonNull(predictions.get(id), "no prediction for bug " + id);
            bugs.add(new PlantedBug(id, row.get("kind"), row.get("description"), row.get("authoring"), build,
                    row.get("equivalent_reason"), prediction.get("predicted")));
        }
        return List.copyOf(bugs);
    }

    private static Engine dataBug(Path root, Map<String, String> p) {
        Engine normal = EngineFactory.standard(root);
        return new Engine(normal.rulePack().withPatch(p.get("file"), p.get("key"), p.get("column"), p.get("value")),
                normal.airports(), new GreatCircle(), new StandardBucketer(), new ExactlyOneEvaluator());
    }

    /** The wrong class behind each code bug of the register. An id with no class here is refused at once. */
    private static Function<Path, Engine> codeBug(String id) {
        return switch (id) {
            case "C01" -> swap(new GreatCircle(), new StrictThreeHourBucketer(), new ExactlyOneEvaluator());
            case "C02" -> swap(new LatitudeTypoGreatCircle(), new StandardBucketer(), new ExactlyOneEvaluator());
            case "C03" -> swap(new GreatCircle(), new LocalClockBucketer(), new ExactlyOneEvaluator());
            case "C04" -> swap(new GreatCircle(), new StandardBucketer(), new FirstMatchEvaluator());
            default -> throw new IllegalStateException("planted bug " + id + " has no data row and no class");
        };
    }

    /** The normal engine over the shipped files, with these three parts. */
    private static Function<Path, Engine> swap(DistanceCalculator distance, Bucketer bucketer, TableEvaluator e) {
        return root -> {
            Engine normal = EngineFactory.standard(root);
            return new Engine(normal.rulePack(), normal.airports(), distance, bucketer, e);
        };
    }

    private static Map<String, Map<String, String>> byId(Path file) {
        return Csv.read(file).stream().collect(Collectors.toMap(row -> row.get("id"), row -> row));
    }
}
