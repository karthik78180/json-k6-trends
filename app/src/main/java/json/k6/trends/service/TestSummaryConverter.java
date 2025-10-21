package json.k6.trends.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import json.k6.trends.dto.TrendMetrics;
import json.k6.trends.dto.TrendOutput;
import json.k6.trends.dto.Meta;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Converts k6 test summary JSON to array output format.
 * Dynamically extracts T1-T6 trends with percentile metrics (p90, p95, p99).
 * Output: Array of objects with testSuite, date, environment, and trend metrics.
 */
public class TestSummaryConverter {
    private static final String HTTP_REQ_DURATION = "http_req_duration";
    private static final String[] TRENDS = {"T2", "T3", "T4", "T5", "T6"};
    private static final String P90 = "p(90.00)";
    private static final String P95 = "p(95.00)";
    private static final String P99 = "p(99.99)";

    private final ObjectMapper mapper;

    public TestSummaryConverter() {
        this.mapper = new ObjectMapper();
    }

    /**
     * Converts input JSON to array output format and writes to file.
     */
    public void convertTestSummary(String inputPath, String outputPath) throws Exception {
        List<TrendOutput> output = readTestSummary(inputPath);
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(outputPath), output);
        System.out.println("Successfully converted " + new File(inputPath).getName() + " to " + new File(outputPath).getName());
    }

    /**
     * Reads input JSON and returns array of TrendOutput objects.
     * Uses direct JSON mapping for both Meta and TrendOutput - scalable for future fields.
     */
    public List<TrendOutput> readTestSummary(String filePath) throws Exception {
        Map<String, Object> rawData = mapper.readValue(new File(filePath), new TypeReference<>() {});

        // Direct JSON mapping: Meta → TrendOutput via mapper.convertValue
        Meta meta = mapper.convertValue(rawData.get("meta"), Meta.class);
        TrendOutput output = mapper.convertValue(meta, TrendOutput.class);

        extractTrends(rawData, output);

        List<TrendOutput> result = new ArrayList<>();
        result.add(output);
        return result;
    }

    /**
     * Extracts all available trends (T1-T6) and adds to output.
     * Maps http_req_duration → T1, includes T2-T6 if present.
     * Calculates differences: O1 = T1-T2, O2 = T2-T3, O3 = T3-T4 (if T4 exists)
     */
    private void extractTrends(Map<String, Object> rawData, TrendOutput output) {
        if (rawData.get("summary") instanceof Map<?, ?> summaryMap &&
            summaryMap.get("metrics") instanceof Map<?, ?> metricsMap) {

            // T1 from http_req_duration
            extractMetricsFromTrend(metricsMap, HTTP_REQ_DURATION)
                    .ifPresent(m -> output.addTrend("T1", m));

            // T2-T6
            for (String trend : TRENDS) {
                extractMetricsFromTrend(metricsMap, trend)
                        .ifPresent(m -> output.addTrend(trend, m));
            }

            // Calculate differences O1, O2, O3
            calculateDifferences(output);
        }

        if (output.getTrends().isEmpty()) {
            throw new IllegalArgumentException("No trends found in metrics");
        }
    }

    /**
     * Calculates difference metrics:
     * O1 = T1 - T2, O2 = T2 - T3, O3 = T3 - T4 (if T4 exists)
     */
    private void calculateDifferences(TrendOutput output) {
        Map<String, TrendMetrics> trends = output.getTrends();

        // O1 = T1 - T2
        if (trends.containsKey("T1") && trends.containsKey("T2")) {
            TrendMetrics o1 = calculateDifference(trends.get("T1"), trends.get("T2"));
            output.addTrend("O1", o1);
        }

        // O2 = T2 - T3
        if (trends.containsKey("T2") && trends.containsKey("T3")) {
            TrendMetrics o2 = calculateDifference(trends.get("T2"), trends.get("T3"));
            output.addTrend("O2", o2);
        }

        // O3 = T3 - T4 (if T4 exists)
        if (trends.containsKey("T3") && trends.containsKey("T4")) {
            TrendMetrics o3 = calculateDifference(trends.get("T3"), trends.get("T4"));
            output.addTrend("O3", o3);
        }
    }

    /**
     * Calculates the difference between two trend metrics: first - second
     */
    private TrendMetrics calculateDifference(TrendMetrics first, TrendMetrics second) {
        return new TrendMetrics(
                first.p99() - second.p99(),
                first.p90() - second.p90(),
                first.p95() - second.p95()
        );
    }

    /**
     * Extracts p(99.99), p(90.00), p(95.00) from a trend using pattern matching.
     */
    private Optional<TrendMetrics> extractMetricsFromTrend(Map<?, ?> metricsMap, String trendKey) {
        try {
            if (metricsMap.get(trendKey) instanceof Map<?, ?> trendMap &&
                trendMap.get("values") instanceof Map<?, ?> valuesMap) {
                return Optional.of(new TrendMetrics(
                        getDoubleValue(valuesMap, P99),
                        getDoubleValue(valuesMap, P90),
                        getDoubleValue(valuesMap, P95)
                ));
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Warning: Skipping " + trendKey + ": " + e.getMessage());
        }
        return Optional.empty();
    }


    /**
     * Safely extracts double value from map.
     */
    private Double getDoubleValue(Map<?, ?> map, String key) {
        return Optional.ofNullable(map.get(key))
                .filter(Number.class::isInstance)
                .map(Number.class::cast)
                .map(Number::doubleValue)
                .orElseThrow(() -> new IllegalArgumentException("Missing: " + key));
    }
}
