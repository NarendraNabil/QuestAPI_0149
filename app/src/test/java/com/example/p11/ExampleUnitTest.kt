package com.example.p11

import com.example.p11.apiservice.ServiceApiSiswa
import com.example.p11.modeldata.DataSiswa
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit

class ExampleUnitTest {
    @Test
    fun retrofitService_parsesAllEndpoints() = runBlocking {
        val capturedUrls = mutableListOf<String>()
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedUrls.add("${req.method} ${req.url}")
                val bodyJson = if (req.url.encodedPath.contains("baca1Teman")) {
                    """{"id":"7","nama":"Budi","alamat":"Jogja","telpon":"08123"}"""
                } else {
                    """{"message":"ok"}"""
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(bodyJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2/umyTI/")
            .client(client)
            .addConverterFactory(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }.asConverterFactory("application/json".toMediaType())
            )
            .build()

        val service = retrofit.create(ServiceApiSiswa::class.java)
        val satu = service.getSatuSiswa(7)
        assertEquals(7, satu.id)
        assertEquals("Budi", satu.nama)

        val editResp = service.editSatuSiswa(7, DataSiswa(7, "Budi2", "Solo", "0899"))
        assertTrue(editResp.isSuccessful)

        val delResp = service.hapusSatuSiswa(7)
        assertTrue(delResp.isSuccessful)

        println("Captured URLs: $capturedUrls")
        assertEquals(3, capturedUrls.size)
    }
}
