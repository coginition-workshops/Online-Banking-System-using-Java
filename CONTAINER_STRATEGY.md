# Container Strategy
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Platform Engineering Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document outlines the container strategy for the modernized Online Banking System. It covers Docker image design, Kubernetes deployment architecture, container registry management, security policies, and orchestration strategies to ensure a scalable, secure, and maintainable containerized application.

---

## 1. Container Architecture Overview

### 1.1 Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CONTAINER ARCHITECTURE                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Production Environment:
    ───────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         AWS EKS CLUSTER                                      │
    │                                                                              │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    INGRESS LAYER                                     │    │
    │  │  ┌─────────────────────────────────────────────────────────────┐    │    │
    │  │  │  AWS ALB Ingress Controller                                 │    │    │
    │  │  │  - TLS Termination                                          │    │    │
    │  │  │  - WAF Integration                                          │    │    │
    │  │  │  - Rate Limiting                                            │    │    │
    │  │  └─────────────────────────────────────────────────────────────┘    │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │                                    ▼                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    APPLICATION LAYER                                 │    │
    │  │                                                                      │    │
    │  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐           │    │
    │  │  │ banking-api   │  │ banking-api   │  │ banking-api   │           │    │
    │  │  │ Pod 1         │  │ Pod 2         │  │ Pod 3         │           │    │
    │  │  │               │  │               │  │               │           │    │
    │  │  │ ┌───────────┐ │  │ ┌───────────┐ │  │ ┌───────────┐ │           │    │
    │  │  │ │ Container │ │  │ │ Container │ │  │ │ Container │ │           │    │
    │  │  │ │ Java 21   │ │  │ │ Java 21   │ │  │ │ Java 21   │ │           │    │
    │  │  │ │ Spring    │ │  │ │ Spring    │ │  │ │ Spring    │ │           │    │
    │  │  │ │ Boot 3.2  │ │  │ │ Boot 3.2  │ │  │ │ Boot 3.2  │ │           │    │
    │  │  │ └───────────┘ │  │ └───────────┘ │  │ └───────────┘ │           │    │
    │  │  └───────────────┘  └───────────────┘  └───────────────┘           │    │
    │  │                                                                      │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │                                    ▼                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    DATA LAYER                                        │    │
    │  │                                                                      │    │
    │  │  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐           │    │
    │  │  │ Redis         │  │ SQL Server    │  │ Kafka         │           │    │
    │  │  │ (ElastiCache) │  │ (RDS)         │  │ (MSK)         │           │    │
    │  │  └───────────────┘  └───────────────┘  └───────────────┘           │    │
    │  │                                                                      │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Container Components

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CONTAINER COMPONENTS                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Component                 Image                           Purpose
    ─────────────────────────────────────────────────────────────────────────────────
    banking-api               bankofj/banking-api:latest      Main application
    banking-migration         bankofj/banking-migration:latest Database migrations
    banking-batch             bankofj/banking-batch:latest    Batch processing jobs
    
    Supporting Services:
    ─────────────────────────────────────────────────────────────────────────────────
    redis                     redis:7.2-alpine                Session/cache store
    prometheus                prom/prometheus:v2.48.0         Metrics collection
    grafana                   grafana/grafana:10.2.0          Metrics visualization
    jaeger                    jaegertracing/all-in-one:1.52   Distributed tracing
    
    
    Image Specifications:
    ─────────────────────
    
    banking-api:
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Base Image:      eclipse-temurin:21-jre-alpine                             │
    │  Size Target:     < 200 MB                                                  │
    │  Exposed Ports:   8080 (HTTP), 8081 (Management)                            │
    │  Health Check:    /actuator/health                                          │
    │  User:            Non-root (uid: 1000)                                      │
    │  Secrets:         Via Kubernetes Secrets / AWS Secrets Manager              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Docker Image Strategy

### 2.1 Multi-Stage Dockerfile

