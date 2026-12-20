package com.rahulverlekar.datacollection.presentation

import com.rahulverlekar.datacollection.R
import com.rahulverlekar.datacollection.domain.model.Outcome

val Outcome.label: Int
    get() = when (this) {
        Outcome.Successful -> R.string.successful
        Outcome.FollowUp -> R.string.follow_up
        Outcome.Closed -> R.string.closed
        Outcome.Unavailable -> R.string.unavailable
        Outcome.Declined -> R.string.declined
    }
