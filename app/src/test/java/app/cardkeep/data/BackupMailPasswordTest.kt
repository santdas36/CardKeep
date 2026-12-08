package app.cardkeep.data

import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class BackupMailPasswordTest {
    // Synthetic opaque blobs: these tests never decrypt credentials or connect to mail servers.
    private val blob = byteArrayOf(1, 2, 3)
    private val saved = MailAccount(user = "person@example.invalid", host = "imap.example.invalid", passwordEnc = blob)

    private fun retained(
        user: String = saved.user,
        host: String = saved.host,
        port: Int = saved.port,
        existing: List<MailAccount> = listOf(saved),
    ) = Backup.retainedMailPassword(existing, user, host, port)

    @Test fun unchangedIdentityAndEndpointKeepPassword() {
        assertSame(blob, retained())
    }

    @Test fun changedHostRequiresPassword() {
        assertNull(retained(host = "other.example.invalid"))
    }

    @Test fun changedPortRequiresPassword() {
        assertNull(retained(port = 1993))
    }

    @Test fun newAccountRequiresPassword() {
        assertNull(retained(user = "new@example.invalid"))
    }

    @Test fun freshInstallHasNoPasswordToInherit() {
        assertNull(retained(existing = emptyList()))
    }

    @Test fun accountWithoutPasswordStaysUnready() {
        assertNull(retained(existing = listOf(MailAccount(user = saved.user, host = saved.host))))
    }

    @Test fun usernameCaseChangeRequiresPassword() {
        assertNull(retained(user = "Person@example.invalid"))
    }

    @Test fun hostIsNotNormalizedIntoATrustedEndpoint() {
        listOf("IMAP.example.invalid", "imap.example.invalid.", " imap.example.invalid", "imap.example.invalid ").forEach {
            assertNull("Host spelling must match exactly: $it", retained(host = it))
        }
    }

    @Test fun ambiguousLocalMatchesRequirePasswordInEitherOrder() {
        val duplicate = MailAccount(user = saved.user, host = saved.host, passwordEnc = byteArrayOf(4, 5, 6))
        assertNull(retained(existing = listOf(saved, duplicate)))
        assertNull(retained(existing = listOf(duplicate, saved)))
    }

    @Test fun otherLocalAccountsCannotSupplyOrOverridePassword() {
        val differentHost = MailAccount(user = saved.user, host = "other.example.invalid", passwordEnc = byteArrayOf(4))
        val differentUser = MailAccount(user = "new@example.invalid", host = saved.host, passwordEnc = byteArrayOf(5))
        assertSame(blob, retained(existing = listOf(differentHost, saved, differentUser)))
        assertSame(blob, retained(existing = listOf(differentUser, saved, differentHost)))
        assertNull(retained(existing = listOf(differentHost, differentUser)))
    }
}
