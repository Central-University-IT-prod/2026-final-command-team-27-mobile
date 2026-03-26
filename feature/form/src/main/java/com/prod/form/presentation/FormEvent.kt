package com.prod.form.presentation

sealed interface FormEvent {
    data object FormCompleted : FormEvent
}
