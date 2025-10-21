# K6 Test Summary Converter

A modern Java application that dynamically converts k6 load testing summary JSON files to a streamlined output format. Extracts T1-T6 trends and their percentile metrics (p90, p95, p99).

## Features

- ✅ **Dynamic Trend Extraction** - Automatically detects and extracts T1-T6 trends from input JSON
- ✅ **Smart Mapping** - Maps `http_req_duration` metric to `T1` label
- ✅ **Selective Output** - Only includes trends that exist in input (no unnecessary fields)
- ✅ **Clean & Refactored** - Well-organized code with clear separation of concerns
- ✅ **JDK 21 Modern Features** - Records, Pattern Matching, Optional API
- ✅ **Type-Safe** - Pattern matching eliminates unchecked casts
- ✅ **Command-Line Flexible** - Supports multiple input files with auto naming
- ✅ **Well-Tested** - All unit tests pass with zero warnings

## Prerequisites

- **Java 21+** (JDK 21 or later)
- **Gradle 9.0+**
- **Git** (optional, for cloning)

## Project Structure

```
json-k6-trends/
├── README.md                          # This file
├── EXAMPLES.md                        # Usage examples and scenarios
├── testSummary.json                   # Example input (3 trends: T1, T2, T3)
├── testSummary2.json                  # Example input (3 trends: T3, T4, T5)
├── build.gradle                       # Root gradle config
├── settings.gradle                    # Multi-project setup
└── app/
    ├── build.gradle                   # App module config
    └── src/
        ├── main/java/json/k6/trends/
        │   ├── App.java              # Main entry point
        │   ├── dto/                  # Data Transfer Objects (Records)
        │   │   ├── TrendMetrics.java # Percentile metrics record (p90, p95, p99)
        │   │   └── TrendOutput.java  # Output object with meta + trends
        │   └── service/
        │       └── TestSummaryConverter.java  # Conversion logic
        ├── main/resources/output/     # Output directory for generated JSON
        │   ├── expectedOutput.json    # Generated output from testSummary.json
        │   └── expectedOutput2.json   # Generated output from testSummary2.json
        └── test/java/json/k6/trends/
            └── AppTest.java          # Unit tests
```

## Building

### Build the project
```bash
./gradlew build
```

### Build and run tests
```bash
./gradlew test
```

### Clean build (fresh compilation)
```bash
./gradlew clean build
```

## Running

### Run with default input (testSummary.json)

```bash
./gradlew :app:run
```

**Output:**
```
Reading from: /Volumes/ssd/codebase/json-k6-trends/testSummary.json
Writing to: /Volumes/ssd/codebase/json-k6-trends/app/src/main/resources/output/expectedOutput.json
Successfully converted testSummary.json to expectedOutput.json

Converted Output:
  Test Suite: User Authentication Tests
  Date: 2024-06-15T10:30:00Z
  Environment: Staging
  Trends:
    T1 → P90: 800.1969478817999, P95: 700.1969478817999, P99: 846.1969478817999
    T2 → P90: 800.1969478817999, P95: 700.1969478817999, P99: 846.1969478817999
    T3 → P90: 800.1969478817999, P95: 700.1969478817999, P99: 846.1969478817999
```

**Output file location:**
```
app/src/main/resources/output/expectedOutput.json
```

### Run with custom input file

```bash
# Using relative filename (from project root)
./gradlew :app:run --args="testSummary2.json"

# Using absolute path
./gradlew :app:run --args="/path/to/custom.json"
```

**Example - testSummary2.json:**
```
Reading from: /Volumes/ssd/codebase/json-k6-trends/testSummary2.json
Writing to: /Volumes/ssd/codebase/json-k6-trends/app/src/main/resources/output/expectedOutput2.json
Successfully converted testSummary2.json to expectedOutput2.json

Converted Output:
  Test Suite: Payment Processing Tests
  Date: 2024-10-20T14:45:30Z
  Environment: Production
  Trends:
    T3 → P90: 850.1234567891, P95: 880.1234567891, P99: 945.1234567891
    T4 → P90: 520.123456789, P95: 560.123456789, P99: 615.123456789
    T5 → P90: 1050.234567891, P95: 1100.234567891, P99: 1195.234567891
```

**Output file location:**
```
app/src/main/resources/output/expectedOutput2.json
```

## Input JSON Format

The application expects k6 test summary JSON with the following structure:

