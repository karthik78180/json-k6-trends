package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JDK 21 Record for TestSummary data.
 * Records automatically generate constructor, accessors, equals, hashCode, and toString.
 * This eliminates boilerplate code and provides immutable data structures.
 */
public record TestSummary(
        @JsonProperty("meta") Meta meta,
        @JsonProperty("summary") Summary summary
) {}
