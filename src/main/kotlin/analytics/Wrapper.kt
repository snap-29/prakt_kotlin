package analytics

/**
 * Generic класс Wrapper<T>
 * Вариант Б: реализация generic-класса
 */
class Wrapper<T>(private val value: T) {

    fun get(): T = value

    fun set(newValue: T): Wrapper<T> = Wrapper(newValue)

    fun <R> map(transform: (T) -> R): Wrapper<R> = Wrapper(transform(value))

    override fun toString(): String = "Wrapper($value)"

    val typeName: String
        get() = value?.let { it::class.simpleName } ?: "null"
}