```dockerfile
# ============================================================================
# Dockerfile: Online Banking System API
# Multi-stage build for optimized production image
# ============================================================================

# ----------------------------------------------------------------------------
# Stage 1: Build Stage
# ----------------------------------------------------------------------------
FROM eclipse-temurin:21-jdk-alpine AS builder

# Install build dependencies
RUN apk add --no-cache maven

# Set working directory
WORKDIR /build

# Copy dependency files first (for layer caching)
COPY pom.xml .
COPY .mvn .mvn

# Download dependencies (cached unless pom.xml changes)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build application
RUN mvn clean package -DskipTests -B \
    && mv target/*.jar app.jar \
    && java -Djarmode=layertools -jar app.jar extract

# ----------------------------------------------------------------------------
# Stage 2: Runtime Stage
# ----------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine AS runtime

# Security: Create non-root user
RUN addgroup -g 1000 banking \
    && adduser -u 1000 -G banking -s /bin/sh -D banking

# Install runtime dependencies
RUN apk add --no-cache \
    curl \
    tzdata \
    && rm -rf /var/cache/apk/*

# Set timezone
ENV TZ=UTC

# Set working directory
WORKDIR /app

# Copy application layers (for efficient caching)
COPY --from=builder /build/dependencies/ ./
COPY --from=builder /build/spring-boot-loader/ ./
COPY --from=builder /build/snapshot-dependencies/ ./
COPY --from=builder /build/application/ ./

# Set ownership
RUN chown -R banking:banking /app

# Switch to non-root user
USER banking

# Expose ports
EXPOSE 8080 8081

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8081/actuator/health || exit 1

# JVM configuration
ENV JAVA_OPTS="-XX:+UseG1GC \
    -XX:MaxGCPauseMillis=200 \
    -XX:+UseStringDeduplication \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/tmp/heapdump.hprof \
    -Djava.security.egd=file:/dev/./urandom"

# Entry point
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher"]
```

### 2.2 Image Optimization

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    IMAGE OPTIMIZATION STRATEGIES                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Strategy 1: Layer Caching
    ─────────────────────────
    
    Layer Order (most stable to least stable):
    1. Base OS packages (rarely changes)
    2. JRE runtime (changes with Java updates)
    3. Application dependencies (changes with dependency updates)
    4. Application code (changes frequently)
    
    ```dockerfile
    # Good: Dependencies cached separately
    COPY pom.xml .
    RUN mvn dependency:go-offline
    COPY src ./src
    RUN mvn package
    
    # Bad: All changes invalidate cache
    COPY . .
    RUN mvn package
    ```
    
    
    Strategy 2: Spring Boot Layered JARs
    ────────────────────────────────────
    
    ```xml
    <!-- pom.xml -->
    <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
        <configuration>
            <layers>
                <enabled>true</enabled>
            </layers>
        </configuration>
    </plugin>
    ```
    
    Layer extraction:
    ```bash
    java -Djarmode=layertools -jar app.jar extract
    # Creates: dependencies/, spring-boot-loader/, snapshot-dependencies/, application/
    ```
    
    
    Strategy 3: Alpine Base Image
    ─────────────────────────────
    
    Image Size Comparison:
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Base Image                          │  Size      │  Recommendation         │
    ├──────────────────────────────────────┼────────────┼─────────────────────────┤
    │  eclipse-temurin:21-jdk              │  ~450 MB   │  Build stage only       │
    │  eclipse-temurin:21-jre              │  ~280 MB   │  Standard runtime       │
    │  eclipse-temurin:21-jre-alpine       │  ~180 MB   │  Recommended            │
    │  eclipse-temurin:21-jre-alpine + app │  ~200 MB   │  Production target      │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Strategy 4: .dockerignore
    ─────────────────────────
    
    ```
    # .dockerignore
    .git
    .gitignore
    .idea
    *.iml
    target/
    !target/*.jar
    *.md
    !README.md
    docker-compose*.yml
    Dockerfile*
    .env*
    logs/
    *.log
    ```
