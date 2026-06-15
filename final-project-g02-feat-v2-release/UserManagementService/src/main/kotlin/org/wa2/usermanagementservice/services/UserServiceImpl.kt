package org.wa2.usermanagementservice.services

import jakarta.transaction.Transactional
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.validation.annotation.Validated
import org.springframework.web.server.ResponseStatusException
import org.wa2.usermanagementservice.dtos.*
import org.wa2.usermanagementservice.exceptions.DuplicateUserException
import org.wa2.usermanagementservice.exceptions.ForbiddenResourceUserException
import org.wa2.usermanagementservice.exceptions.UserNotFoundException
import org.wa2.usermanagementservice.repositories.UserRepository
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.security.oauth2.jwt.Jwt
import java.text.SimpleDateFormat

@Service
@Validated
class UserServiceImpl(private val userRepository: UserRepository): UserService {

    private val logger = LoggerFactory.getLogger(UserServiceImpl::class.java)

    override fun getUserById(id: Long): UserDTO {
            return userRepository.findUserById(id)?.toDTO() ?: throw UserNotFoundException("Error: User with id $id not found")
        }

    override fun getUserByUsername(username: String): UserDTO {
        return userRepository.findUserByUsername(username)?.toDTO() ?: throw UserNotFoundException("Error: User with username $username")
    }

    override fun createUser(createUserDTO: CreateUserDTO): CreateUserDTO {
            if(userRepository.existsUserByMail(createUserDTO.mail) || userRepository.existsUserByUsername(createUserDTO.username) || userRepository.existsUserByDrivingLicense(createUserDTO.drivingLicense)) throw DuplicateUserException("Error: User with drivingLicense ${createUserDTO.drivingLicense} or username ${createUserDTO.username} or e-mail ${createUserDTO.mail} already exists")
            val result = userRepository.save(createUserDTO.toEntity())
            logger.info("Created new User: $result")
            return result.toCreateUserDTO()
        }

    override fun modifyUser(userDTO: ModifyUserDTO, userId: Long): UserDTO {
        if(userDTO.id != userId) throw ResponseStatusException(HttpStatus.BAD_REQUEST, "ID mismatch between path and body")

        val userResult = userRepository.findUserById(userId) ?: throw UserNotFoundException("Error: User with id $userId not found")
//        val check = userResult.toModifyUserDTO().copy(birthdate = userDTO.birthdate, drivingLicense = userDTO.drivingLicense)
        val check = userResult.toModifyUserDTO().copy(drivingLicense = userDTO.drivingLicense)
        if(check != userDTO) throw ForbiddenResourceUserException("You are not allowed to edit fields of the user other than drivingLicense")

        val result = userRepository.save(userDTO.toEntity(user = userResult))
        logger.info("Modify user: ${result.toModifyUserDTO()}")

        return result.toDTO()
    }

    override fun deleteUser(userId: Long) {
        if(!userRepository.existsUserById(userId)) throw UserNotFoundException("Error: User with id $userId not found")
        userRepository.deleteById(userId)
        logger.info("User with id $userId deleted")
    }

    override fun checkEligibility(userId: Long): EligibilityDTO {
        val user = userRepository.findById(userId).orElseThrow {
            UserNotFoundException("User with ID $userId not found")
        }

        val reasons = mutableListOf<String>()

        return EligibilityDTO(
            userId = userId,
            reliabilityScore = user.reliabilityScore,
            numRentals = user.numRentals
        )
    }

    override fun patchUser(eligibility: PatchElegibilityDTO, userId: Long): UserDTO {

        val user = userRepository.findUserById(userId) ?: throw UserNotFoundException("Error: User with id $userId not found")

        user.reliabilityScore = eligibility.reliabilityScore
        user.numRentals = eligibility.numRentals

        val updatedUser = userRepository.save(user)

        logger.debug("Patching user: $userId")

        return updatedUser.toDTO()

    }

    override fun patchUserBilling(billingDetails: UpdateUserBilling, userId: Long): UserDTO {

        val user = userRepository.findUserById(userId) ?: throw UserNotFoundException("Error: User with id $userId not found")

        user.billingAddress = billingDetails.billingAddress
        user.zipCode = billingDetails.zipCode
        user.country = billingDetails.country

        val updatedUser = userRepository.save(user)

        logger.debug("Patching billing details for user: $userId")

        return updatedUser.toDTO()
    }


    override fun existsUser(username: String): Boolean {
        return userRepository.existsUserByUsername(username)
    }


    @Transactional
    override fun addUser(): UserDTO {

        val authentication = SecurityContextHolder.getContext().authentication

        if (authentication !is JwtAuthenticationToken) { // CONTROLLARE SE IL JWT E' SETTATO
            logger.info("JWT empty")
            throw ForbiddenResourceUserException("JWT not set. Cannot add new user.")
        }

        val jwt: Jwt = authentication.token

        val jwtUsername = jwt.getClaimAsString("preferred_username")
        val name = jwt.getClaimAsString("given_name")
        val surname = jwt.getClaimAsString("family_name")
        val email = jwt.getClaimAsString("email")
        val birthdate = SimpleDateFormat("yyyy-MM-dd").parse(jwt.getClaimAsString("birthdate"))
        val roles = jwt.getClaimAsMap("realm_access")["roles"]

        logger.info("Username from JWT: $jwtUsername")
        logger.info("Name from JWT: $name")
        logger.info("Surname from JWT: $surname")
        logger.info("Email from JWT: $email")
        logger.info("Birthdate from JWT: $birthdate")
        logger.info("Roles from JWT: $roles")
        logger.info("Token: ${jwt.tokenValue}")

        if(userRepository.existsUserByMail(email) || userRepository.existsUserByUsername(jwtUsername))
            throw DuplicateUserException("Error: User with username ${jwtUsername} or e-mail ${email} already exists")

        if ("CUSTOMER" in listOf(roles)) {
            logger.info("CUSTOMER IS IN THE ROLES")
        }
        val createUserDTO = CreateUserDTO(
            id = 0,
            username = jwtUsername,
            name = name,
            surname = surname,
            mail = email,
            role = "CUSTOMER",
            birthdate = birthdate
        )

        try {
            return userRepository.save(createUserDTO.toEntity()).toDTO()
        } catch (ex: DataIntegrityViolationException) {
            logger.info("++++++++++++++++++++++++++++++++++++++++++++++")
            throw DuplicateUserException("Error: User with username ${jwtUsername} or e-mail ${email} already exists")
        }

    }
}
