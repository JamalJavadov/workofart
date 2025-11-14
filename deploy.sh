#!/bin/bash

# ============================================================================
# ATT Management Module - Production Deployment Script
# ============================================================================

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Script directory
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# ============================================================================
# Helper Functions
# ============================================================================

print_header() {
    echo -e "${BLUE}=================================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}=================================================${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️  $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ️  $1${NC}"
}

# ============================================================================
# Pre-deployment Checks
# ============================================================================

check_requirements() {
    print_header "Checking Requirements"

    # Check Docker
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed"
        exit 1
    fi
    print_success "Docker: $(docker --version)"

    # Check Docker Compose
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed"
        exit 1
    fi
    print_success "Docker Compose: $(docker-compose --version)"

    # Check .env file
    if [ ! -f .env ]; then
        print_error ".env file not found"
        print_info "Create .env file with required variables"
        exit 1
    fi
    print_success ".env file found"

    echo ""
}

# ============================================================================
# Backup Function
# ============================================================================

backup_previous() {
    print_header "Creating Backup"

    BACKUP_DIR="backups/$(date +%Y%m%d_%H%M%S)"
    mkdir -p "$BACKUP_DIR"

    # Backup logs
    if [ -d logs ]; then
        cp -r logs "$BACKUP_DIR/" 2>/dev/null || true
        print_success "Logs backed up to $BACKUP_DIR"
    fi

    # Backup current container state
    if docker ps -a | grep -q management-backend; then
        docker logs management-backend > "$BACKUP_DIR/container.log" 2>&1 || true
        print_success "Container logs saved"
    fi

    echo ""
}

# ============================================================================
# Deployment Functions
# ============================================================================

pull_latest_image() {
    print_header "Pulling Latest Image"

    source .env
    IMAGE="git.att.az:5050/att/managementmodule/managementmodule-backend:latest"

    print_info "Pulling image: $IMAGE"

    if docker pull "$IMAGE"; then
        print_success "Image pulled successfully"
    else
        print_error "Failed to pull image"
        exit 1
    fi

    echo ""
}

stop_containers() {
    print_header "Stopping Existing Containers"

    if docker-compose ps | grep -q "Up"; then
        print_info "Stopping containers..."
        docker-compose down
        print_success "Containers stopped"
    else
        print_info "No running containers found"
    fi

    echo ""
}

start_containers() {
    print_header "Starting Containers"

    print_info "Starting services..."
    docker-compose up -d

    print_success "Containers started"
    echo ""

    # Show container status
    docker-compose ps
    echo ""
}

check_health() {
    print_header "Health Check"

    print_info "Waiting for application to start (max 120 seconds)..."

    MAX_ATTEMPTS=24
    ATTEMPT=0

    while [ $ATTEMPT -lt $MAX_ATTEMPTS ]; do
        if curl -f -s http://localhost:8081/actuator/health > /dev/null 2>&1; then
            print_success "Application is healthy!"

            # Show detailed health
            HEALTH_RESPONSE=$(curl -s http://localhost:8081/actuator/health)
            echo ""
            echo "Health Status:"
            echo "$HEALTH_RESPONSE" | jq '.' 2>/dev/null || echo "$HEALTH_RESPONSE"
            return 0
        fi

        ATTEMPT=$((ATTEMPT + 1))
        echo -n "."
        sleep 5
    done

    echo ""
    print_error "Application health check failed"
    print_info "Showing recent logs:"
    docker logs --tail 50 management-backend
    return 1
}

show_logs() {
    print_header "Application Logs (Last 30 lines)"
    docker logs --tail 30 management-backend
    echo ""
}

# ============================================================================
# Rollback Function
# ============================================================================

rollback() {
    print_header "Rolling Back Deployment"

    print_info "Stopping current containers..."
    docker-compose down

    print_info "Please manually restore previous version"
    print_info "Check backups directory for logs"

    exit 1
}

# ============================================================================
# Main Deployment Flow
# ============================================================================

main() {
    print_header "ATT Management Module Deployment"
    echo ""

    # Pre-checks
    check_requirements

    # Backup
    backup_previous

    # Pull latest image
    pull_latest_image

    # Stop existing containers
    stop_containers

    # Start new containers
    start_containers

    # Health check
    if check_health; then
        show_logs
        print_success "🎉 Deployment completed successfully!"
        print_info "Application is running at http://localhost:8081"
    else
        print_error "Deployment failed health check"
        read -p "Do you want to rollback? (y/n) " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            rollback
        fi
    fi
}

# ============================================================================
# Script Entry Point
# ============================================================================

# Parse arguments
case "${1:-deploy}" in
    deploy)
        main
        ;;
    backup)
        backup_previous
        ;;
    logs)
        docker logs -f management-backend
        ;;
    restart)
        docker-compose restart
        ;;
    stop)
        docker-compose down
        ;;
    status)
        docker-compose ps
        ;;
    *)
        echo "Usage: $0 {deploy|backup|logs|restart|stop|status}"
        exit 1
        ;;
esac