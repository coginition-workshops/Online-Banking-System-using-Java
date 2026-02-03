#!/bin/bash

# Online Banking System - Load Test Scenarios
# This script provides predefined load test scenarios

set -e

SCRIPT_DIR="$(dirname "$0")"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

print_usage() {
    echo "Usage: $0 <scenario> [OPTIONS]"
    echo ""
    echo "Scenarios:"
    echo "  smoke       - Quick smoke test (5 users, 1 loop)"
    echo "  light       - Light load test (10 users, 5 loops)"
    echo "  medium      - Medium load test (25 users, 10 loops)"
    echo "  heavy       - Heavy load test (50 users, 20 loops)"
    echo "  stress      - Stress test (100 users, 30 loops)"
    echo "  endurance   - Endurance test (20 users, 100 loops)"
    echo "  custom      - Custom configuration (use additional options)"
    echo ""
    echo "Options:"
    echo "  -h, --host HOST        Target server host (default: localhost)"
    echo "  -p, --port PORT        Target server port (default: 8080)"
    echo "  -c, --context PATH     Application context path (default: /CSCI6810)"
    echo "  -t, --threads NUM      Number of threads (for custom scenario)"
    echo "  -l, --loops NUM        Number of loops (for custom scenario)"
    echo "  -r, --rampup SEC       Ramp-up period (for custom scenario)"
    echo ""
    echo "Examples:"
    echo "  $0 smoke"
    echo "  $0 medium -h production.example.com -p 443"
    echo "  $0 custom -t 30 -l 15 -r 60"
}

# Default values
HOST="localhost"
PORT="8080"
CONTEXT="/CSCI6810"
THREADS=""
LOOPS=""
RAMP_UP=""

# Parse scenario
if [[ $# -lt 1 ]]; then
    print_usage
    exit 1
fi

SCENARIO="$1"
shift

# Parse additional options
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
        -l|--loops)
            LOOPS="$2"
            shift 2
            ;;
        -r|--rampup)
            RAMP_UP="$2"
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

# Set scenario parameters
case $SCENARIO in
    smoke)
        echo -e "${BLUE}Running Smoke Test${NC}"
        echo "Quick validation with minimal load"
        THREADS="${THREADS:-5}"
        LOOPS="${LOOPS:-1}"
        RAMP_UP="${RAMP_UP:-5}"
        ;;
    light)
        echo -e "${BLUE}Running Light Load Test${NC}"
        echo "Light load to verify basic performance"
        THREADS="${THREADS:-10}"
        LOOPS="${LOOPS:-5}"
        RAMP_UP="${RAMP_UP:-30}"
        ;;
    medium)
        echo -e "${BLUE}Running Medium Load Test${NC}"
        echo "Moderate load to test typical usage patterns"
        THREADS="${THREADS:-25}"
        LOOPS="${LOOPS:-10}"
        RAMP_UP="${RAMP_UP:-60}"
        ;;
    heavy)
        echo -e "${BLUE}Running Heavy Load Test${NC}"
        echo "Heavy load to test system under pressure"
        THREADS="${THREADS:-50}"
        LOOPS="${LOOPS:-20}"
        RAMP_UP="${RAMP_UP:-120}"
        ;;
    stress)
        echo -e "${BLUE}Running Stress Test${NC}"
        echo "Stress test to find system breaking points"
        THREADS="${THREADS:-100}"
        LOOPS="${LOOPS:-30}"
        RAMP_UP="${RAMP_UP:-180}"
        ;;
    endurance)
        echo -e "${BLUE}Running Endurance Test${NC}"
        echo "Long-running test to detect memory leaks and degradation"
        THREADS="${THREADS:-20}"
        LOOPS="${LOOPS:-100}"
        RAMP_UP="${RAMP_UP:-60}"
        ;;
    custom)
        echo -e "${BLUE}Running Custom Load Test${NC}"
        if [[ -z "$THREADS" ]] || [[ -z "$LOOPS" ]]; then
            echo -e "${RED}Error: Custom scenario requires --threads and --loops${NC}"
            print_usage
            exit 1
        fi
        RAMP_UP="${RAMP_UP:-30}"
        ;;
    *)
        echo -e "${RED}Unknown scenario: $SCENARIO${NC}"
        print_usage
        exit 1
        ;;
esac

echo ""
echo -e "${YELLOW}Configuration:${NC}"
echo "  Scenario:  $SCENARIO"
echo "  Host:      $HOST"
echo "  Port:      $PORT"
echo "  Context:   $CONTEXT"
echo "  Threads:   $THREADS"
echo "  Loops:     $LOOPS"
echo "  Ramp-up:   $RAMP_UP seconds"
echo ""

# Run the performance test
"$SCRIPT_DIR/run-performance-tests.sh" \
    --host "$HOST" \
    --port "$PORT" \
    --context "$CONTEXT" \
    --threads "$THREADS" \
    --loops "$LOOPS" \
    --rampup "$RAMP_UP"
