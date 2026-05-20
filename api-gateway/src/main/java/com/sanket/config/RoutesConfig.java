package com.sanket.config;

import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpClient;
import io.vertx.core.http.HttpClientOptions;
import io.vertx.core.http.HttpMethod;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;
import io.vertx.ext.web.handler.BodyHandler;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jboss.logging.Logger;

import java.util.Map;

/**
 * API Gateway routing configuration using Vert.x Router + HttpClient proxy.
 *
 * Routes:
 *   /api/patient/**       → patient-service     (localhost:8081)
 *   /api/doctor/**        → doctor-service      (localhost:8082)
 *   /api/appointment/**   → appointment-service  (localhost:8083)
 *   /api/message/**       → message-service     (localhost:8084)
 */
@ApplicationScoped
public class RoutesConfig {

    private static final Logger LOG = Logger.getLogger(RoutesConfig.class);

    private static final Map<String, Integer> ROUTES = Map.of(
            "/api/patient", 8081,
            "/api/doctor", 8082,
            "/api/appointment", 8083,
            "/api/message", 8084
    );

    void init(@Observes Router router, Vertx vertx) {
        LOG.info("Configuring API Gateway routes...");

        router.route().handler(BodyHandler.create());

        ROUTES.forEach((prefix, port) -> {
            router.route(prefix + "/*").handler(ctx -> proxyRequest(ctx, vertx, "localhost", port, prefix));
            LOG.infof("  Route: %s/* → localhost:%d", prefix, port);
        });

        router.get("/health").handler(ctx ->
                ctx.response()
                        .putHeader("content-type", "application/json")
                        .end("{\"status\":\"UP\",\"service\":\"api-gateway\"}")
        );

        LOG.info("API Gateway routes configured successfully.");
    }

    private void proxyRequest(RoutingContext ctx, Vertx vertx, String host, int port, String prefix) {
        // Strip prefix: /api/patient/auth/login → /auth/login
        String targetPath = ctx.request().path().substring(prefix.length());
        if (targetPath.isEmpty()) targetPath = "/";
        String query = ctx.request().query();
        String uri = query != null ? targetPath + "?" + query : targetPath;

        HttpClient client = vertx.createHttpClient(new HttpClientOptions()
                .setDefaultHost(host)
                .setDefaultPort(port));

        HttpMethod method = ctx.request().method();
        Buffer body = ctx.body().buffer();

        client.request(method, port, host, uri)
                .onSuccess(req -> {
                    // Forward headers
                    ctx.request().headers().forEach(entry ->
                            req.putHeader(entry.getKey(), entry.getValue()));
                    req.putHeader("X-Forwarded-For", ctx.request().remoteAddress().host());

                    // Send with or without body
                    var future = (body != null && body.length() > 0)
                            ? req.send(body)
                            : req.send();

                    future.onSuccess(resp -> {
                        ctx.response().setStatusCode(resp.statusCode());
                        resp.headers().forEach(entry ->
                                ctx.response().putHeader(entry.getKey(), entry.getValue()));
                        resp.body().onSuccess(b -> ctx.response().end(b));
                    }).onFailure(err -> {
                        LOG.errorf("Proxy error: %s", err.getMessage());
                        ctx.response().setStatusCode(502).end("{\"error\":\"Bad Gateway: " + err.getMessage() + "\"}");
                    });
                })
                .onFailure(err -> {
                    LOG.errorf("Connection error to %s:%d - %s", host, port, err.getMessage());
                    ctx.response().setStatusCode(503).end("{\"error\":\"Service Unavailable\"}");
                });
    }
}