```

### 2.3 Build Pipeline

```yaml
# .github/workflows/docker-build.yml
name: Docker Build and Push

on:
  push:
    branches: [main, develop]
    tags: ['v*']
  pull_request:
    branches: [main]

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}

jobs:
  build:
    runs-on: ubuntu-latest
    permissions:
      contents: read
      packages: write
      security-events: write

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up Docker Buildx
        uses: docker/setup-buildx-action@v3

      - name: Log in to Container Registry
        if: github.event_name != 'pull_request'
        uses: docker/login-action@v3
        with:
          registry: ${{ env.REGISTRY }}
          username: ${{ github.actor }}
          password: ${{ secrets.GITHUB_TOKEN }}

      - name: Extract metadata
        id: meta
        uses: docker/metadata-action@v5
        with:
          images: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}
          tags: |
            type=ref,event=branch
            type=ref,event=pr
            type=semver,pattern={{version}}
            type=semver,pattern={{major}}.{{minor}}
            type=sha,prefix=

      - name: Build and push
        uses: docker/build-push-action@v5
        with:
          context: .
          push: ${{ github.event_name != 'pull_request' }}
          tags: ${{ steps.meta.outputs.tags }}
          labels: ${{ steps.meta.outputs.labels }}
          cache-from: type=gha
          cache-to: type=gha,mode=max
          platforms: linux/amd64,linux/arm64

      - name: Run Trivy vulnerability scanner
        uses: aquasecurity/trivy-action@master
        with:
          image-ref: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}:${{ github.sha }}
          format: 'sarif'
          output: 'trivy-results.sarif'

      - name: Upload Trivy scan results
        uses: github/codeql-action/upload-sarif@v2
        with:
          sarif_file: 'trivy-results.sarif'
```

---

## 3. Kubernetes Deployment Strategy

### 3.1 Namespace Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    NAMESPACE STRATEGY                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Namespace Structure:
    ────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Namespace              │  Purpose                │  Access Level           │
    ├─────────────────────────┼─────────────────────────┼─────────────────────────┤
    │  banking-prod           │  Production workloads   │  Restricted (SRE only)  │
    │  banking-staging        │  Staging environment    │  Dev + QA               │
    │  banking-dev            │  Development testing    │  All developers         │
    │  banking-monitoring     │  Observability stack    │  SRE + DevOps           │
    │  banking-system         │  Shared infrastructure  │  Platform team          │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Namespace Configuration:
    ────────────────────────
    
    ```yaml
    # namespace.yaml
    apiVersion: v1
    kind: Namespace
    metadata:
      name: banking-prod
      labels:
        name: banking-prod
        environment: production
        team: banking
      annotations:
        scheduler.alpha.kubernetes.io/defaultTolerations: '[{"key":"dedicated","operator":"Equal","value":"banking","effect":"NoSchedule"}]'
    ---
    apiVersion: v1
    kind: ResourceQuota
    metadata:
      name: banking-prod-quota
      namespace: banking-prod
    spec:
      hard:
        requests.cpu: "20"
        requests.memory: 40Gi
        limits.cpu: "40"
        limits.memory: 80Gi
        pods: "50"
        services: "20"
        secrets: "50"
        configmaps: "50"
    ---
    apiVersion: v1
    kind: LimitRange
    metadata:
      name: banking-prod-limits
      namespace: banking-prod
    spec:
      limits:
        - default:
            cpu: "1"
            memory: 1Gi
          defaultRequest:
            cpu: "250m"
            memory: 256Mi
          type: Container
    ```
```

### 3.2 Deployment Manifest

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: banking-api
  namespace: banking-prod
  labels:
    app: banking-api
    version: v1
