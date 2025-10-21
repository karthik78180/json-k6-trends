package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents the output format: all meta fields + trends as flat properties.
 * Structure: { testSuite, date, environment, test_run_id, ..., T1, T2, T3, etc. }
 * Both meta fields and trends are serialized as flat properties at root level.
 */
public class TrendOutput {
    @JsonProperty("testSuite")
    public String testSuite;

    @JsonProperty("date")
    public String date;

    @JsonProperty("environment")
    public String environment;

    @JsonProperty("test_run_id")
    public String testRunId;

    @JsonProperty("start_time")
    public String startTime;

    @JsonProperty("end_time")
    public String endTime;

    @JsonProperty("duration")
    public String duration;

    @JsonProperty("total_requests")
    public Integer totalRequests;

    @JsonProperty("http_reqs_rate")
    public Double httpReqsRate;

    @JsonProperty("function_name")
    public String functionName;

    @JsonProperty("env")
    public String env;

    @JsonProperty("project")
    public String project;

    @JsonProperty("http_req_failed")
    public Integer httpReqFailed;

    @JsonProperty("created_at")
    public String createdAt;

    private Map<String, TrendMetrics> trends = new HashMap<>();

    public TrendOutput(Meta meta) {
        this.testSuite = meta.testSuite();
        this.date = meta.date();
        this.environment = meta.environment();
        this.testRunId = meta.testRunId();
        this.startTime = meta.startTime();
        this.endTime = meta.endTime();
        this.duration = meta.duration();
        this.totalRequests = meta.totalRequests();
        this.httpReqsRate = meta.httpReqsRate();
        this.functionName = meta.functionName();
        this.env = meta.env();
        this.project = meta.project();
        this.httpReqFailed = meta.httpReqFailed();
        this.createdAt = meta.createdAt();
    }

    public TrendOutput() {}

    public void addTrend(String key, TrendMetrics metrics) {
        trends.put(key, metrics);
    }

    @JsonAnySetter
    public void setTrend(String key, Object value) {
        if (value instanceof TrendMetrics metrics) {
            trends.put(key, metrics);
        }
    }

    @JsonAnyGetter
    public Map<String, TrendMetrics> getTrends() {
        return trends;
    }
}
