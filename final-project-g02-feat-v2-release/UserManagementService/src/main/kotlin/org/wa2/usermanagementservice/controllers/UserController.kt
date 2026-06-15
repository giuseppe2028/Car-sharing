package org.wa2.usermanagementservice.controllers

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.wa2.usermanagementservice.services.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.wa2.usermanagementservice.dtos.*

@RestController
@RequestMapping("/api/v1")
class UserController(
    private val userService: UserService
) {
    private val logger = java.util.logging.Logger.getLogger(UserController::class.java.name)

    @Operation(summary = "Retrieve user details by ID")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "User found"),
            ApiResponse(responseCode = "404", description = "User not found"),
            ApiResponse(responseCode = "500", description = "Internal Server Error")
        ]
    )
    @GetMapping("/users/{userId}")
    fun getUserById(@PathVariable userId: Long): UserDTO {
        logger.info("getUserById() called with userId: $userId")
        return userService.getUserById(userId)
    }


    @Operation(summary = "Retrieve user details by username")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "User found"),
            ApiResponse(responseCode = "404", description = "User not found"),
            ApiResponse(responseCode = "500", description = "Internal Server Error")
        ]
    )
    @PreAuthorize("#username == authentication.name")
    @GetMapping("/users/username/{username}")
    fun getUserByUsername(@PathVariable username: String, authentication: Authentication?): UserDTO {
        logger.info("getUserByUsername() called with username: $username")
        return userService.getUserByUsername(username)
    }


    @Operation(summary = "Create a new user")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Created"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
            ApiResponse(responseCode = "409", description = "Conflict - User already exists"),
            ApiResponse(responseCode = "500", description = "Internal Server Error",)
        ]
    )
//    @ResponseStatus(HttpStatus.CREATED)
//    @PostMapping("/users")
//    fun postUser(@RequestBody createUserDTO: CreateUserDTO): CreateUserDTO {
//        return userService.createUser(createUserDTO)
//    }
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("#username == authentication.name")
    @PostMapping("/users")
    fun postUser(authentication: Authentication?): UserDTO {
        logger.info("addUser() called")
        return userService.addUser()
    }


    @Operation(summary = "Update user details")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not found - User does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PreAuthorize("#username == authentication.name")
    @PutMapping("/users/{userId}")
    fun putUser(@PathVariable userId: Long, @RequestBody userDTO: ModifyUserDTO): UserDTO {
        return userService.modifyUser(userDTO, userId)
    }


    @Operation(summary = "Update user details - reliability score")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not found - User does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PatchMapping("/users/{userId}")
    fun patchUser(@PathVariable userId: Long, @RequestBody elegibility: PatchElegibilityDTO): UserDTO {
        return userService.patchUser(elegibility, userId)
    }


    @Operation(summary = "Update user details - billing details")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not found - User does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "400", description = "Bad request - Request body non formated properly"),
            ApiResponse(responseCode = "401", description = "Unauthorized"),
        ]
    )
    @PatchMapping("/users/{userId}/billing-address")
    fun patchUserBilling(@PathVariable userId: Long, @RequestBody billingDetails: UpdateUserBilling): UserDTO {
        return userService.patchUserBilling(billingDetails, userId)
    }


    @Operation(summary = "Remove a specific user")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(responseCode = "404", description = "Not found - User does not exist"),
            ApiResponse(responseCode = "500", description = "Internal Server Error"),
            ApiResponse(responseCode = "401", description = "Unauthorized")
        ]
    )
    @DeleteMapping("/users/{userId}")
    fun deleteSpecificVehicle(@PathVariable userId: Long){
        userService.deleteUser(userId)
    }


    @Operation(summary = "Get eligibility for a customer")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "User found"),
            ApiResponse(responseCode = "404", description = "User not found"),
            ApiResponse(responseCode = "500", description = "Internal Server Error")
        ]
    )
    @GetMapping("/customers/{userId}/eligibility")
    fun getEligibility(@PathVariable userId: Long): EligibilityDTO {
        logger.info("Checking eligibility for userId: $userId")
        return userService.checkEligibility(userId)
    }


    @GetMapping("/me")
    fun me(authentication: Authentication?): Map<String, Any?> {
        val token = authentication as? JwtAuthenticationToken
        val claims = token?.tokenAttributes ?: emptyMap<String, Any>()

        val name = claims["preferred_username"] ?: claims["sub"]
        val realmAccess = claims["realm_access"] as? Map<*, *>
        val roles = realmAccess?.get("roles") as? List<String> ?: emptyList()

        return mapOf(
            "name" to name,
            "claims" to claims,
            "roles" to roles
        )
    }


    @Operation(summary = "Check if user with username exists")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Request successful"),
            ApiResponse(responseCode = "500", description = "Internal Server Error")
        ]
    )
    @PreAuthorize("#username == authentication.name")
    @GetMapping("/users/username/{username}/exists")
    fun existsUserByUsername(@PathVariable username: String, authentication: Authentication?): Boolean {
        logger.info("existsUser() called with username: $username")
        return userService.existsUser(username)
    }

}