spec:
  replicas: 3
  revisionHistoryLimit: 5
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 1
      maxUnavailable: 0
  selector:
    matchLabels:
      app: banking-api
  template:
    metadata:
      labels:
        app: banking-api
        version: v1
      annotations:
        prometheus.io/scrape: "true"
        prometheus.io/port: "8081"
        prometheus.io/path: "/actuator/prometheus"
    spec:
      serviceAccountName: banking-api
      securityContext:
        runAsNonRoot: true
        runAsUser: 1000
        runAsGroup: 1000
        fsGroup: 1000
      
      affinity:
        podAntiAffinity:
          preferredDuringSchedulingIgnoredDuringExecution:
            - weight: 100
              podAffinityTerm:
                labelSelector:
                  matchExpressions:
                    - key: app
                      operator: In
                      values:
                        - banking-api
                topologyKey: topology.kubernetes.io/zone
      
      topologySpreadConstraints:
        - maxSkew: 1
          topologyKey: topology.kubernetes.io/zone
          whenUnsatisfiable: ScheduleAnyway
          labelSelector:
            matchLabels:
              app: banking-api
      
      containers:
        - name: banking-api
          image: ghcr.io/bankofj/banking-api:v1.0.0
          imagePullPolicy: IfNotPresent
          
          ports:
            - name: http
              containerPort: 8080
              protocol: TCP
            - name: management
              containerPort: 8081
              protocol: TCP
          
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "prod"
            - name: JAVA_OPTS
              value: "-XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+UseStringDeduplication"
            - name: DB_HOST
              valueFrom:
                secretKeyRef:
                  name: banking-db-credentials
                  key: host
            - name: DB_PASSWORD
              valueFrom:
                secretKeyRef:
                  name: banking-db-credentials
                  key: password
          
          envFrom:
            - configMapRef:
                name: banking-api-config
          
          resources:
            requests:
              cpu: "500m"
              memory: 1Gi
            limits:
              cpu: "2"
              memory: 2Gi
          
          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: management
            initialDelaySeconds: 60
            periodSeconds: 10
            timeoutSeconds: 5
            failureThreshold: 3
          
          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: management
            initialDelaySeconds: 30
            periodSeconds: 5
            timeoutSeconds: 3
            failureThreshold: 3
          
          startupProbe:
            httpGet:
              path: /actuator/health
              port: management
            initialDelaySeconds: 10
            periodSeconds: 10
            timeoutSeconds: 5
            failureThreshold: 30
          
          securityContext:
            allowPrivilegeEscalation: false
            readOnlyRootFilesystem: true
            capabilities:
              drop:
                - ALL
          
          volumeMounts:
            - name: tmp
              mountPath: /tmp
            - name: logs
              mountPath: /app/logs
      
      volumes:
        - name: tmp
          emptyDir: {}
        - name: logs
          emptyDir: {}
      
      terminationGracePeriodSeconds: 60
```

### 3.3 Service and Ingress

```yaml
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: banking-api
  namespace: banking-prod
  labels:
    app: banking-api
spec:
  type: ClusterIP
  ports:
    - name: http
      port: 80
      targetPort: 8080
      protocol: TCP
    - name: management
      port: 8081
      targetPort: 8081
      protocol: TCP
  selector:
    app: banking-api
---
# ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: banking-api
  namespace: banking-prod
  annotations:
    kubernetes.io/ingress.class: alb
    alb.ingress.kubernetes.io/scheme: internet-facing
    alb.ingress.kubernetes.io/target-type: ip
    alb.ingress.kubernetes.io/certificate-arn: arn:aws:acm:us-east-1:123456789:certificate/xxx
    alb.ingress.kubernetes.io/ssl-policy: ELBSecurityPolicy-TLS13-1-2-2021-06
    alb.ingress.kubernetes.io/listen-ports: '[{"HTTPS":443}]'
    alb.ingress.kubernetes.io/ssl-redirect: '443'
    alb.ingress.kubernetes.io/healthcheck-path: /actuator/health
    alb.ingress.kubernetes.io/healthcheck-interval-seconds: '15'
    alb.ingress.kubernetes.io/healthcheck-timeout-seconds: '5'
    alb.ingress.kubernetes.io/healthy-threshold-count: '2'
    alb.ingress.kubernetes.io/unhealthy-threshold-count: '3'
