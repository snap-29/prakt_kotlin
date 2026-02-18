package report

import data.User
import data.Product
import data.Purchase
import analytics.Wrapper
import analytics.AgeStatistics

/**
 * Генератор финального отчета
 */
object ReportGenerator {

    fun generateReport(
        users: List<User>,
        products: List<Product>,
        purchases: List<Purchase>,
        olderUsers: List<User>,
        ageThreshold: Int,
        topExpensiveProducts: List<Product>,
        hasUserBoughtProduct: Pair<Boolean, Pair<Int, Int>>,  // Параметр используется
        purchasesByUser: Map<Int, List<Purchase>>,
        purchasesByProduct: Map<Int, List<Purchase>>,
        userSpending: Map<User, Int>,
        topBuyer: Pair<User, Int>?,
        wrapperDemo: List<Wrapper<*>>,
        ageStatistics: AgeStatistics
    ) {
        println("\n" + "=".repeat(70))
        println("ФИНАЛЬНЫЙ АНАЛИТИЧЕСКИЙ ОТЧЕТ")
        println("=".repeat(70))

        printSection("1. ВСЕ ПОЛЬЗОВАТЕЛИ (${users.size})")
        users.forEach { user ->
            println("   #${user.id} | ${user.name} | ${user.age} лет")
        }

        printSection("2. ПОЛЬЗОВАТЕЛИ СТАРШЕ $ageThreshold ЛЕТ (${olderUsers.size})")
        if (olderUsers.isNotEmpty()) {
            olderUsers.forEach { user ->
                println("   #${user.id} | ${user.name} | ${user.age} лет")
            }
        } else {
            println("Нет пользователей старше $ageThreshold лет")
        }

        printSection("3. ТОП-3 САМЫХ ДОРОГИХ ТОВАРА")
        topExpensiveProducts.forEachIndexed { index, product ->
            println("   ${index + 1}. ${product.name} | ${product.price} руб.")
        }

        printSection("4. ПРОВЕРКА ПОКУПКИ")
        val (bought, ids) = hasUserBoughtProduct
        val userId = ids.first
        val productId = ids.second

        val userName = users.find { it.id == userId }?.name ?: "Неизвестный"
        val productName = products.find { it.id == productId }?.name ?: "Неизвестный"

        if (bought) {
            println("Пользователь $userName (ID: $userId) покупал товар \"$productName\" (ID: $productId)")
        } else {
            println("Пользователь $userName (ID: $userId) НЕ покупал товар \"$productName\" (ID: $productId)")
        }

        printSection("5. ГРУППИРОВКА ПОКУПОК ПО ПОЛЬЗОВАТЕЛЮ")
        purchasesByUser.forEach { (userId, userPurchases) ->
            val user = users.find { it.id == userId }
            val userName = user?.name ?: "Неизвестный"
            println("$userName (ID: $userId): ${userPurchases.size} покупок")
            userPurchases.take(3).forEach { purchase ->
                val product = products.find { it.id == purchase.productId }
                println("      - Товар: ${product?.name ?: "?"} × ${purchase.quantity}")
            }
            if (userPurchases.size > 3) {
                println("и еще ${userPurchases.size - 3} покупок")
            }
        }

        printSection("6. ГРУППИРОВКА ПОКУПОК ПО ТОВАРУ")
        purchasesByProduct.forEach { (productId, productPurchases) ->
            val product = products.find { it.id == productId }
            val productName = product?.name ?: "Неизвестный"
            println("$productName (ID: $productId): ${productPurchases.size} продаж")
            val totalQuantity = productPurchases.sumOf { it.quantity }
            println("Всего продано: $totalQuantity шт.")
        }

        printSection("7. СУММА ТРАТ КАЖДОГО ПОЛЬЗОВАТЕЛЯ")
        val sortedSpending = userSpending.entries.sortedByDescending { it.value }
        sortedSpending.forEach { (user, amount) ->
            println("${user.name}: ${formatRubles(amount)}")
        }

        printSection("8. ТОП-1 ПОКУПАТЕЛЬ ПО СУММЕ ТРАТ")
        if (topBuyer != null) {
            val (user, amount) = topBuyer
            println("${user.name} (${user.age} лет) потратил ${formatRubles(amount)}")
        } else {
            println("Нет данных о покупках")
        }

        printSection("9. ДЕМОНСТРАЦИЯ GENERIC КЛАССА Wrapper<T>")
        wrapperDemo.forEach { wrapper ->
            println("${wrapper}")
            println("      Тип: ${wrapper.typeName}")

            when (wrapper.typeName) {
                "Int" -> {
                    val doubled = wrapper.map { (it as Int) * 2 }
                    println("      Удвоенное: $doubled")
                }
                "String" -> {
                    val uppercased = wrapper.map { (it as String).uppercase() }
                    println("      Заглавные: $uppercased")
                }
            }
        }

        printSection("10. СТАТИСТИКА ПО ВОЗРАСТУ")
        println("Минимальный возраст: ${ageStatistics.min} лет")
        println("Максимальный возраст: ${ageStatistics.max} лет")
        println("Средний возраст: ${"%.1f".format(ageStatistics.average)} лет")

        printSection("11. ОБЩАЯ СТАТИСТИКА")

        val totalRevenue = userSpending.values.sum()
        val averageCheck = if (purchases.isNotEmpty()) totalRevenue / purchases.size else 0.0

        println("Общая выручка: ${formatRubles(totalRevenue)}")
        println("Средний чек: ${formatRubles(averageCheck.toInt())}")
        println("Всего покупок: ${purchases.size}")
        println("Активных покупателей: ${purchasesByUser.size}")

        println("\n" + "=".repeat(70))
        println("ОТЧЕТ СФОРМИРОВАН УСПЕШНО")
    }

    private fun printSection(title: String) {
        println("\n$title")
        println("-".repeat(50))
    }

    private fun formatRubles(amount: Int): String {
        return String.format("%,d руб.", amount).replace(",", " ")
    }
}