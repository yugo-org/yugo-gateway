package com.yugo.gateway.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayOpenApiConfig {

    @Bean
    public OpenAPI gatewayOpenApi() {
        Components components = new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"));

        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("Yugo Gateway API")
                        .version("v1")
                        .description("Public and admin-facing API surface exposed through the Yugo gateway."))
                .components(components);

        Paths paths = new Paths();

        // gateway-native / public docs
        paths.addPathItem("/public/ping", new PathItem().get(op("Gateway probe", "Simple gateway liveness probe", "gateway")));
        paths.addPathItem("/api/v1/auth/**", new PathItem().post(opSec("Authentication endpoints forwarded to yugo-auth", "Gateway public auth surface.", "auth")));
        paths.addPathItem("/api/webhook/khalti", new PathItem()
                .get(op("Khalti callback webhook", "Public Khalti callback forwarded to yugo-wallet.", "wallet-webhook"))
                .post(op("Khalti webhook POST", "Public Khalti webhook POST forwarded to yugo-wallet.", "wallet-webhook")));

        // admin aggregation
        paths.addPathItem("/api/admin", new PathItem().get(opAdmin("Admin service status", "Admin aggregation status endpoint.")));
        paths.addPathItem("/api/admin/dashboard", new PathItem().get(opAdmin("Admin dashboard", "Aggregated admin dashboard from yugo-admin.")));

        // admin direct domain aliases exposed through gateway
        paths.addPathItem("/api/admin/users", new PathItem()
                .get(opAdmin("List users", "Admin alias to yugo-auth user listing."))
                .post(opAdmin("Create user", "Admin alias to yugo-auth registration.")));
        paths.addPathItem("/api/admin/users/{userId}", new PathItem()
                .get(opAdmin("Get user by id", "Admin alias to yugo-auth user detail."))
                .delete(opAdmin("Delete user", "Admin alias to yugo-auth user deletion.")));
        paths.addPathItem("/api/admin/users/{userId}/active", new PathItem()
                .patch(opAdmin("Change user active status", "Admin alias to yugo-auth active status update.")));
        paths.addPathItem("/api/admin/users/{userId}/role", new PathItem()
                .patch(opAdmin("Change user role", "Admin alias to yugo-auth role update.")));
        paths.addPathItem("/api/admin/verification/requests", new PathItem()
                .get(opAdmin("List verification requests", "Admin alias to yugo-auth verification requests.")));
        paths.addPathItem("/api/admin/verification/{requestId}/review", new PathItem()
                .post(opAdmin("Review verification request", "Admin alias to yugo-auth verification review.")));

        paths.addPathItem("/api/admin/wallets", new PathItem().get(opAdmin("List wallets", "Admin alias to yugo-wallet wallets.")));
        paths.addPathItem("/api/admin/wallets/transactions", new PathItem().get(opAdmin("List wallet transactions", "Admin alias to yugo-wallet transactions.")));
        paths.addPathItem("/api/admin/wallets/transactions/user", new PathItem().get(opAdmin("List wallet transactions by user", "Admin alias to yugo-wallet user transactions.")));
        paths.addPathItem("/api/admin/wallets/ledgers", new PathItem().get(opAdmin("List ledger entries", "Admin alias to yugo-wallet ledgers.")));

        paths.addPathItem("/api/admin/trips", new PathItem().get(opAdmin("List trips", "Admin alias to yugo-trip trips.")));
        paths.addPathItem("/api/admin/trips/active/all", new PathItem().get(opAdmin("List active trips", "Admin alias to yugo-trip active trips.")));
        paths.addPathItem("/api/admin/trips/user", new PathItem().get(opAdmin("List user trips", "Admin alias to yugo-trip user trips.")));

        paths.addPathItem("/api/admin/vehicles", new PathItem()
                .get(opAdmin("List vehicles", "Admin alias to yugo-trip vehicles."))
                .post(opAdmin("Create vehicle", "Admin alias to yugo-trip vehicle creation.")));
        paths.addPathItem("/api/admin/vehicles/{id}", new PathItem()
                .get(opAdmin("Get vehicle", "Admin alias to yugo-trip vehicle detail."))
                .delete(opAdmin("Delete vehicle", "Admin alias to yugo-trip vehicle deletion.")));
        paths.addPathItem("/api/admin/vehicles/trips/active", new PathItem().get(opAdmin("List active vehicle trips", "Admin alias to yugo-trip active vehicle trips.")));
        paths.addPathItem("/api/admin/vehicles/trips/{vehicleId}/active", new PathItem().get(opAdmin("Get active trip for vehicle", "Admin alias to yugo-trip active vehicle trip.")));
        paths.addPathItem("/api/admin/vehicles/trips/{vehicleId}/all", new PathItem().get(opAdmin("Get all trips for vehicle", "Admin alias to yugo-trip vehicle trip history.")));
        paths.addPathItem("/api/admin/vehicles/trips", new PathItem().get(opAdmin("List vehicle trips", "Admin alias to yugo-trip vehicle trips.")));

        paths.addPathItem("/api/admin/routes", new PathItem()
                .get(opAdmin("List routes", "Admin alias to yugo-route routes."))
                .post(opAdmin("Create route", "Admin alias to yugo-route route creation.")));
        paths.addPathItem("/api/admin/routes/{routeId}", new PathItem().get(opAdmin("Get route", "Admin alias to yugo-route route detail.")));
        paths.addPathItem("/api/admin/routes/with-stops", new PathItem().get(opAdmin("List routes with stops", "Admin alias to yugo-route routes with stops.")));
        paths.addPathItem("/api/admin/routes/{routeId}/stops", new PathItem()
                .get(opAdmin("Get route stops", "Admin alias to yugo-route route stops."))
                .post(opAdmin("Add stop to route", "Admin alias to yugo-route add stop.")));
        paths.addPathItem("/api/admin/routes/{routeId}/stops/{stopId}", new PathItem().delete(opAdmin("Remove stop from route", "Admin alias to yugo-route remove stop.")));
        paths.addPathItem("/api/admin/stops", new PathItem()
                .get(opAdmin("List stops", "Admin alias to yugo-route stops."))
                .post(opAdmin("Create stop", "Admin alias to yugo-route stop creation.")));
        paths.addPathItem("/api/admin/import/stops", new PathItem().post(opAdmin("Import stops", "Admin alias to yugo-route stop import.")));

        paths.addPathItem("/api/admin/devices", new PathItem()
                .get(opAdmin("List devices", "Admin alias to yugo-token devices."))
                .post(opAdmin("Register device", "Admin alias to yugo-token device registration.")));
        paths.addPathItem("/api/admin/devices/{deviceId}", new PathItem()
                .get(opAdmin("Get device", "Admin alias to yugo-token device detail."))
                .delete(opAdmin("Delete device", "Admin alias to yugo-token device deletion.")));
        paths.addPathItem("/api/admin/devices/admin/provision-tokens", new PathItem().get(opAdmin("List provision tokens", "Admin alias to yugo-token provision tokens.")));
        paths.addPathItem("/api/admin/devices/admin/provision-tokens/new", new PathItem().post(opAdmin("Create provision token", "Admin alias to yugo-token provision token creation.")));
        paths.addPathItem("/api/admin/devices/admin/provision-tokens/{token}", new PathItem().get(opAdmin("Get provision token", "Admin alias to yugo-token provision token detail.")));
        paths.addPathItem("/api/admin/token", new PathItem().get(opAdmin("List tokens", "Admin alias to yugo-token tokens.")));
        paths.addPathItem("/api/admin/token/audit-logs", new PathItem().get(opAdmin("List token audit logs", "Admin alias to yugo-token audit logs.")));

        paths.addPathItem("/api/v1/wallet/**", new PathItem().get(opSec("Wallet API surface", "Gateway-protected wallet API.", "wallet")));
        paths.addPathItem("/api/v1/trips/**", new PathItem().get(opSec("Trip API surface", "Gateway-protected trip API.", "trip")));
        paths.addPathItem("/api/v1/routes/public/**", new PathItem().get(op("Public route API surface", "Public route endpoints exposed through gateway.", "route")));
        paths.addPathItem("/api/v1/routes/**", new PathItem().get(opSec("Admin route API surface", "Admin-protected route endpoints exposed through gateway.", "route")));
        paths.addPathItem("/api/v1/routing/**", new PathItem().get(opSec("Routing API surface", "Gateway-protected routing endpoints.", "routing")));
        paths.addPathItem("/api/v1/tracking/**", new PathItem().get(opSec("Tracking API surface", "Gateway-protected tracking endpoints.", "tracking")));

        openAPI.paths(paths);
        return openAPI;
    }

    private Operation op(String summary, String description, String tag) {
        return new Operation()
                .addTagsItem(tag)
                .summary(summary)
                .description(description)
                .responses(ok());
    }

    private Operation opSec(String summary, String description, String tag) {
        return op(summary, description, tag)
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    private Operation opAdmin(String summary, String description) {
        return opSec(summary, description, "admin");
    }

    private ApiResponses ok() {
        return new ApiResponses().addApiResponse("200", new ApiResponse()
                .description("OK")
                .content(new Content().addMediaType("application/json", new MediaType().schema(new Schema<>())))
        );
    }
}
