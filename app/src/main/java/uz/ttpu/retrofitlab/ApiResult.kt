package uz.ttpu.retrofitlab

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T): ApiResult<T>
    data object NetworkError: ApiResult<Nothing>
    data class HttpError(val code: Int): ApiResult<Nothing>
    data class OtherError(val message: String): ApiResult<Nothing>
}

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> = try {
    ApiResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    ApiResult.HttpError(e.code())
} catch (e: IOException) {
    ApiResult.NetworkError
} catch (e: Exception) {
    ApiResult.OtherError(e.message ?: "Unexpected error")
}

fun ApiResult<*>.errorMessage(): String = when (this) {
    ApiResult.NetworkError -> "No network"
    is ApiResult.HttpError -> "Server error: $code"
    is ApiResult.OtherError -> message
    is ApiResult.Success -> ""
}
