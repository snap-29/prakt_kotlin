import data.User
import data.Product
import data.Purchase
import analytics.AnalyticsFunctions
import analytics.Wrapper
import analytics.AgeStatistics
import report.ReportGenerator

fun main() {
    println("МОДУЛЬ АНАЛИТИКИ ПОКУПАТЕЛЕЙ")
    println("=".repeat(60))

    val users = listOf(
        User(1, "Иван Петров", 25),
        User(2, "Мария Иванова", 32),
        User(3, "Петр Сидоров", 45),
        User(4, "Анна Смирнова", 19),
        User(5, "Сергей Козлов", 38),
        User(6, "Елена Новикова", 27)
    )

    val products = listOf(
        Product(101, "Ноутбук", 45000),
        Product(102, "Смартфон", 25000),
        Product(103, "Наушники", 3500),
        Product(104, "Клавиатура", 2500),
        Product(105, "Монитор", 18000),
        Product(106, "Мышь", 1200),
        Product(107, "Внешний диск", 5500)
    )

    val purchases = listOf(
        Purchase(1, 101, 1),
        Purchase(1, 106, 2),
        Purchase(2, 102, 1),
        Purchase(2, 103, 2),
        Purchase(3, 105, 1),
        Purchase(3, 104, 1),
        Purchase(4, 103, 1),
        Purchase(5, 101, 1),
        Purchase(5, 106, 3),
        Purchase(6, 102, 1),
        Purchase(6, 107, 1),
        Purchase(1, 107, 1)
    )

    println("\n ИСХОДНЫЕ ДАННЫЕ:")
    println("Пользователей: ${users.size}")
    println("Товаров: ${products.size}")
    println("Покупок: ${purchases.size}")

    val ageThreshold = 30
    val olderUsers = AnalyticsFunctions.findUsersOlderThan(users, ageThreshold)

    val topExpensiveProducts = AnalyticsFunctions.getTopExpensiveProducts(products, 3)

    val userId = 1
    val productId = 101
    val hasUserBought = AnalyticsFunctions.hasUserBoughtProduct(purchases, userId, productId)

    val purchasesByUser = AnalyticsFunctions.groupPurchasesByUser(purchases)

    val purchasesByProduct = AnalyticsFunctions.groupPurchasesByProduct(purchases)

    val userSpending = AnalyticsFunctions.calculateUserSpending(purchases, products, users)

    val topBuyer = AnalyticsFunctions.findTopBuyer(userSpending)

    val ageStatistics = AnalyticsFunctions.getAgeStatistics(users)

    println("\n ДЕМОНСТРАЦИЯ GENERIC КЛАССА Wrapper<T>:")

    val intWrapper = Wrapper(100)
    val stringWrapper = Wrapper("Тестовое значение")
    val userWrapper = Wrapper(users[0])
    val productWrapper = Wrapper(products[0])

    println("Wrapper<Int>: ${intWrapper.get()} (${intWrapper.typeName})")
    println("Wrapper<String>: ${stringWrapper.get()} (${stringWrapper.typeName})")
    println("Wrapper<User>: ${userWrapper.get()} (${userWrapper.typeName})")
    println("Wrapper<Product>: ${productWrapper.get()} (${productWrapper.typeName})")
    val doubledInt = intWrapper.map { (it as Int) * 2 }
    println("Удвоенный Int: $doubledInt")

    ReportGenerator.generateReport(
        users = users,
        products = products,
        purchases = purchases,
        olderUsers = olderUsers,
        ageThreshold = ageThreshold,
        topExpensiveProducts = topExpensiveProducts,
        hasUserBoughtProduct = hasUserBought to Pair(userId, productId),
        purchasesByUser = purchasesByUser,
        purchasesByProduct = purchasesByProduct,
        userSpending = userSpending,
        topBuyer = topBuyer,
        wrapperDemo = listOf(intWrapper, stringWrapper, userWrapper, doubledInt),
        ageStatistics = ageStatistics
    )
}