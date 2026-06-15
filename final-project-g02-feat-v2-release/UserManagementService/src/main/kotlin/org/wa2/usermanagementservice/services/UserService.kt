package org.wa2.usermanagementservice.services

import jakarta.validation.Valid
import org.wa2.usermanagementservice.dtos.*

interface UserService {
    fun getUserById(id: Long): UserDTO
    fun getUserByUsername(username: String): UserDTO
    fun createUser(@Valid createUserDTO: CreateUserDTO): CreateUserDTO
    fun modifyUser(@Valid userDTO: ModifyUserDTO, userId: Long): UserDTO
    fun deleteUser(userId: Long)
    fun checkEligibility(userId: Long): EligibilityDTO
    fun patchUser(@Valid eligibility: PatchElegibilityDTO, userId: Long): UserDTO
    fun patchUserBilling(billingDetails: UpdateUserBilling, userId: Long): UserDTO
    fun existsUser(username: String): Boolean
    fun addUser(): UserDTO
}