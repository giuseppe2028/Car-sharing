    package org.wa2.usermanagementservice.entities

    import jakarta.persistence.*
    import org.wa2.usermanagementservice.enums.Role
    import java.util.*

    @Table(name = "user_info")
    @Entity
    class User (

        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_info_seq_gen")
        @Column(name = "id")
        @SequenceGenerator(name = "user_info_seq_gen", sequenceName = "user_info_seq", allocationSize = 1)
        var id: Long = 0L,

        @Column(nullable = false, unique = true)
        val username: String = "",

        @Column(nullable = false)
        val name: String = "",

        @Column(nullable = false)
        val surname: String = "",

        @Column(nullable = false, unique = true)
        val mail: String = "",

        @Column(name = "driving_license", nullable = false)
        val drivingLicense: String,

        @Column(nullable = false)
        val birthdate: Date,

        @Column(nullable = false)
        val role: String = "",

        @Column(name = "reliability_score", nullable = false)
        var reliabilityScore: Int = 0,

        @Column(name = "num_rentals", nullable = false)
        var numRentals: Long = 0,

        @Column(name = "billing_address")
        var billingAddress: String?,

        var country: String?,

        @Column(name = "zip_code")
        var zipCode: String?,
    )