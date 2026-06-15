package org.wa2.reservationservice.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.core.convert.converter.Converter
import org.springframework.http.HttpMethod
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import java.util.stream.Collectors

class KeycloakRealmRoleConverter : Converter<Jwt?, MutableCollection<GrantedAuthority?>?> {
    companion object {
        private const val ROLE_PREFIX = "ROLE_"
        private val logger = org.slf4j.LoggerFactory.getLogger(KeycloakRealmRoleConverter::class.java)
    }
    override fun convert(jwt: Jwt): MutableCollection<GrantedAuthority?>? {
        val realmAccess = jwt.getClaimAsMap("realm_access")
        if (realmAccess == null || realmAccess.isEmpty()) {
            return mutableListOf()
        }
        val roles = realmAccess["roles"] as MutableList<String?>
        logger.info("Roles extracted from JWT: $roles")
        return roles.stream()
            .map { role: String? -> SimpleGrantedAuthority("ROLE_" + role) }
            // Spring derive roles from Authorities with "ROLE" prefix
            .collect(Collectors.toList())
    }
}


@EnableScheduling
@Configuration
@EnableWebSecurity
class SecurityConfig {
    private fun jwtAuthenticationConverter(): JwtAuthenticationConverter {
        val converter = JwtAuthenticationConverter()
        converter.setJwtGrantedAuthoritiesConverter(KeycloakRealmRoleConverter())
        println(converter)
        return converter
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()
        configuration.allowedOrigins = listOf("http://localhost:5173")
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
        configuration.allowedHeaders = listOf("Authorization", "Content-Type", "Accept", "Origin")
        configuration.allowCredentials = true

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)
        return source
    }

    @Bean
    fun securityFilterChain(httpSecurity: HttpSecurity): SecurityFilterChain {
        return httpSecurity
            .authorizeHttpRequests { authz ->
                authz
                    //.requestMatchers("/admin/**").hasRole("ADMIN")
                    //.requestMatchers("/api/v1/**").hasAnyRole("CUSTOMER", "MANAGER", "STAFF", "FLEET_MANAGER")
                    //.requestMatchers("/user/**").hasAnyRole("USER", "ADMIN","STAFF")
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers(HttpMethod.POST,"/api/v1/models/").hasAnyRole("MANAGER", "FLEET_MANAGER")
                    .requestMatchers(HttpMethod.PUT,"/api/v1/models/*").hasAnyRole("MANAGER", "FLEET_MANAGER")
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/models/*").hasAnyRole("MANAGER", "FLEET_MANAGER")
                    .requestMatchers(HttpMethod.POST,"/api/v1/vehicles/*/maintenances").hasAnyRole("MANAGER", "FLEET_MANAGER")
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/vehicles/*/maintenances/*").hasAnyRole("MANAGER","FLEET_MANAGER")
                    .requestMatchers(HttpMethod.PUT,"/api/v1/vehicles/*/maintenances/*").hasAnyRole("MANAGER","FLEET_MANAGER")
                    .requestMatchers("/api/v1/users/*/reservations/*").hasAnyRole("CUSTOMER")
                    .requestMatchers("/api/v1/reservations/**").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.GET, "/api/v1/analytics").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.GET, "/api/v1/analytics/*").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.POST,"/api/v1/vehicles/").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.PUT,"/api/v1/vehicles/*").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/vehicles/*").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.POST,"/api/v1/vehicles/*/reservations").hasAnyRole("CUSTOMER")
                    .requestMatchers(HttpMethod.POST,"/api/v1/vehicles/*/notes").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.PUT,"/api/v1/vehicles/*/notes/*").hasAnyRole("MANAGER", "STAFF")
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/vehicles/*/notes/*").hasAnyRole("MANAGER", "STAFF")
                    .anyRequest().permitAll()
            }
            .csrf{
                it.disable()
            }
            .oauth2ResourceServer {
                it.jwt { jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()) }
            }
            .build()
    }


}