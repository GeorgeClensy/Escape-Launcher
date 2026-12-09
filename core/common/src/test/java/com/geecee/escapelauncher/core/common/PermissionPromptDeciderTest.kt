package com.geecee.escapelauncher.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionPromptDeciderTest {

    @Test
    fun `first click requests system dialog`() {
        val action = PermissionPromptDecider.decideOnClick(
            isGranted = false,
            shouldShowRationale = false,
            permanentlyDenied = false
        )

        assertEquals(PermissionClickAction.REQUEST_DIALOG, action)
    }

    @Test
    fun `first denial enables rationale and does not open settings`() {
        val decision = PermissionPromptDecider.resolveOnResult(
            granted = false,
            rationaleBeforeRequest = false,
            rationaleAfterRequest = true,
            elapsedMs = 600L
        )

        assertEquals(PermissionResultAction.NONE, decision.action)
        assertFalse(decision.permanentlyDenied)
    }

    @Test
    fun `second click after first denial opens dialog again`() {
        val action = PermissionPromptDecider.decideOnClick(
            isGranted = false,
            shouldShowRationale = true,
            permanentlyDenied = false
        )

        assertEquals(PermissionClickAction.REQUEST_DIALOG, action)
    }

    @Test
    fun `second denial hits limit without immediately opening settings`() {
        val decision = PermissionPromptDecider.resolveOnResult(
            granted = false,
            rationaleBeforeRequest = true,
            rationaleAfterRequest = false,
            elapsedMs = 600L
        )

        assertEquals(PermissionResultAction.NONE, decision.action)
        assertTrue(decision.permanentlyDenied)
    }

    @Test
    fun `click after hitting limit opens settings`() {
        val action = PermissionPromptDecider.decideOnClick(
            isGranted = false,
            shouldShowRationale = false,
            permanentlyDenied = true
        )

        assertEquals(PermissionClickAction.OPEN_SETTINGS, action)
    }

    @Test
    fun `dismissing first dialog allows dialog again on next click`() {
        val decision = PermissionPromptDecider.resolveOnResult(
            granted = false,
            rationaleBeforeRequest = false,
            rationaleAfterRequest = false,
            elapsedMs = 500L
        )

        assertEquals(PermissionResultAction.NONE, decision.action)
        assertFalse(decision.permanentlyDenied)
    }

    @Test
    fun `dismissing second dialog keeps rationale active and allows dialog again`() {
        val decision = PermissionPromptDecider.resolveOnResult(
            granted = false,
            rationaleBeforeRequest = true,
            rationaleAfterRequest = true,
            elapsedMs = 500L
        )

        assertEquals(PermissionResultAction.NONE, decision.action)
        assertFalse(decision.permanentlyDenied)
    }

    @Test
    fun `instant auto rejection without dialog opens settings and marks permanently denied`() {
        val decision = PermissionPromptDecider.resolveOnResult(
            granted = false,
            rationaleBeforeRequest = false,
            rationaleAfterRequest = false,
            elapsedMs = 50L
        )

        assertEquals(PermissionResultAction.OPEN_SETTINGS, decision.action)
        assertTrue(decision.permanentlyDenied)
    }

    @Test
    fun `granting permission clears permanently denied flag`() {
        val decision = PermissionPromptDecider.resolveOnResult(
            granted = true,
            rationaleBeforeRequest = true,
            rationaleAfterRequest = false,
            elapsedMs = 400L
        )

        assertEquals(PermissionResultAction.NONE, decision.action)
        assertFalse(decision.permanentlyDenied)
    }

    @Test
    fun `if rationale becomes true again click requests dialog even if flag was set`() {
        val action = PermissionPromptDecider.decideOnClick(
            isGranted = false,
            shouldShowRationale = true,
            permanentlyDenied = true
        )

        assertEquals(PermissionClickAction.REQUEST_DIALOG, action)
    }
}
