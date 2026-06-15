package it.polito.wa2.apigateway.config

import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.core.env.Environment
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.CorsFilter

@EnableWebSecurity
@Configuration
class SecurityConfig(
    private val crr: ClientRegistrationRepository,
    private val env: Environment
) {
    private val logger = LoggerFactory.getLogger(SecurityConfig::class.java)

    @PostConstruct
    fun logActiveProfiles() {
        logger.info("Active Spring profiles: ${env.activeProfiles.joinToString()}")
    }

    fun oidcLogoutSuccessHandler(): OidcClientInitiatedLogoutSuccessHandler {
        var urlFrontend = "http://localhost:8083/ui/home"
        if (env.activeProfiles.contains("local")) {
            urlFrontend = "http://localhost:5173/ui/home"
        }
        val handler = OidcClientInitiatedLogoutSuccessHandler(crr)
        handler.setPostLogoutRedirectUri(urlFrontend)
        handler.setDefaultTargetUrl(urlFrontend)
        return handler
    }


    /**
     * Bean CORS per DEV solo
     */
    @Bean
    @Profile("local")
    fun corsFilter(): CorsFilter {
        val config = CorsConfiguration()
        config.allowCredentials = true
        config.addAllowedOrigin("http://localhost:5173")
        config.addAllowedHeader("*")
        config.addAllowedMethod("*")

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", config)

        logger.info("CORS filter registered for DEV")
        return CorsFilter(source)
    }

    /**
     * Security filter chain comune
     */
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/api/v1/user/**").authenticated()
                    .requestMatchers("/api/v1/payment/**").authenticated()
                    .requestMatchers("/api/v1/analytics/**").authenticated()
                    .requestMatchers(HttpMethod.POST,"/api/v1/reservation/models/").authenticated()
                    .requestMatchers(HttpMethod.PUT,"/api/v1/reservation/models/*").authenticated()
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/reservation/models/*").authenticated()
                    .requestMatchers(HttpMethod.POST,"/api/v1/reservation/vehicles/*/maintenances").authenticated()
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/reservation/vehicles/*/maintenances/*").authenticated()
                    .requestMatchers(HttpMethod.PUT,"/api/v1/reservation/vehicles/*/maintenances/*").authenticated()
                    .requestMatchers("/api/v1/reservation/users/*/reservations/**").authenticated()
                    .requestMatchers("/api/v1/reservation/reservations/**").authenticated()
                    .requestMatchers(HttpMethod.POST,"/api/v1/reservation/vehicles/").authenticated()
                    .requestMatchers(HttpMethod.PUT,"/api/v1/reservation/vehicles/*").authenticated()
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/reservation/vehicles/*").authenticated()
                    .requestMatchers(HttpMethod.POST,"/api/v1/reservation/vehicles/*/reservations").authenticated()
                    .requestMatchers(HttpMethod.POST,"/api/v1/reservation/vehicles/*/notes").authenticated()
                    .requestMatchers(HttpMethod.PUT,"/api/v1/reservation/vehicles/*/notes/*").authenticated()
                    .requestMatchers(HttpMethod.DELETE,"/api/v1/reservation/vehicles/*/notes/*").authenticated()
                    .requestMatchers("/api/v1/login/**").authenticated()
                    .anyRequest().permitAll()
            }
            .oauth2Login { oauth ->
                oauth.successHandler { _, response, _ ->
                    if (env.activeProfiles.contains("local")) {
                        response.sendRedirect("http://localhost:5173/ui/user-profile")
                    } else {
                        response.sendRedirect("/ui/user-profile")
                    }
                }
                oauth.failureHandler { _, response, exception ->
                    logger.error("OAuth2 login failed", exception)
                    response.sendRedirect(
                        if (env.activeProfiles.contains("local")) "http://localhost:5173/ui?error=login"
                        else "/ui?error=login"
                    )
                }
            }
            .csrf { it.ignoringRequestMatchers("/logout") }
            .logout { logout ->
                logout
                    .logoutUrl("/logout")
                    .logoutSuccessHandler(oidcLogoutSuccessHandler())
                    .invalidateHttpSession(true)
                    .clearAuthentication(true)
            }


        // CORS abilitato solo in dev, altrimenti gestito altrove
        if (env.activeProfiles.contains("local")) {
            http.cors{}
        }

        return http.build()
    }
}
