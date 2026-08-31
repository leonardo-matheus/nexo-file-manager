package com.nexo.domain.util

sealed class NexoResult<out T> {
    data class Success<T>(val data: T) : NexoResult<T>()
    data class Error(val exception: Throwable) : NexoResult<Nothing>()
    data object Loading : NexoResult<Nothing>()

    val isSuccess: Boolean
        get() = this is Success

    val isError: Boolean
        get() = this is Error

    val isLoading: Boolean
        get() = this is Loading

    fun getOrNull(): T? = (this as? Success)?.data

    fun exceptionOrNull(): Throwable? = (this as? Error)?.exception
}

fun <T, R> NexoResult<T>.map(transform: (T) -> R): NexoResult<R> = when (this) {
    is NexoResult.Success -> NexoResult.Success(transform(data))
    is NexoResult.Error -> NexoResult.Error(exception)
    NexoResult.Loading -> NexoResult.Loading
}

fun <T> NexoResult<T>.onSuccess(action: (T) -> Unit): NexoResult<T> {
    if (this is NexoResult.Success) action(data)
    return this
}

fun <T> NexoResult<T>.onError(action: (Throwable) -> Unit): NexoResult<T> {
    if (this is NexoResult.Error) action(exception)
    return this
}
