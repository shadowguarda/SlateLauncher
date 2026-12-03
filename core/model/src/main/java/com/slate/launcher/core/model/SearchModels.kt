package com.slate.launcher.core.model

import kotlinx.serialization.Serializable

@Serializable
data class MathEvaluationResult(
    val expression: String,
    val result: String,
    val unitNote: String? = null,
)
