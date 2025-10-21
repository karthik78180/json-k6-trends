package json.k6.trends;

import json.k6.trends.service.TestSummaryConverter;
import json.k6.trends.dto.TrendOutput;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for k6 test summary conversion functionality.
 * Tests the converter service with dynamic trend extraction.
 */
class AppTest {
    private static final String INPUT_FILE = "/Volumes/ssd/codebase/json-k6-trends/testSummary.json";

    @Test
    void testConverterSuccessfullyReadsTestSummary() throws Exception {
        TestSummaryConverter converter = new TestSummaryConverter();
        List<TrendOutput> results = converter.readTestSummary(INPUT_FILE);

        assertNotNull(results, "Results should not be null");
        assertFalse(results.isEmpty(), "Results list should not be empty");
        TrendOutput output = results.get(0);
        assertNotNull(output.testSuite, "Test suite should not be null");
        assertNotNull(output.date, "Date should not be null");
        assertNotNull(output.environment, "Environment should not be null");
        assertFalse(output.getTrends().isEmpty(), "Trends map should not be empty");
    }

    @Test
    void testMetaDataExtraction() throws Exception {
        TestSummaryConverter converter = new TestSummaryConverter();
        List<TrendOutput> results = converter.readTestSummary(INPUT_FILE);
        TrendOutput output = results.get(0);

        assertEquals("User Authentication Tests", output.testSuite);
        assertEquals("2024-06-15T10:30:00Z", output.date);
        assertEquals("Staging", output.environment);
    }

    @Test
    void testDynamicMetricsExtraction() throws Exception {
        TestSummaryConverter converter = new TestSummaryConverter();
        List<TrendOutput> results = converter.readTestSummary(INPUT_FILE);
        TrendOutput output = results.get(0);

        // Should extract multiple metrics
        int trendsCount = output.getTrends().size();
        assertTrue(trendsCount >= 3, "Should have at least 3 trends (T1, T2, T3)");

        // Verify T1 exists (mapped from http_req_duration)
        assertTrue(output.getTrends().containsKey("T1"), "T1 should be present");
        assertNotNull(output.getTrends().get("T1").p90());
        assertTrue(output.getTrends().get("T1").p90() > 0);
    }

    @Test
    void testMetricsHavePercentileValues() throws Exception {
        TestSummaryConverter converter = new TestSummaryConverter();
        List<TrendOutput> results = converter.readTestSummary(INPUT_FILE);
        TrendOutput output = results.get(0);

        // All trends should have p90, p95, p99 values
        output.getTrends().forEach((key, metrics) -> {
            assertNotNull(key, "Trend key should not be null");
            assertNotNull(metrics.p90(), "P90 should not be null");
            assertNotNull(metrics.p95(), "P95 should not be null");
            assertNotNull(metrics.p99(), "P99 should not be null");
            // Actual trends (T*) should be positive; calculated differences (O*) can be any value
            if (key.startsWith("T")) {
                assertTrue(metrics.p90() > 0, "P90 for " + key + " should be positive");
            }
        });
    }
}
