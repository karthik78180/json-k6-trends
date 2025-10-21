package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * JDK 21 Record for Summary data.
 * Contains a dynamic list of metrics (T1-T6 trends).
 * Records automatically generate constructor, accessors, equals, hashCode, and toString.
 */
public record Summary(
        @JsonProperty("metrics") List<MetricData> metrics
) {}
