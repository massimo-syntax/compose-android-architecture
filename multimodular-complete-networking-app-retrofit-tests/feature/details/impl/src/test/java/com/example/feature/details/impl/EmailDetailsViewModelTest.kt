package com.example.feature.details.impl

import app.cash.turbine.test
import com.example.core.networkresult.NetworkResult
import com.example.domain.model.emaildetails.EmailDetails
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
class EmailDetailsViewModelTest : FeatureSpec({

    val repo: EmailRepository = mockk()
    val testDispatcher = StandardTestDispatcher()

    beforeTest {
        Dispatchers.setMain(testDispatcher)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    feature("LoadEmail event") {
        scenario("should emit Loading then Success when email is found") {
            val emailId = "1"
            val emailDetails = mockk<EmailDetails> {
                coEvery { id } returns emailId
            }
            coEvery { repo.getEmailDetail() } returns NetworkResult.Success(listOf(emailDetails))

            val viewModel = EmailDetailsViewModel(repo, emailId)

            runTest {
                viewModel.uiState.test {
                    awaitItem() shouldBe EmailDetailsState.Loading
                    val successState = awaitItem() as EmailDetailsState.Success
                    successState.data.id shouldBe emailId
                }
            }
        }
    }

    feature("BackClicked event") {
        scenario("should emit NavigateBack effect") {
            val emailId = "email-1"
            val viewModel = EmailDetailsViewModel(repo, emailId)

            runTest {
                viewModel.effect.test {
                    viewModel.event(EmailDetailsEvent.BackClicked)
                    awaitItem() shouldBe EmailDetailsEffect.NavigateBack
                }
            }
        }
    }
})