spec:
  rules:
    - host: api.bankofj.com
      http:
        paths:
          - path: /
            pathType: Prefix
            backend:
              service:
                name: banking-api
                port:
                  number: 80
  tls:
    - hosts:
        - api.bankofj.com
      secretName: banking-api-tls
```

### 3.4 Horizontal Pod Autoscaler

```yaml
# hpa.yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: banking-api
  namespace: banking-prod
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: banking-api
  minReplicas: 3
  maxReplicas: 20
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 70
    - type: Resource
      resource:
        name: memory
        target:
          type: Utilization
          averageUtilization: 80
    - type: Pods
      pods:
        metric:
          name: http_requests_per_second
        target:
          type: AverageValue
          averageValue: "100"
  behavior:
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
        - type: Percent
          value: 10
          periodSeconds: 60
        - type: Pods
          value: 1
          periodSeconds: 60
      selectPolicy: Min
    scaleUp:
      stabilizationWindowSeconds: 0
      policies:
        - type: Percent
          value: 100
          periodSeconds: 15
        - type: Pods
          value: 4
          periodSeconds: 15
      selectPolicy: Max
```

---

## 4. Container Security

### 4.1 Security Policies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CONTAINER SECURITY POLICIES                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Security Layers:
    ────────────────
    
    Layer 1: Image Security
    ───────────────────────
    - Use minimal base images (Alpine)
    - Scan images for vulnerabilities (Trivy)
    - Sign images (Cosign)
    - Use immutable tags
    
    Layer 2: Runtime Security
    ─────────────────────────
    - Run as non-root user
    - Read-only root filesystem
    - Drop all capabilities
    - No privilege escalation
    
    Layer 3: Network Security
    ─────────────────────────
    - Network policies for pod isolation
    - Service mesh for mTLS
    - Ingress TLS termination
    
    Layer 4: Secrets Management
    ───────────────────────────
    - Kubernetes Secrets (encrypted at rest)
    - AWS Secrets Manager integration
    - External Secrets Operator
```

### 4.2 Pod Security Standards

```yaml
# pod-security-policy.yaml
apiVersion: policy/v1beta1
kind: PodSecurityPolicy
metadata:
  name: banking-restricted
spec:
  privileged: false
  allowPrivilegeEscalation: false
  requiredDropCapabilities:
    - ALL
  volumes:
    - 'configMap'
    - 'emptyDir'
    - 'projected'
    - 'secret'
    - 'downwardAPI'
    - 'persistentVolumeClaim'
  hostNetwork: false
  hostIPC: false
  hostPID: false
  runAsUser:
    rule: 'MustRunAsNonRoot'
  seLinux:
    rule: 'RunAsAny'
  fsGroup:
    rule: 'MustRunAs'
    ranges:
      - min: 1000
        max: 65535
  readOnlyRootFilesystem: true
---
# network-policy.yaml
apiVersion: networking.k8s.io/v1
kind: NetworkPolicy
metadata:
  name: banking-api-network-policy
  namespace: banking-prod
spec:
  podSelector:
    matchLabels:
      app: banking-api
  policyTypes:
    - Ingress
    - Egress
  ingress:
    - from:
        - namespaceSelector:
            matchLabels:
              name: banking-prod
        - podSelector:
            matchLabels:
              app: ingress-nginx
      ports:
        - protocol: TCP
          port: 8080
        - protocol: TCP
          port: 8081
  egress:
    - to:
        - namespaceSelector:
            matchLabels:
              name: banking-prod
      ports:
        - protocol: TCP
          port: 5432  # PostgreSQL
        - protocol: TCP
          port: 6379  # Redis
        - protocol: TCP
          port: 9092  # Kafka
    - to:
        - namespaceSelector: {}
          podSelector:
            matchLabels:
              k8s-app: kube-dns
      ports:
        - protocol: UDP
          port: 53
```

