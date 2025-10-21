# K6 Trends Converter - Usage Examples

This document shows real examples of how the converter dynamically adapts to different input files.

## Example 1: testSummary.json → expectedOutput.json

### Input File: testSummary.json
Has 3 metrics:
- `http_req_duration` (maps to T1)
- `T2`
- `T3`

### Run Command:
```bash
./gradlew :app:run
```

### Output Generated: `expectedOutput.json` (in project root)
```json
{
  "meta": {
    "testSuite": "User Authentication Tests",
    "date": "2024-06-15T10:30:00Z",
    "environment": "Staging"
  },
  "summary": {
    "metrics": [
      {
        "key": "T1",
        "metrics": {
          "p90": 800.1969478817999,
          "p95": 700.1969478817999,
          "p99": 846.1969478817999
        }
      },
      {
        "key": "T2",
        "metrics": {
          "p90": 800.1969478817999,
          "p95": 700.1969478817999,
          "p99": 846.1969478817999
        }
      },
      {
        "key": "T3",
        "metrics": {
          "p90": 800.1969478817999,
          "p95": 700.1969478817999,
          "p99": 846.1969478817999
        }
      }
    ]
  }
}
```

**Key Points:**
- ✅ `http_req_duration` was automatically mapped to `T1`
- ✅ Includes all 3 trends: T1, T2, T3
- ✅ Output file auto-named: `expectedOutput.json`
- ✅ T4, T5, T6 are NOT included (don't exist in input)

---

## Example 2: testSummary2.json → expectedOutput2.json

### Input File: testSummary2.json
Has 3 different metrics:
- `T3` (NOT http_req_duration)
- `T4`
- `T5`
- (T1, T2, T6 NOT PRESENT)

### Run Command:
```bash
./gradlew :app:run --args="testSummary2.json"
```

### Output Generated: `expectedOutput2.json` (in project root)
```json
{
  "meta": {
    "testSuite": "Payment Processing Tests",
    "date": "2024-10-20T14:45:30Z",
    "environment": "Production"
  },
  "summary": {
    "metrics": [
      {
        "key": "T3",
        "metrics": {
          "p90": 850.1234567891,
          "p95": 880.1234567891,
          "p99": 945.1234567891
        }
      },
      {
        "key": "T4",
        "metrics": {
          "p90": 520.123456789,
          "p95": 560.123456789,
          "p99": 615.123456789
        }
      },
      {
        "key": "T5",
        "metrics": {
          "p90": 1050.234567891,
          "p95": 1100.234567891,
          "p99": 1195.234567891
        }
      }
    ]
  }
}
```

**Key Points:**
- ✅ Only includes trends that exist: T3, T4, T5
- ✅ T1 is NOT included (no http_req_duration in input)
- ✅ T2 is NOT included (doesn't exist in input)
- ✅ T6 is NOT included (doesn't exist in input)
- ✅ Output file auto-named: `expectedOutput2.json`
- ✅ Completely different metrics from Example 1, but converter handled it seamlessly

---

## Comparison: Dynamic Adaptation

| Aspect | Example 1 | Example 2 |
|--------|-----------|----------|
| **Input File** | testSummary.json | testSummary2.json |
| **Output File** | expectedOutput.json | expectedOutput2.json |
| **T1** | ✅ Included (from http_req_duration) | ❌ Not included (no http_req_duration) |
| **T2** | ✅ Included | ❌ Not included (doesn't exist) |
| **T3** | ✅ Included | ✅ Included |
| **T4** | ❌ Not included (doesn't exist) | ✅ Included |
| **T5** | ❌ Not included (doesn't exist) | ✅ Included |
| **T6** | ❌ Not included (doesn't exist) | ❌ Not included (doesn't exist) |
| **Total Metrics** | 3 | 3 |

---

## How the Converter Works

### Processing Steps:

1. **Read Input JSON**
   ```
   Input: testSummary.json or testSummary2.json
   ```

2. **Extract Meta Information**
   ```
   - testSuite
   - date
   - environment
   ```

3. **Scan Metrics Section**
   - Check for `http_req_duration` → Map to `T1`
   - Check for `T2` through `T6`
   - Only include trends that exist

4. **Extract Percentile Values from Each Trend**
   ```
   - p(90.00) → p90
   - p(95.00) → p95
   - p(99.99) → p99
   ```

5. **Generate Output JSON**
   - Auto-name output file based on input
   - Create dynamic list of only available metrics

6. **Write Output**
   ```
   Output: expectedOutput.json or expectedOutput2.json
   ```

---

## Why This Matters

### Without Dynamic Extraction:
```json
{
  "T1": null,      // Missing from input, but included as null
  "T2": null,      // Confusing and wastes space
  "T3": {...},
  "T4": null,
  "T5": null,
  "T6": null
}
```
❌ Cluttered, includes fields that don't exist in input

### With Dynamic Extraction:
```json
{
  "T3": {...},
  "T4": {...},
  "T5": {...}
}
```
✅ Clean, only includes what exists, easier to consume

---

## Command Variations

### Run with Default File
```bash
./gradlew :app:run
# Converts: testSummary.json → expectedOutput.json
```

### Run with Custom File (Relative Path)
```bash
./gradlew :app:run --args="testSummary2.json"
# Converts: testSummary2.json → expectedOutput2.json
```

### Run with Custom File (Absolute Path)
```bash
./gradlew :app:run --args="/path/to/my-test.json"
# Converts: /path/to/my-test.json → /path/to/expectedOutputmy-test.json
```

### Run with Custom File (Absolute Path, No testSummary Prefix)
```bash
./gradlew :app:run --args="/path/to/data.json"
# Converts: /path/to/data.json → /path/to/expectedOutputdata.json
```

---

## Testing Different Scenarios

### Create a test with only T1 and T6:

1. Create `testSummary3.json`:
```json
{
  "meta": {
    "testSuite": "Minimal Test",
    "date": "2024-10-20T15:00:00Z",
    "environment": "Dev"
  },
  "summary": {
    "metrics": {
      "http_req_duration": {
        "type": "trend",
        "values": {
          "p(90.00)": 100,
          "p(95.00)": 150,
          "p(99.99)": 200
        }
      },
      "T6": {
        "type": "trend",
        "values": {
          "p(90.00)": 300,
          "p(95.00)": 350,
          "p(99.99)": 400
        }
      }
    }
  }
}
```

2. Run converter:
```bash
./gradlew :app:run --args="testSummary3.json"
```

3. Output `expectedOutput3.json` will contain:
```json
{
  "summary": {
    "metrics": [
      {"key": "T1", "metrics": {...}},
      {"key": "T6", "metrics": {...}}
    ]
  }
}
```

✅ Only T1 and T6, no T2-T5 (they don't exist)

---

## Console Output Example

When you run the converter, you'll see:

```
Reading from: /path/to/testSummary2.json
Writing to: /path/to/expectedOutput2.json
Successfully converted /path/to/testSummary2.json to /path/to/expectedOutput2.json

Converted TestSummary Object:
  Meta:
    Test Suite: Payment Processing Tests
    Date: 2024-10-20T14:45:30Z
    Environment: Production
  Metrics:
    T3 → P90: 850.1234567891, P95: 880.1234567891, P99: 945.1234567891
    T4 → P90: 520.123456789, P95: 560.123456789, P99: 615.123456789
    T5 → P90: 1050.234567891, P95: 1100.234567891, P99: 1195.234567891
```

This clearly shows:
- Which file was processed
- What output was generated
- Which trends were extracted and their metrics
