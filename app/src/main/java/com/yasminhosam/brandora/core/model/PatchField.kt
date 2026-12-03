package com.yasminhosam.brandora.core.model

/**
 * One field in a PATCH request.
 *
 * [Unchanged] omits the key, [Clear] sends an explicit JSON null (the backend treats null as
 * "clear this field"), and [Set] sends the new value. This is deliberately three-state: a plain
 * nullable String cannot tell "leave it alone" apart from "set it to null".
 */
sealed interface PatchField<out T> {
    data object Unchanged : PatchField<Nothing>

    data object Clear : PatchField<Nothing>

    data class Set<T>(val value: T) : PatchField<T>
}