### 4.3 Secrets Management

```yaml
# external-secret.yaml
apiVersion: external-secrets.io/v1beta1
kind: ExternalSecret
metadata:
  name: banking-db-credentials
  namespace: banking-prod
spec:
  refreshInterval: 1h
  secretStoreRef:
    name: aws-secrets-manager
    kind: ClusterSecretStore
  target:
    name: banking-db-credentials
    creationPolicy: Owner
  data:
    - secretKey: host
      remoteRef:
        key: banking/prod/database
        property: host
    - secretKey: username
      remoteRef:
        key: banking/prod/database
        property: username
    - secretKey: password
      remoteRef:
        key: banking/prod/database
        property: password
---
# cluster-secret-store.yaml
apiVersion: external-secrets.io/v1beta1
kind: ClusterSecretStore
metadata:
  name: aws-secrets-manager
spec:
  provider:
    aws:
      service: SecretsManager
      region: us-east-1
      auth:
        jwt:
          serviceAccountRef:
            name: external-secrets
            namespace: banking-system
```

---

## 5. Container Registry

### 5.1 Registry Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CONTAINER REGISTRY STRATEGY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Registry Selection:
    ───────────────────
    
    Primary: Amazon ECR (Elastic Container Registry)
    - Native AWS integration
    - IAM-based authentication
    - Vulnerability scanning
    - Image lifecycle policies
    
    Secondary: GitHub Container Registry (ghcr.io)
    - CI/CD integration
    - Open source visibility
    - Cross-cloud portability
    
    
    Repository Structure:
    ─────────────────────
    
    123456789.dkr.ecr.us-east-1.amazonaws.com/
    ├── bankofj/
    │   ├── banking-api          # Main application
    │   ├── banking-migration    # Database migrations
    │   ├── banking-batch        # Batch jobs
    │   └── banking-tools        # Utility containers
    
    
    Tagging Strategy:
    ─────────────────
    
    Tag Format: <version>-<build>-<commit>
    
    Examples:
    - v1.0.0                     # Release version
    - v1.0.0-123-abc1234         # Build with commit
    - main-456-def5678           # Branch build
    - pr-789-ghi9012             # PR build
    - latest                     # Latest main build (dev only)
    
    
    Lifecycle Policy:
    ─────────────────
    
    ```json
    {
      "rules": [
        {
          "rulePriority": 1,
          "description": "Keep last 10 release images",
          "selection": {
            "tagStatus": "tagged",
            "tagPrefixList": ["v"],
            "countType": "imageCountMoreThan",
            "countNumber": 10
          },
          "action": {
            "type": "expire"
          }
        },
        {
          "rulePriority": 2,
          "description": "Expire untagged images older than 7 days",
          "selection": {
            "tagStatus": "untagged",
            "countType": "sinceImagePushed",
            "countUnit": "days",
            "countNumber": 7
          },
          "action": {
            "type": "expire"
          }
        },
        {
          "rulePriority": 3,
          "description": "Expire PR images older than 14 days",
          "selection": {
            "tagStatus": "tagged",
            "tagPrefixList": ["pr-"],
            "countType": "sinceImagePushed",
            "countUnit": "days",
            "countNumber": 14
          },
          "action": {
            "type": "expire"
          }
        }
      ]
    }
    ```
