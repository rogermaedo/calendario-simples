package br.com.maedodeam.calendariosimples

import android.content.pm.PackageManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/** Verifica no aparelho o que o pacote instalado realmente pede ao sistema. */
@RunWith(AndroidJUnit4::class)
class AppManifestTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun nenhumaPermissaoSolicitada() {
        val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
        assertEquals(emptyList<String>(), info.requestedPermissions.orEmpty().toList())
        assertEquals(PackageManager.PERMISSION_DENIED, context.checkSelfPermission(android.Manifest.permission.INTERNET))
    }

    @Test fun semServicosReceptoresOuProvedores() {
        val flags = PackageManager.GET_SERVICES or PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS
        val info = context.packageManager.getPackageInfo(context.packageName, flags)
        // androidx.profileinstaller registra um receiver usado apenas pelo sistema/ADB para instalar perfis;
        // ele não roda em segundo plano por conta própria e exige a permissão DUMP de quem o chama.
        val receivers = info.receivers.orEmpty().map { it.name }.filterNot { it == "androidx.profileinstaller.ProfileInstallReceiver" }
        assertEquals(emptyList<String>(), receivers)
        assertEquals(0, info.services.orEmpty().size)
        // androidx.startup (profileinstaller) adiciona um provider; nenhum outro é permitido.
        info.providers.orEmpty().forEach { assertEquals("androidx.startup.InitializationProvider", it.name) }
    }

    @Test fun backupDesativado() {
        val flags = context.applicationInfo.flags
        assertFalse(flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP != 0)
    }
}
