package analytics

import data.User
import data.Product
import data.Purchase

/**
 * Класс с аналитическими функциями
 */
object AnalyticsFunctions {

    /**
     * 3.1 Найти всех пользователей старше определённого возраста
     */
    fun findUsersOlderThan(users: List<User>, age: Int): List<User> {
        return users.filter { it.age > age }
    }

    /**
     * 3.2 Найти самые дорогие 3 товара
     */
    fun getTopExpensiveProducts(products: List<Product>, count: Int): List<Product> {
        return products.sortedByDescending { it.price }.take(count)
    }

    /**
     * 3.3 Определить, покупал ли пользователь товар с определённым id
     */
    fun hasUserBoughtProduct(purchases: List<Purchase>, userId: Int, productId: Int): Boolean {
        return purchases.any { it.userId == userId && it.productId == productId }
    }

    /**
     * 3.4 Сгруппировать покупки по пользователю
     */
    fun groupPurchasesByUser(purchases: List<Purchase>): Map<Int, List<Purchase>> {
        return purchases.groupBy { it.userId }
    }

    /**
     * 3.5 Сгруппировать покупки по товару
     */
    fun groupPurchasesByProduct(purchases: List<Purchase>): Map<Int, List<Purchase>> {
        return purchases.groupBy { it.productId }
    }

    /**
     * 3.6 Рассчитать общую сумму, которую потратил каждый пользователь
     */
    fun calculateUserSpending(
        purchases: List<Purchase>,
        products: List<Product>,
        users: List<User>
    ): Map<User, Int> {

        val productPriceMap = products.associateBy({ it.id }, { it.price })

        val spendingByUserId = purchases
            .groupBy { it.userId }
            .mapValues { (_, userPurchases) ->
                userPurchases.sumOf { purchase ->
                    val price = productPriceMap[purchase.productId] ?: 0
                    price * purchase.quantity
                }
            }

        return users.associateWith { user ->
            spendingByUserId[user.id] ?: 0
        }
    }

    /**
     * 3.7 Найти топ-1 покупателя по сумме трат
     */
    fun findTopBuyer(userSpending: Map<User, Int>): Pair<User, Int>? {
        return userSpending.maxByOrNull { it.value }?.toPair()
    }

    /**
     * Дополнительная функция: найти товары, которые покупал пользователь
     */
    fun getProductsBoughtByUser(
        purchases: List<Purchase>,
        products: List<Product>,
        userId: Int
    ): List<Product> {
        val productIds = purchases
            .filter { it.userId == userId }
            .map { it.productId }
            .toSet()

        return products.filter { it.id in productIds }
    }

    /**
     * Дополнительная функция: статистика по возрасту пользователей
     */
    fun getAgeStatistics(users: List<User>): AgeStatistics {
        val ages = users.map { it.age }
        return AgeStatistics(
            min = ages.minOrNull() ?: 0,
            max = ages.maxOrNull() ?: 0,
            average = if (ages.isNotEmpty()) ages.average() else 0.0,
            total = ages.size
        )
    }
}

/**
 * Data class для статистики по возрасту
 */
data class AgeStatistics(
    val min: Int,
    val max: Int,
    val average: Double,
    val total: Int
)