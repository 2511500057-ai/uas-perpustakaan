package com.yangpentinglulus.perpustakaan.api
import com.yangpentinglulus.perpustakaan.model.PerpustakaanDetailResponse
import com.yangpentinglulus.perpustakaan.model.PerpustakaanPostResponse
import com.yangpentinglulus.perpustakaan.model.PerpustakaanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiInterface {

    @GET("peminjaman.php")
    suspend fun getDaftarPerpustakaan(): Response<PerpustakaanResponse>

    @GET("peminjaman.php")
    suspend fun searchPerpustakaan(
        @Query("search") keyword: String
    ) : Response<PerpustakaanResponse>

    @GET("peminjaman.php")
    suspend fun getDetailPerpustakaan(
        @Query("id") id: String
    ) : Response<PerpustakaanDetailResponse>

    @POST("peminjaman.php")
    suspend fun addPerpustakaan(
        @Body body: Map<String, String>
    ): Response<PerpustakaanPostResponse>

    @PUT("peminjaman.php")
    suspend fun updatePerpustakaan(
        @Query("id") id: String,
        @Body body: Map<String, String>
    ): Response<PerpustakaanPostResponse>

    @DELETE("peminjaman.php")
    suspend fun deletePerpustakaan(
        @Query("id") id: String
    ): Response<PerpustakaanPostResponse>
}