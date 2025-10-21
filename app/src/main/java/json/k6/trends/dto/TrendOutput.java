package json.k6.trends.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents the output format: meta + trends as flat properties.
 * Structure: testSuite, date, environment, T1, T2, T3, etc.
 * Trends are serialized as flat properties, not nested under a trends key.
 */
public class TrendOutput {
    @JsonProperty("testSuite")
    public String testSuite;

    @JsonProperty("date")
    public String date;

    @JsonProperty("environment")
    public String environment;

    private Map<String, TrendMetrics> trends = new HashMap<>();

    public TrendOutput(String testSuite, String date, String environment) {
        this.testSuite = testSuite;
        this.date = date;
        this.environment = environment;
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
