package json.k6.trends;

import json.k6.trends.service.TestSummaryConverter;
import json.k6.trends.dto.TrendOutput;
import java.io.File;
import java.nio.file.Paths;
import java.util.List;

/**
 * Main application for k6 test summary conversion.
 * Dynamically extracts T1-T6 trends from input JSON files.
 * Outputs are generated in app/src/main/resources/output/ folder.
 * Uses JDK 21 features including records and pattern matching.
 */
public class App {
    private static final String PROJECT_ROOT = "/Volumes/ssd/codebase/json-k6-trends";
    private static final String RESOURCES_OUTPUT = "app/src/main/resources/output";
    private static final String DEFAULT_INPUT = "testSummary.json";

    public static void main(String[] args) {
        try {
            String inputFile = resolveInputFile(args);
            String outputFile = generateOutputFile(inputFile);

            // Ensure output directory exists
            new File(outputFile).getParentFile().mkdirs();

            TestSummaryConverter converter = new TestSummaryConverter();
            convertAndDisplay(converter, inputFile, outputFile);
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Resolves the input file path from command-line arguments.
     */
    private static String resolveInputFile(String[] args) {
        if (args.length > 0 && !args[0].isBlank()) {
            String inputArg = args[0];
            File file = new File(inputArg);
            return file.isAbsolute() ? inputArg : PROJECT_ROOT + File.separator + inputArg;
        }
        return PROJECT_ROOT + File.separator + DEFAULT_INPUT;
    }

    /**
     * Generates output filename in resources/output folder.
     * Maps input files to specific output files:
     * - testSummary.json → expectedOutput2.json
     * - testSummary2.json → expectedOutput.json
     * - testSummary array.json → expectedOutput array.json
     * - Other files → expectedOutput[suffix].json
     */
    private static String generateOutputFile(String inputPath) {
        String fileName = new File(inputPath).getName();

        // Special mapping for testSummary.json to expectedOutput2.json
        if (fileName.equals("testSummary.json")) {
            return Paths.get(PROJECT_ROOT, RESOURCES_OUTPUT, "expectedOutput2.json").toString();
        }

        // Special mapping for testSummary2.json to expectedOutput.json
        if (fileName.equals("testSummary2.json")) {
            return Paths.get(PROJECT_ROOT, RESOURCES_OUTPUT, "expectedOutput.json").toString();
        }

        // For other files, use the standard mapping
        String baseName = fileName.replaceAll("\\.json$", "");
        String suffix = baseName.replaceAll("^testSummary", "");
        return Paths.get(PROJECT_ROOT, RESOURCES_OUTPUT, "expectedOutput" + suffix + ".json").toString();
    }

    /**
     * Converts JSON and displays the result.
     */
    private static void convertAndDisplay(TestSummaryConverter converter, String inputFile, String outputFile) throws Exception {
        System.out.println("Reading from: " + inputFile);
        System.out.println("Writing to: " + outputFile);

        converter.convertTestSummary(inputFile, outputFile);
        displayResult(converter.readTestSummary(inputFile));
    }

    /**
     * Displays the converted output using pattern matching.
     */
    private static void displayResult(List<TrendOutput> results) {
        if (results.isEmpty()) return;

        TrendOutput output = results.get(0);
        System.out.println("\nConverted Output:");
        System.out.println("  Test Suite: " + output.testSuite);
        System.out.println("  Date: " + output.date);
        System.out.println("  Environment: " + output.environment);
        System.out.println("  Trends & Calculations:");
        output.getTrends().forEach((key, metrics) ->
                System.out.println("    " + key + " → P90: " + String.format("%.2f", metrics.p90()) +
                        ", P95: " + String.format("%.2f", metrics.p95()) +
                        ", P99: " + String.format("%.2f", metrics.p99()))
        );
    }

    /**
     * Handles exceptions gracefully.
     */
    private static void handleException(Exception e) {
        System.err.println("Error: " + e.getMessage());
        e.printStackTrace();
        System.out.println("\nUsage: ./gradlew :app:run [--args=\"filename.json\"]");
    }
}
