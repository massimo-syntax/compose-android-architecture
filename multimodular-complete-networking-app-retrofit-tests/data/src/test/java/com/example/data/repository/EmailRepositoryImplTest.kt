package com.example.data.repository

import com.example.core.networkresponse.error.Failure
import com.example.core.networkresponse.response.ResultEither
import com.example.core.networkresult.NetworkResult
import com.example.data.mapper.EmailDetailsMapper
import com.example.data.mapper.EmailListMapper
import com.example.data.model.dto.emaildetails.EmailDetailsDto
import com.example.data.model.dto.emaillist.EmailListItemDto
import com.example.data.remote.api.ApiService
import com.example.data.remote.safecall.toNetworkError
import com.example.domain.model.emaillist.EmailListItem
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException


// kotest requires a plugin, to run the tests use:
// ./gradlew :data:testDebugUnitTest --tests "com.example.data.repository.EmailRepositoryImplTest"
class EmailRepositoryImplTest : FunSpec() {

    private val apiService: ApiService = mockk()
    private val emailListMapper: EmailListMapper = mockk()
    private val emailDetailsMapper: EmailDetailsMapper = mockk()

    private val repo = EmailRepositoryImpl(apiService, emailListMapper, emailDetailsMapper)


    init {
        test("getEmailList should return NetworkError for IOException") {
            val exp = IOException("Network Error")
            coEvery { apiService.getEmailList() } throws exp

            val result = repo.getEmailList()
            result shouldBe ResultEither.Error(Failure.NetworkError(exp))
        }

        test("getEmailList should return mapped data on success") {
            //val mockResponse = Response.success(arrayListOf<EmailListItemDto>())
            val mockResponse = listOf<EmailListItemDto>()

            coEvery { apiService.getEmailList() } returns mockResponse
            coEvery { emailListMapper.map(any()) } returns listOf<EmailListItem>()

            val result = repo.getEmailList()
            result shouldBe ResultEither.Success(listOf<EmailListItem>())

        }

        test("getEmailDetails should return NetworkError for IOException") {
            val exp = IOException("Network Error")
            coEvery { apiService.getEmailDetail() } throws exp

            val result = repo.getEmailDetail()
            result shouldBe NetworkResult.Failure(exp.toNetworkError())
        }

        test("getEmailDetails should return mapped data on success") {
            val mockResponse = listOf<EmailDetailsDto>()
            coEvery { apiService.getEmailDetail() } returns mockResponse

            val result = repo.getEmailDetail()
            result shouldBe NetworkResult.Success(emptyList())
        }
    }

}