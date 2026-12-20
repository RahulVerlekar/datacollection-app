package com.rahulverlekar.datacollection.presentation.submissions

import com.rahulverlekar.datacollection.presentation.SubmissionRow
import com.rahulverlekar.datacollection.presentation.components.UiState

data class ListState(
    val date: Long = System.currentTimeMillis(),
    val entries: UiState<List<SubmissionRow>> = UiState.Loading
)

enum class ListIntent { Retry, RefreshDate, Add }
enum class ListEffect { OpenForm }
