package com.DoAn1.ManagementService.config;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;

@Component
public class GrpcServerLifecycle implements SmartLifecycle {
    private static final Logger log = LoggerFactory.getLogger(GrpcServerLifecycle.class);

    private final GrpcServerProperties properties;
    private final List<BindableService> bindableServices;

    private volatile boolean running;
    private Server server;

    public GrpcServerLifecycle(GrpcServerProperties properties, List<BindableService> bindableServices) {
        this.properties = properties;
        this.bindableServices = bindableServices;
    }

    @Override
    public void start() {
        if (running || !properties.isEnabled()) {
            if (!properties.isEnabled()) {
                log.info(">>> gRPC server is disabled by configuration");
            }
            return;
        }

        if (bindableServices.isEmpty()) {
            log.info(">>> No gRPC services registered, skipping gRPC server startup");
            return;
        }

        try {
            ServerBuilder<?> builder = ServerBuilder.forPort(properties.getPort());
            bindableServices.forEach(builder::addService);
            server = builder.build().start();
            running = true;
            log.info(">>> gRPC server started on port {} with {} service(s)", properties.getPort(),
                    bindableServices.size());
        } catch (IOException exception) {
            throw new IllegalStateException("Khong the khoi dong gRPC server tren cong " + properties.getPort(),
                    exception);
        }
    }

    @Override
    public void stop() {
        if (server == null) {
            running = false;
            return;
        }

        try {
            server.shutdown();
            if (!server.awaitTermination(5, TimeUnit.SECONDS)) {
                server.shutdownNow();
            }
            log.info(">>> gRPC server stopped");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            server.shutdownNow();
            log.warn(">>> Interrupted while stopping gRPC server");
        } finally {
            running = false;
            server = null;
        }
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }
}
