package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * Represents percentile metrics for a trend.
 * Contains p90, p95, and p99 percentile values.
 */
public record TrendMetrics(
        @JsonProperty("p(99.99)") Double p99,
        @JsonProperty("p(90.00)") Double p90,
        @JsonProperty("p(95.00)") Double p95
) {}
