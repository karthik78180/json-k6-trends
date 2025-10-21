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
        @JsonProperty("environment") String environment,
        @JsonProperty("test_run_id") String testRunId,
        @JsonProperty("start_time") String startTime,
        @JsonProperty("end_time") String endTime,
        @JsonProperty("duration") String duration,
        @JsonProperty("total_requests") Integer totalRequests,
        @JsonProperty("http_reqs_rate") Double httpReqsRate,
        @JsonProperty("function_name") String functionName,
        @JsonProperty("env") String env,
        @JsonProperty("project") String project,
        @JsonProperty("http_req_failed") Integer httpReqFailed,
        @JsonProperty("created_at") String createdAt
) {}
