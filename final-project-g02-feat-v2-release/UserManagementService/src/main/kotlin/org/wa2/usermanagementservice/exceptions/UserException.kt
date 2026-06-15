package org.wa2.usermanagementservice.exceptions

class UserNotFoundException(message: String) : Exception(message)
class DuplicateUserException(message: String) : Exception(message)
class ForbiddenResourceUserException(message: String) : Exception(message)