```

---

## 6. Deployment Strategies

### 6.1 Blue-Green Deployment

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BLUE-GREEN DEPLOYMENT                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Deployment Flow:
    ────────────────
    
    Step 1: Initial State (Blue Active)
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     Traffic ──▶ ┌─────────────┐                                             │
    │                 │  Service    │                                             │
    │                 │  (selector: │                                             │
    │                 │   blue)     │                                             │
    │                 └──────┬──────┘                                             │
    │                        │                                                     │
    │                        ▼                                                     │
    │     ┌─────────────────────────────────────────────────────────────────┐     │
    │     │  Blue Deployment (v1.0.0)                                        │     │
    │     │  ┌─────┐ ┌─────┐ ┌─────┐                                        │     │
    │     │  │Pod 1│ │Pod 2│ │Pod 3│                                        │     │
    │     │  └─────┘ └─────┘ └─────┘                                        │     │
    │     └─────────────────────────────────────────────────────────────────┘     │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Step 2: Deploy Green (v1.1.0)
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     Traffic ──▶ ┌─────────────┐                                             │
    │                 │  Service    │                                             │
    │                 │  (selector: │                                             │
    │                 │   blue)     │                                             │
    │                 └──────┬──────┘                                             │
    │                        │                                                     │
    │                        ▼                                                     │
    │     ┌─────────────────────────────────────────────────────────────────┐     │
    │     │  Blue Deployment (v1.0.0) - ACTIVE                               │     │
    │     │  ┌─────┐ ┌─────┐ ┌─────┐                                        │     │
    │     │  │Pod 1│ │Pod 2│ │Pod 3│                                        │     │
    │     │  └─────┘ └─────┘ └─────┘                                        │     │
    │     └─────────────────────────────────────────────────────────────────┘     │
    │                                                                              │
    │     ┌─────────────────────────────────────────────────────────────────┐     │
    │     │  Green Deployment (v1.1.0) - STANDBY                             │     │
    │     │  ┌─────┐ ┌─────┐ ┌─────┐                                        │     │
    │     │  │Pod 1│ │Pod 2│ │Pod 3│                                        │     │
    │     │  └─────┘ └─────┘ └─────┘                                        │     │
    │     └─────────────────────────────────────────────────────────────────┘     │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Step 3: Switch Traffic to Green
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     Traffic ──▶ ┌─────────────┐                                             │
    │                 │  Service    │                                             │
    │                 │  (selector: │                                             │
    │                 │   green)    │  ◀── Selector updated                       │
    │                 └──────┬──────┘                                             │
    │                        │                                                     │
    │                        ▼                                                     │
    │     ┌─────────────────────────────────────────────────────────────────┐     │
    │     │  Green Deployment (v1.1.0) - ACTIVE                              │     │
    │     │  ┌─────┐ ┌─────┐ ┌─────┐                                        │     │
    │     │  │Pod 1│ │Pod 2│ │Pod 3│                                        │     │
    │     │  └─────┘ └─────┘ └─────┘                                        │     │
    │     └─────────────────────────────────────────────────────────────────┘     │
    │                                                                              │
    │     ┌─────────────────────────────────────────────────────────────────┐     │
    │     │  Blue Deployment (v1.0.0) - STANDBY (rollback ready)             │     │
    │     │  ┌─────┐ ┌─────┐ ┌─────┐                                        │     │
    │     │  │Pod 1│ │Pod 2│ │Pod 3│                                        │     │
    │     │  └─────┘ └─────┘ └─────┘                                        │     │
    │     └─────────────────────────────────────────────────────────────────┘     │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 6.2 Canary Deployment

```yaml
# canary-deployment.yaml (using Argo Rollouts)
apiVersion: argoproj.io/v1alpha1
kind: Rollout
metadata:
  name: banking-api
  namespace: banking-prod
spec:
  replicas: 10
  selector:
    matchLabels:
      app: banking-api
  template:
    metadata:
      labels:
        app: banking-api
    spec:
      containers:
        - name: banking-api
          image: ghcr.io/bankofj/banking-api:v1.1.0
          ports:
            - containerPort: 8080
  strategy:
    canary:
      steps:
        - setWeight: 5
        - pause: {duration: 5m}
        - setWeight: 10
        - pause: {duration: 10m}
        - setWeight: 25
        - pause: {duration: 10m}
        - setWeight: 50
        - pause: {duration: 10m}
        - setWeight: 75
        - pause: {duration: 10m}
        - setWeight: 100
      analysis:
        templates:
          - templateName: success-rate
        startingStep: 1
        args:
          - name: service-name
            value: banking-api
      trafficRouting:
        nginx:
          stableIngress: banking-api-stable
          annotationPrefix: nginx.ingress.kubernetes.io
