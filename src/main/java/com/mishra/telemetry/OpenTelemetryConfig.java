package com.mishra.telemetry;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.propagation.ContextPropagators;
import io.opentelemetry.exporter.zipkin.ZipkinSpanExporter;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import io.opentelemetry.semconv.ResourceAttributes;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class OpenTelemetryConfig implements ServletContextListener {

    private static final String SERVICE_NAME = "online-banking-system";
    private static final String DEFAULT_ZIPKIN_ENDPOINT = "http://localhost:9411/api/v2/spans";
    
    private static OpenTelemetry openTelemetry;
    private static Tracer tracer;
    private static boolean tracingEnabled = false;
    private static SdkTracerProvider tracerProvider;

    public OpenTelemetryConfig() {
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        initialize();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (tracerProvider != null) {
            tracerProvider.close();
        }
    }

    public static synchronized void initialize() {
        if (openTelemetry != null) {
            return;
        }

        String tracingMode = System.getProperty("tracing.mode", System.getenv().getOrDefault("TRACING_MODE", "off"));
        tracingEnabled = "trace".equalsIgnoreCase(tracingMode) || "on".equalsIgnoreCase(tracingMode);

        if (!tracingEnabled) {
            openTelemetry = OpenTelemetry.noop();
            tracer = openTelemetry.getTracer(SERVICE_NAME);
            System.out.println("OpenTelemetry: Tracing is DISABLED. Set TRACING_MODE=trace or -Dtracing.mode=trace to enable.");
            return;
        }

        String zipkinEndpoint = System.getProperty("zipkin.endpoint", 
            System.getenv().getOrDefault("ZIPKIN_ENDPOINT", DEFAULT_ZIPKIN_ENDPOINT));

        Resource resource = Resource.getDefault()
            .merge(Resource.create(Attributes.of(
                ResourceAttributes.SERVICE_NAME, SERVICE_NAME,
                ResourceAttributes.SERVICE_VERSION, "1.0.0"
            )));

        ZipkinSpanExporter zipkinExporter = ZipkinSpanExporter.builder()
            .setEndpoint(zipkinEndpoint)
            .build();

        tracerProvider = SdkTracerProvider.builder()
            .addSpanProcessor(BatchSpanProcessor.builder(zipkinExporter).build())
            .setResource(resource)
            .setSampler(Sampler.alwaysOn())
            .build();

        openTelemetry = OpenTelemetrySdk.builder()
            .setTracerProvider(tracerProvider)
            .setPropagators(ContextPropagators.create(W3CTraceContextPropagator.getInstance()))
            .buildAndRegisterGlobal();

        tracer = openTelemetry.getTracer(SERVICE_NAME, "1.0.0");

        System.out.println("OpenTelemetry: Tracing is ENABLED. Zipkin endpoint: " + zipkinEndpoint);
    }

    public static OpenTelemetry getOpenTelemetry() {
        if (openTelemetry == null) {
            initialize();
        }
        return openTelemetry;
    }

    public static Tracer getTracer() {
        if (tracer == null) {
            initialize();
        }
        return tracer;
    }

    public static Tracer getTracer(String instrumentationName) {
        return getOpenTelemetry().getTracer(instrumentationName);
    }

    public static boolean isTracingEnabled() {
        if (openTelemetry == null) {
            initialize();
        }
        return tracingEnabled;
    }
}
