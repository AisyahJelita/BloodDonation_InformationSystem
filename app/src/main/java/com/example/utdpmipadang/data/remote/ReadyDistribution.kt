data class ReadyDistribution(

    val id: Int,

    val patient_name: String,

    val doctor_name: String? = "",

    val hospital_name: String?,

    val hospital_code: String?,

    val request_by: String? = "",

    val contact: String? = "",

    val message: String? = "",

    val blood_type: String,

    val location: String,

    val amount: Int,

    val fulfilled_amount: Int

)