```json
{
  "meta": {
    "testSuite": "Test Suite Name",
    "date": "2024-10-20T14:45:30Z",
    "environment": "Environment Name"
  },
  "summary": {
    "metrics": {
      "http_req_duration": {
        "type": "trend",
        "contains": "time",
        "values": {
          "p(90.00)": 800.19,
          "p(95.00)": 700.19,
          "p(99.99)": 846.19
        }
      },
      "T2": {
        "type": "trend",
        "values": {
          "p(90.00)": 800.19,
          "p(95.00)": 700.19,
          "p(99.99)": 846.19
        }
      },
      "T3": { /* ... */ },
      "T4": { /* ... */ },
      "T5": { /* ... */ },
      "T6": { /* ... */ }
    }
  }
}
```

## Output JSON Format

The application generates a clean, simplified output with only the extracted trends:

```json
{
  "meta": {
    "testSuite": "Test Suite Name",
    "date": "2024-10-20T14:45:30Z",
    "environment": "Environment Name"
  },
  "summary": {
    "metrics": [
      {
        "key": "T1",
        "metrics": {
          "p90": 800.19,
          "p95": 700.19,
          "p99": 846.19
        }
      },
      {
        "key": "T2",
        "metrics": { /* ... */ }
      }
    ]
  }
}
```

### Key Behaviors:

1. **Metric Mapping**: `http_req_duration` is always mapped to `T1` if present
2. **Selective Output**: Only trends that exist in the input are included in the output
3. **Auto-Naming**: Output files are automatically named based on input:
   - `testSummary.json` → `expectedOutput.json`
   - `testSummary2.json` → `expectedOutput2.json`
   - `myfile.json` → `expectedOutputmyfile.json` (removes "testSummary" prefix)

## Examples

### Example 1: Convert testSummary.json with 3 trends

**Input:** testSummary.json (has `http_req_duration`, `T2`, `T3`)
```bash
./gradlew :app:run
```
**Output:** expectedOutput.json contains T1, T2, T3

### Example 2: Convert testSummary2.json with different trends

**Input:** testSummary2.json (has `T3`, `T4`, `T5` only)
```bash
./gradlew :app:run --args="testSummary2.json"
```
**Output:** expectedOutput2.json contains only T3, T4, T5 (T1, T2, T6 excluded)

### Example 3: Custom metrics

Create a custom JSON file with only T1 and T5:
```bash
./gradlew :app:run --args="custom.json"
```
**Output:** expectedOutputcustom.json contains only T1 and T5

## Testing

Run all unit tests:
```bash
./gradlew test
```

Tests verify:
- ✅ Successful JSON reading and conversion
- ✅ Meta data extraction accuracy
- ✅ Dynamic metrics list population
- ✅ All percentile values are present and valid

## Technology Stack

- **Language**: Java 21
- **Build Tool**: Gradle 9.0+
- **JSON Processing**: Jackson Databind 2.15.2
- **Testing**: JUnit 5

## Code Quality

- ✅ **Zero Compile Warnings** - Clean compilation with no warnings
- ✅ **Type-Safe** - Uses JDK 21 pattern matching, no unchecked casts
- ✅ **Immutable** - All DTOs are Records (immutable by design)
- ✅ **Well-Documented** - JavaDoc comments on all public methods
- ✅ **Error Handling** - Proper exception handling with informative messages

## Architecture

### DTOs (Data Transfer Objects) - JDK 21 Records

- **TestSummary** - Root object containing Meta and Summary
- **Meta** - Test metadata (suite, date, environment)
- **Summary** - Contains dynamic list of metrics
- **MetricData** - Individual trend with key and metrics
- **Metrics** - Percentile values (p90, p95, p99)

### Service Layer

- **TestSummaryConverter** - Handles JSON reading and conversion
  - Type-safe deserialization using TypeReference
  - Pattern matching for type narrowing
  - Optional-based null-safe value extraction
  - Dynamic trend detection and extraction

### Application Layer

- **App** - Main entry point with CLI argument parsing
  - Command-line argument handling
  - Automatic output filename generation
  - Pattern matching for record deconstruction
  - Formatted output display

## Troubleshooting

### Build fails with "Command not found: ./gradlew"
Make sure you're in the project root directory:
```bash
cd /path/to/json-k6-trends
```

### "Input file not found" error
- For relative filenames, ensure the file exists in the project root
- For absolute paths, use the full path
- Files must be valid JSON with required structure

### JSON parsing errors
Ensure your input JSON has:
- Valid `meta` object with testSuite, date, environment
- Valid `summary.metrics` object with at least one trend
- Each trend has `values` object with p(90.00), p(95.00), p(99.99)

## Contributing

This is a demonstration project. For improvements or modifications:

1. Maintain JDK 21 feature usage
2. Keep DTOs as Records
3. Use pattern matching for type operations
4. Add tests for new functionality
5. Ensure zero compiler warnings

## License

This project is provided as-is for educational and testing purposes.

## Support

For issues or questions:
1. Check the examples section above
2. Verify input JSON format matches the specification
3. Review test cases in `AppTest.java` for usage patterns
