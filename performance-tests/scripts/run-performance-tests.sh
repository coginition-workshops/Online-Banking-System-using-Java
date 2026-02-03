#!/bin/bash

# Online Banking System - Performance Test Runner Script
# This script runs JMeter performance tests against the banking APIs

set -e

# Default configuration
HOST="${HOST:-localhost}"
PORT="${PORT:-8080}"
CONTEXT="${CONTEXT:-/CSCI6810}"
THREADS="${THREADS:-10}"
RAMP_UP="${RAMP_UP:-30}"
LOOPS="${LOOPS:-5}"
JMETER_HOME="${JMETER_HOME:-}"
OUTPUT_DIR="$(dirname "$0")/../reports"
TEST_PLAN="$(dirname "$0")/../jmeter/banking-api-test-plan.jmx"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

print_usage() {
    echo "Usage: $0 [OPTIONS]"
    echo ""
    echo "Options:"
    echo "  -h, --host HOST        Target server host (default: localhost)"
    echo "  -p, --port PORT        Target server port (default: 8080)"
    echo "  -c, --context PATH     Application context path (default: /CSCI6810)"
    echo "  -t, --threads NUM      Number of concurrent threads (default: 10)"
    echo "  -r, --rampup SEC       Ramp-up period in seconds (default: 30)"
    echo "  -l, --loops NUM        Number of loop iterations (default: 5)"
    echo "  -j, --jmeter PATH      Path to JMeter installation"
    echo "  -o, --output DIR       Output directory for reports (default: ../reports)"
    echo "  --help                 Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 -h localhost -p 8080 -t 20 -l 10"
    echo "  $0 --host production.example.com --port 443 --threads 50"
    echo ""
    echo "Environment Variables:"
    echo "  JMETER_HOME           Path to JMeter installation directory"
    echo "  HOST                  Target server host"
    echo "  PORT                  Target server port"
    echo "  CONTEXT               Application context path"
    echo "  THREADS               Number of concurrent threads"
    echo "  RAMP_UP               Ramp-up period in seconds"
    echo "  LOOPS                 Number of loop iterations"
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        -h|--host)
            HOST="$2"
            shift 2
            ;;
        -p|--port)
            PORT="$2"
            shift 2
            ;;
        -c|--context)
            CONTEXT="$2"
            shift 2
            ;;
        -t|--threads)
            THREADS="$2"
            shift 2
            ;;
        -r|--rampup)
            RAMP_UP="$2"
            shift 2
            ;;
        -l|--loops)
            LOOPS="$2"
            shift 2
            ;;
        -j|--jmeter)
            JMETER_HOME="$2"
            shift 2
            ;;
        -o|--output)
            OUTPUT_DIR="$2"
            shift 2
            ;;
        --help)
            print_usage
            exit 0
            ;;
        *)
            echo -e "${RED}Unknown option: $1${NC}"
            print_usage
            exit 1
            ;;
    esac
done

# Find JMeter executable
find_jmeter() {
    if [[ -n "$JMETER_HOME" ]] && [[ -f "$JMETER_HOME/bin/jmeter" ]]; then
        echo "$JMETER_HOME/bin/jmeter"
        return 0
    fi
    
    # Check common installation paths
    local paths=(
        "/opt/jmeter/bin/jmeter"
        "/usr/local/jmeter/bin/jmeter"
        "/usr/share/jmeter/bin/jmeter"
        "$HOME/apache-jmeter/bin/jmeter"
        "$HOME/jmeter/bin/jmeter"
    )
    
    for path in "${paths[@]}"; do
        if [[ -f "$path" ]]; then
            echo "$path"
            return 0
        fi
    done
    
    # Check if jmeter is in PATH
    if command -v jmeter &> /dev/null; then
        echo "jmeter"
        return 0
    fi
    
    return 1
}

# Main execution
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Online Banking System Performance Tests${NC}"
echo -e "${GREEN}========================================${NC}"
echo ""

# Find JMeter
JMETER_CMD=$(find_jmeter) || {
    echo -e "${RED}Error: JMeter not found!${NC}"
    echo ""
    echo "Please install JMeter and either:"
    echo "  1. Set JMETER_HOME environment variable"
    echo "  2. Add JMeter to your PATH"
    echo "  3. Use the -j/--jmeter option"
    echo ""
    echo "Download JMeter from: https://jmeter.apache.org/download_jmeter.cgi"
    exit 1
}

echo -e "${GREEN}JMeter found at: ${JMETER_CMD}${NC}"
echo ""

# Verify test plan exists
if [[ ! -f "$TEST_PLAN" ]]; then
    echo -e "${RED}Error: Test plan not found at: $TEST_PLAN${NC}"
    exit 1
fi

# Create output directory
mkdir -p "$OUTPUT_DIR"

# Generate timestamp for report files
TIMESTAMP=$(date +%Y%m%d_%H%M%S)
RESULTS_FILE="$OUTPUT_DIR/results_${TIMESTAMP}.jtl"
REPORT_DIR="$OUTPUT_DIR/html_report_${TIMESTAMP}"
LOG_FILE="$OUTPUT_DIR/jmeter_${TIMESTAMP}.log"

echo -e "${YELLOW}Test Configuration:${NC}"
echo "  Host:        $HOST"
echo "  Port:        $PORT"
echo "  Context:     $CONTEXT"
echo "  Threads:     $THREADS"
echo "  Ramp-up:     $RAMP_UP seconds"
echo "  Loops:       $LOOPS"
echo "  Test Plan:   $TEST_PLAN"
echo "  Results:     $RESULTS_FILE"
echo "  Report:      $REPORT_DIR"
echo ""

echo -e "${GREEN}Starting performance tests...${NC}"
echo ""

# Run JMeter in non-GUI mode
"$JMETER_CMD" -n \
    -t "$TEST_PLAN" \
    -l "$RESULTS_FILE" \
    -j "$LOG_FILE" \
    -Jhost="$HOST" \
    -Jport="$PORT" \
    -Jcontext="$CONTEXT" \
    -Jthreads="$THREADS" \
    -Jrampup="$RAMP_UP" \
    -Jloops="$LOOPS" \
    -e -o "$REPORT_DIR"

# Check if tests completed successfully
if [[ $? -eq 0 ]]; then
    echo ""
    echo -e "${GREEN}========================================${NC}"
    echo -e "${GREEN}Performance tests completed successfully!${NC}"
    echo -e "${GREEN}========================================${NC}"
    echo ""
    echo "Results saved to:"
    echo "  - JTL Results: $RESULTS_FILE"
    echo "  - HTML Report: $REPORT_DIR/index.html"
    echo "  - JMeter Log:  $LOG_FILE"
    echo ""
    echo "Open the HTML report in a browser to view detailed results."
else
    echo ""
    echo -e "${RED}Performance tests failed!${NC}"
    echo "Check the log file for details: $LOG_FILE"
    exit 1
fi