---
# analysis-template.yaml
apiVersion: argoproj.io/v1alpha1
kind: AnalysisTemplate
metadata:
  name: success-rate
  namespace: banking-prod
spec:
  args:
    - name: service-name
  metrics:
    - name: success-rate
      interval: 1m
      successCondition: result[0] >= 0.99
      failureLimit: 3
      provider:
        prometheus:
          address: http://prometheus.banking-monitoring:9090
          query: |
            sum(rate(http_server_requests_seconds_count{
              service="{{args.service-name}}",
              status=~"2.."
            }[5m])) /
            sum(rate(http_server_requests_seconds_count{
              service="{{args.service-name}}"
            }[5m]))
    - name: latency-p99
      interval: 1m
      successCondition: result[0] <= 500
      failureLimit: 3
      provider:
        prometheus:
          address: http://prometheus.banking-monitoring:9090
          query: |
            histogram_quantile(0.99,
              sum(rate(http_server_requests_seconds_bucket{
                service="{{args.service-name}}"
              }[5m])) by (le)
            ) * 1000
```

---

## 7. Monitoring and Observability

### 7.1 Container Metrics

```yaml
# prometheus-servicemonitor.yaml
apiVersion: monitoring.coreos.com/v1
kind: ServiceMonitor
metadata:
  name: banking-api
  namespace: banking-monitoring
  labels:
    release: prometheus
spec:
  selector:
    matchLabels:
      app: banking-api
  namespaceSelector:
    matchNames:
      - banking-prod
  endpoints:
    - port: management
      path: /actuator/prometheus
      interval: 15s
      scrapeTimeout: 10s
---
# grafana-dashboard-configmap.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: banking-api-dashboard
  namespace: banking-monitoring
  labels:
    grafana_dashboard: "1"
data:
  banking-api.json: |
    {
      "dashboard": {
        "title": "Banking API Dashboard",
        "panels": [
          {
            "title": "Request Rate",
            "type": "graph",
            "targets": [
              {
                "expr": "sum(rate(http_server_requests_seconds_count{service=\"banking-api\"}[5m])) by (uri)",
                "legendFormat": "{{uri}}"
              }
            ]
          },
          {
            "title": "Response Time (p99)",
            "type": "graph",
            "targets": [
              {
                "expr": "histogram_quantile(0.99, sum(rate(http_server_requests_seconds_bucket{service=\"banking-api\"}[5m])) by (le, uri))",
                "legendFormat": "{{uri}}"
              }
            ]
          },
          {
            "title": "Error Rate",
            "type": "graph",
            "targets": [
              {
                "expr": "sum(rate(http_server_requests_seconds_count{service=\"banking-api\",status=~\"5..\"}[5m])) / sum(rate(http_server_requests_seconds_count{service=\"banking-api\"}[5m]))",
                "legendFormat": "Error Rate"
              }
            ]
          },
          {
            "title": "JVM Memory",
            "type": "graph",
            "targets": [
              {
                "expr": "jvm_memory_used_bytes{service=\"banking-api\"}",
                "legendFormat": "{{area}} - {{id}}"
              }
            ]
          }
        ]
      }
    }
```

---

## 8. Related Documents

| Document | Purpose |
|----------|---------|
| TARGET_ARCHITECTURE_DETAILED.md | Target architecture design |
| CI_CD_PIPELINE.md | CI/CD pipeline configuration |
| PERFORMANCE_BASELINE.md | Performance requirements |
| MODULE_DESIGN.md | Module specifications |

---

**Document Owner:** Platform Engineering Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 2 completion  
**Status:** Approved
