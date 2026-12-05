package com.arrazyfathan.pocketrig.presentation.util

import android.content.Context
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.platform.LocalContext

/**
 * Context-free text abstraction allowing ViewModels and MVI effects to reference
 * `strings.xml` resources and plurals cleanly while keeping presentation logic unit-testable.
 */
@Immutable
sealed interface UiText {
    data class DynamicString(val value: String) : UiText

    data class StringResource(@StringRes val resId: Int, val args: List<Any> = emptyList()) : UiText {
        constructor(@StringRes resId: Int, vararg args: Any) : this(resId, args.toList())
    }

    data class PluralResource(@PluralsRes val resId: Int, val count: Int, val args: List<Any> = listOf(count)) : UiText

    fun resolve(context: Context): String = when (this) {
        is DynamicString -> value

        is StringResource -> if (args.isEmpty()) {
            context.getString(resId)
        } else {
            val resolvedArgs = args.map { arg ->
                if (arg is UiText) arg.resolve(context) else arg
            }.toTypedArray()
            context.getString(resId, *resolvedArgs)
        }

        is PluralResource -> {
            val resolvedArgs = args.map { arg ->
                if (arg is UiText) arg.resolve(context) else arg
            }.toTypedArray()
            context.resources.getQuantityString(resId, count, *resolvedArgs)
        }
    }

    @Composable
    fun asString(): String = resolve(LocalContext.current)
}
