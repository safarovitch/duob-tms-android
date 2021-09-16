package tj.abad.duobtms.data.remote.model

data class CustomsCode(
    val id: Long,
    val productId: Long,
    val code: String,
    val price: Double,
    val baseRate: Double,
    val vat: Double,
    val totalRate: Double,
    val description: String,
    val unit: String,
    val productDto: Product,
    val createdDate: String,
    val updatedDate: String
)

data class CustomsCodeObj(
    val content: List<CustomsCode>
)
