package com.example.feature.list.impl

import app.cash.turbine.test
import com.example.core.networkresponse.error.Failure
import com.example.core.networkresponse.response.ResultEither
import com.example.domain.model.emaillist.EmailListItem
import com.example.domain.repository.EmailRepository
import io.kotest.core.spec.style.FeatureSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest : FeatureSpec({

    val repo: EmailRepository = mockk()
    val testDispatcher = StandardTestDispatcher()

    beforeTest {
        Dispatchers.setMain(testDispatcher)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    feature("LoadEmailList event") {
        scenario("should emit Loading then Success when use case returns data") {
            val emailList = listOf(mockk<EmailListItem>())
            coEvery { repo.getEmailList() } returns ResultEither.Success(emailList)
            val viewModel = HomeViewModel(repo)

            runTest {
                viewModel.uiState.test {
                    awaitItem() shouldBe EmailListState.Loading
                    awaitItem() shouldBe EmailListState.Success(emailList)
                }
            }
        }

        scenario("should emit Loading then Error when use case returns failure") {
            val failure = Failure.ServerError(500, "Server Error")
            coEvery { repo.getEmailList() } returns ResultEither.Error(failure)
            val viewModel = HomeViewModel(repo)

            runTest {
                viewModel.uiState.test {
                    awaitItem() shouldBe EmailListState.Loading
                    awaitItem() shouldBe EmailListState.Error(failure)
                }
            }
        }
    }

    feature("EmailClicked event") {
        scenario("should emit NavigateToEmailDetails effect") {
            val email = mockk<EmailListItem>()
            val viewModel = HomeViewModel(repo)

            runTest {
                viewModel.effect.test {
                    viewModel.event(EmailListEvent.EmailClicked(email))
                    awaitItem() shouldBe EmailListEffect.NavigateToEmailDetails(email)
                }
            }
        }
    }
})
