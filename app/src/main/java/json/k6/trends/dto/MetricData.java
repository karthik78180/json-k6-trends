package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JDK 21 Record for individual metric data.
 * Contains the metric key (e.g., "T1", "T2") and its percentile values.
 */
public record MetricData(
        @JsonProperty("key") String key,
        @JsonProperty("metrics") Metrics metrics
) {}
