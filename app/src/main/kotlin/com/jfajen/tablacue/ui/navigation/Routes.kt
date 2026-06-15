package com.jfajen.tablacue.ui.navigation

/**
 * Navigation routes for the app.
 */
sealed class Routes(val route: String) {
    /**
     * Setup screen - shows list of solos.
     */
    data object Setup : Routes("setup")

    /**
     * Performance screen - tap-to-advance tempo sequence.
     * @param soloId Solo ID parameter
     */
    data class Performance(val soloId: String) : Routes("performance/{soloId}") {
        companion object {
            const val routePattern = "performance/{soloId}"
            fun createRoute(soloId: String) = "performance/$soloId"
        }
    }

    /**
     * Solo editor screen - create/edit solo and tempos.
     * @param soloId Solo ID parameter (null for new solo)
     */
    data class Editor(val soloId: String?) : Routes("editor/{soloId}") {
        companion object {
            const val routePattern = "editor?soloId={soloId}"
            fun createRoute(soloId: String?) = if (soloId != null) "editor?soloId=$soloId" else "editor"
        }
    }
}
