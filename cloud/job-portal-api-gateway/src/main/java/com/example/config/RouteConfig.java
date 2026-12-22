package com.example.config;

import com.example.jwt.JwtConstant;
import com.example.jwt.JwtUtil;
import org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.Arrays;

@Configuration
public class RouteConfig {

    private final JwtUtil jwtUtil;

    public RouteConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Bean
    public RouterFunction<ServerResponse> authRoutes() {
        return GatewayRouterFunctions.route("auth-routes")
                .route(RequestPredicates.path("/auth/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-user-service"))
                .before(this::stripIdentityHeaders)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> adminRoutes() {
        return GatewayRouterFunctions.route("admin-routes")
                .route(RequestPredicates.path("/api/admin/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-user-service"))
                .before(this::jwtAuthFilter)
                .before(this::requireAdminRole)
                .build();
    }

    @Bean
    @Order(1)
    public RouterFunction<ServerResponse> jobAdminRoutes() {
        return GatewayRouterFunctions.route("job-admin-routes")
                .route(RequestPredicates.path("/api/jobs/admin/**").or(RequestPredicates.path("/api/jobs/admin")),
                        HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-job-service"))
                .before(this::jwtAuthFilter)
                .before(this::requireAdminRole)
                .build();
    }

    @Bean
    @Order(1)
    public RouterFunction<ServerResponse> companyPublicRoutes() {
        return GatewayRouterFunctions.route("company-public-routes")
                .route(RequestPredicates.method(HttpMethod.GET)
                                .and(RequestPredicates.path("/api/companies/**"))
                                .and(RequestPredicates.path("/api/companies/my").negate()),
                        HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-company-service"))
                .before(this::optionalJwtAuthFilter)
                .build();
    }

    @Bean
    @Order(2)
    public RouterFunction<ServerResponse> companyServiceRoutes() {
        return GatewayRouterFunctions.route("company-service-routes")
                .route(RequestPredicates.path("/api/companies/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-company-service"))
                .before(this::jwtAuthFilter)
                .build();
    }

    @Bean
    @Order(2)
    public RouterFunction<ServerResponse> jobPublicRoutes() {
        return GatewayRouterFunctions.route("job-public-routes")
                .route(RequestPredicates.method(HttpMethod.GET)
                                .and(RequestPredicates.path("/api/jobs/**")
                                        .or(RequestPredicates.path("/api/job-categories/**"))
                                        .or(RequestPredicates.path("/api/job-skills/**"))
                                        .or(RequestPredicates.path("/api/job-tags/**")))
                                .and(RequestPredicates.path("/api/jobs/admin/**").negate())
                                .and(RequestPredicates.path("/api/jobs/admin").negate()),
                        HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-job-service"))
                .before(this::stripIdentityHeaders)
                .build();
    }

    @Bean
    @Order(3)
    public RouterFunction<ServerResponse> jobServiceRoutes() {
        return GatewayRouterFunctions.route("job-service-routes")
                .route(RequestPredicates.path("/api/jobs/**")
                                .or(RequestPredicates.path("/api/job-categories/**"))
                                .or(RequestPredicates.path("/api/job-skills/**"))
                                .or(RequestPredicates.path("/api/job-tags/**")),
                        HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-job-service"))
                .before(this::jwtAuthFilter)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> userServiceRoutes() {
        return GatewayRouterFunctions.route("user-service-routes")
                .route(RequestPredicates.path("/api/user/**").or(RequestPredicates.path("/api/users/**")),
                        HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-user-service"))
                .before(this::jwtAuthFilter)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> applicationServiceRoutes() {
        return GatewayRouterFunctions.route("application-service-routes")
                .route(RequestPredicates.path("/api/applications/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-application-service"))
                .before(this::jwtAuthFilter)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> resumeServiceRoutes() {
        return GatewayRouterFunctions.route("resume-service-routes")
                .route(RequestPredicates.path("/api/resume/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-resume-service"))
                .before(this::jwtAuthFilter)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> preferenceServiceRoutes() {
        return GatewayRouterFunctions.route("preference-service-routes")
                .route(RequestPredicates.path("/api/preferences/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-preferences"))
                .before(this::jwtAuthFilter)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> aiServiceRoutes() {
        return GatewayRouterFunctions.route("ai-service-routes")
                .route(RequestPredicates.path("/api/ai/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("job-portal-ai-service"))
                .before(this::jwtAuthFilter)
                .build();
    }

    private ServerRequest requireAdminRole(ServerRequest request) {
        String roles = request.headers().firstHeader("X-User-Role");
        boolean isAdmin = roles != null && Arrays.stream(roles.split(","))
                .map(String::trim)
                .anyMatch("ROLE_ADMIN"::equals);
        if (!isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return request;
    }

    private ServerRequest stripIdentityHeaders(ServerRequest request) {
        // Prevent clients from spoofing internal identity headers on routes that do not
        // go through JWT validation.
        return ServerRequest.from(request)
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-User-Email");
                    headers.remove("X-User-Role");
                })
                .build();
    }

    private ServerRequest optionalJwtAuthFilter(ServerRequest request) {
        String authHeader = request.headers().firstHeader(JwtConstant.JWT_HEADER);
        if (authHeader == null || !authHeader.startsWith(JwtConstant.TOKEN_PREFIX)) {
            return stripIdentityHeaders(request);
        }
        String token = authHeader.substring(JwtConstant.TOKEN_PREFIX.length()).trim();
        if (!jwtUtil.isTokenValid(token)) {
            // Treat invalid tokens on public endpoints as anonymous instead of failing the request.
            return stripIdentityHeaders(request);
        }
        String email = jwtUtil.extractEmail(token);
        String authorities = jwtUtil.extractAuthorities(token);
        Long id = jwtUtil.extractUserId(token);
        return ServerRequest.from(request)
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-User-Email");
                    headers.remove("X-User-Role");
                    headers.set("X-User-Id", String.valueOf(id));
                    headers.set("X-User-Email", email != null ? email : "");
                    headers.set("X-User-Role", authorities != null ? authorities : "");
                })
                .build();
    }

    private ServerRequest jwtAuthFilter(ServerRequest request) {
        String authHeader = request.headers().firstHeader(JwtConstant.JWT_HEADER);

        if (authHeader == null || !authHeader.startsWith(JwtConstant.TOKEN_PREFIX)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "missing or invalid Authorization header");
        }
        String token = authHeader.substring(JwtConstant.TOKEN_PREFIX.length()).trim();
        if (!jwtUtil.isTokenValid(token)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid or Expired Authorization token");
        }
        String email = jwtUtil.extractEmail(token);
        String authorities = jwtUtil.extractAuthorities(token);
        Long id = jwtUtil.extractUserId(token);
        return ServerRequest.from(request)
                .headers(headers -> {
                    // Overwrite any inbound identity headers with trusted JWT-derived values.
                    headers.remove("X-User-Id");
                    headers.remove("X-User-Email");
                    headers.remove("X-User-Role");
                    headers.set("X-User-Id", String.valueOf(id));
                    headers.set("X-User-Email", email != null ? email : "");
                    headers.set("X-User-Role", authorities != null ? authorities : "");
                })
                .build();
    }
}
