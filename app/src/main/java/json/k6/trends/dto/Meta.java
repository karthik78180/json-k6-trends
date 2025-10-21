package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JDK 21 Record for Meta data.
 * Records automatically generate constructor, accessors, equals, hashCode, and toString.
 * This eliminates boilerplate code and provides immutable data structures.
 */
public record Meta(
        @JsonProperty("testSuite") String testSuite,
        @JsonProperty("date") String date,
        @JsonProperty("environment") String environment
) {}
