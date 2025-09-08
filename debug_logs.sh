#!/bin/bash

# Bible Pal App - Debug Log Filter Script
# This script filters Android logs to show only relevant authentication and profile logs

echo "🔍 Bible Pal Debug Log Filter"
echo "=============================="
echo ""

# Colors for better readability
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Function to show usage
show_usage() {
    echo "Usage: $0 [option]"
    echo ""
    echo "Options:"
    echo "  profile     - Filter Profile screen logs only"
    echo "  auth        - Filter Authentication logs only"
    echo "  errors      - Filter Error logs only"
    echo "  all         - Filter all app-related logs (default)"
    echo "  clear       - Clear logcat buffer"
    echo "  help        - Show this help message"
    echo ""
    echo "Examples:"
    echo "  $0 profile  # Show only profile-related logs"
    echo "  $0 errors   # Show only error logs"
    echo "  $0 clear    # Clear logs and start fresh"
    echo ""
}

# Function to clear logs
clear_logs() {
    echo "🧹 Clearing logcat buffer..."
    adb logcat -c
    echo "✅ Logs cleared!"
    echo ""
}

# Function to filter profile logs
filter_profile_logs() {
    echo "👤 Filtering Profile-related logs..."
    echo "📱 Tags: ProfileScreen, ProfileViewModel"
    echo "🔄 Press Ctrl+C to stop"
    echo ""
    
    adb logcat -s ProfileScreen:* ProfileViewModel:* | while read line; do
        # Color code different log levels
        if [[ $line == *"💥"* ]] || [[ $line == *"❌"* ]] || [[ $line == *"E/"* ]]; then
            echo -e "${RED}$line${NC}"
        elif [[ $line == *"✅"* ]] || [[ $line == *"🚀"* ]]; then
            echo -e "${GREEN}$line${NC}"
        elif [[ $line == *"🔄"* ]] || [[ $line == *"⏳"* ]]; then
            echo -e "${YELLOW}$line${NC}"
        elif [[ $line == *"📱"* ]] || [[ $line == *"👤"* ]]; then
            echo -e "${BLUE}$line${NC}"
        else
            echo "$line"
        fi
    done
}

# Function to filter auth logs
filter_auth_logs() {
    echo "🔐 Filtering Authentication-related logs..."
    echo "📱 Tags: AuthRepository, AuthManager, AuthViewModel, NetworkModule"
    echo "🔄 Press Ctrl+C to stop"
    echo ""
    
    adb logcat -s AuthRepository:* AuthManager:* AuthViewModel:* NetworkModule:* | while read line; do
        # Color code different log levels
        if [[ $line == *"💥"* ]] || [[ $line == *"❌"* ]] || [[ $line == *"E/"* ]]; then
            echo -e "${RED}$line${NC}"
        elif [[ $line == *"✅"* ]] || [[ $line == *"🚀"* ]]; then
            echo -e "${GREEN}$line${NC}"
        elif [[ $line == *"🔄"* ]] || [[ $line == *"⏳"* ]]; then
            echo -e "${YELLOW}$line${NC}"
        elif [[ $line == *"📱"* ]] || [[ $line == *"🔐"* ]]; then
            echo -e "${BLUE}$line${NC}"
        else
            echo "$line"
        fi
    done
}

# Function to filter error logs
filter_error_logs() {
    echo "🚨 Filtering Error logs only..."
    echo "📱 Showing: Errors, Exceptions, Crashes"
    echo "🔄 Press Ctrl+C to stop"
    echo ""
    
    adb logcat *:E | grep -E "bible_pal|ProfileScreen|ProfileViewModel|AuthRepository|AuthManager|Exception|Error|💥|❌" | while read line; do
        echo -e "${RED}$line${NC}"
    done
}

# Function to filter all app logs
filter_all_logs() {
    echo "📱 Filtering ALL Bible Pal app logs..."
    echo "📱 Tags: ProfileScreen, ProfileViewModel, AuthRepository, AuthManager, AuthViewModel, NetworkModule"
    echo "🔄 Press Ctrl+C to stop"
    echo ""
    
    adb logcat -s ProfileScreen:* ProfileViewModel:* AuthRepository:* AuthManager:* AuthViewModel:* NetworkModule:* | while read line; do
        # Color code different log levels and operations
        if [[ $line == *"💥"* ]] || [[ $line == *"❌"* ]] || [[ $line == *"E/"* ]]; then
            echo -e "${RED}$line${NC}"
        elif [[ $line == *"✅"* ]] || [[ $line == *"🚀"* ]]; then
            echo -e "${GREEN}$line${NC}"
        elif [[ $line == *"🔄"* ]] || [[ $line == *"⏳"* ]]; then
            echo -e "${YELLOW}$line${NC}"
        elif [[ $line == *"📱"* ]] || [[ $line == *"👤"* ]] || [[ $line == *"🔐"* ]]; then
            echo -e "${BLUE}$line${NC}"
        elif [[ $line == *"🌐"* ]] || [[ $line == *"📤"* ]] || [[ $line == *"📥"* ]]; then
            echo -e "${CYAN}$line${NC}"
        elif [[ $line == *"🚪"* ]] || [[ $line == *"🧹"* ]]; then
            echo -e "${PURPLE}$line${NC}"
        else
            echo "$line"
        fi
    done
}

# Check if adb is available
if ! command -v adb &> /dev/null; then
    echo "❌ Error: adb (Android Debug Bridge) is not installed or not in PATH"
    echo "Please install Android SDK platform-tools"
    exit 1
fi

# Check if device is connected
if ! adb devices | grep -q "device$"; then
    echo "❌ Error: No Android device connected or device not authorized"
    echo "Please connect your device and enable USB debugging"
    exit 1
fi

# Parse command line arguments
case "${1:-all}" in
    "profile")
        filter_profile_logs
        ;;
    "auth")
        filter_auth_logs
        ;;
    "errors")
        filter_error_logs
        ;;
    "all")
        filter_all_logs
        ;;
    "clear")
        clear_logs
        ;;
    "help"|"-h"|"--help")
        show_usage
        ;;
    *)
        echo "❌ Unknown option: $1"
        echo ""
        show_usage
        exit 1
        ;;
esac
