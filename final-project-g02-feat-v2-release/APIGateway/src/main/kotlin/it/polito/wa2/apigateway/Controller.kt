package it.polito.wa2.apigateway

import com.nimbusds.oauth2.sdk.ResponseType
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.core.Authentication
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.oauth2.client.registration.ClientRegistration
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@EnableWebSecurity
@RestController
class Controller(
    private val clientRegistrationRepository: ClientRegistrationRepository
) {
    @Value("\${api.url}")
    private lateinit var serverUri: String


    @GetMapping("/me")
    fun me(authentication: Authentication?, csrfToken: CsrfToken): Map<String, Any?> {
        val principal = authentication?.principal as? OidcUser
        val name = principal?.preferredUsername ?: ""
        val registrationId = "keycloak"

        val claims = principal?.claims
        val realmAccess = claims?.get("realm_access") as? Map<String, Any>
        val roles = realmAccess?.get("roles") as? List<String> ?: emptyList()



        return mapOf(
            "name" to name,
            "loginUrl" to "${serverUri}/oauth2/authorization/${registrationId}",
            "logoutUrl" to "${serverUri}/logout",
            "principal" to principal,
            "roles" to roles,
            "_csrf" to csrfToken.token
        )
    }


    @GetMapping("/login")
    fun login(): ResponseType = ResponseType.CODE
}
