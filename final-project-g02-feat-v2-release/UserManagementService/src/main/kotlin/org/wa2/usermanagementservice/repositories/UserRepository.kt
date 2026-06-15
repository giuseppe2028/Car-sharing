package org.wa2.usermanagementservice.repositories

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import org.wa2.usermanagementservice.entities.User

@Repository
interface UserRepository: JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    fun findUserById(id:Long): User?
    fun findUserByUsername(username: String): User?
    fun existsUserByDrivingLicense(drivingLicense: String): Boolean
    fun existsUserByUsername(username: String): Boolean
    fun existsUserByMail(email: String): Boolean
    fun existsUserById(userId: Long): Boolean
    fun deleteUserById(userId: Long)
}