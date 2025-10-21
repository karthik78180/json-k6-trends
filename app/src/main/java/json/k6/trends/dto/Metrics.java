package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JDK 21 Record for Metrics data.
 * Records automatically generate constructor, accessors, equals, hashCode, and toString.
 * This eliminates boilerplate code and provides immutable data structures.
 */
public record Metrics(
        @JsonProperty("p90") Double p90,
        @JsonProperty("p95") Double p95,
        @JsonProperty("p99") Double p99
) {}
