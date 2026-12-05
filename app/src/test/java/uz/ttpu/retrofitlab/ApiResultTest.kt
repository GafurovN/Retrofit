package uz.ttpu.retrofitlab

import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class ApiResultTest {
    @Test fun gsonMapsAvatarAndIgnoresUnknownKeys() {
        val user = Gson().fromJson("""{"id":1,"login":"test","avatar_url":"https://example.com/a.png","type":"User"}""", User::class.java)
        assertEquals("https://example.com/a.png", user.avatarUrl)
    }
    @Test fun missingAvatarIsNull() {
        val user = Gson().fromJson("""{"id":1,"login":"test","avatarUrll":"wrong"}""", User::class.java)
        assertNull(user.avatarUrl)
    }
    @Test fun ioExceptionBecomesNetworkError() = runTest {
        assertEquals(ApiResult.NetworkError, safeApiCall<String> { throw IOException() })
    }
    @Test fun successPreservesData() = runTest {
        assertEquals(ApiResult.Success(5), safeApiCall { 5 })
    }
}
