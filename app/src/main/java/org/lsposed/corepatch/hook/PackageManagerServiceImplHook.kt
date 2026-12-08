package org.lsposed.corepatch.hook

import android.content.Context
import org.lsposed.corepatch.Config
import org.lsposed.corepatch.XposedHelper.findClassIfExists
import org.lsposed.corepatch.XposedHelper.hookBefore

object PackageManagerServiceImplHook : BaseHook() {
    override val name = "PackageManagerServiceImplHook"

    override fun hook() {
        val packageManagerServiceImplClazz =
            findClassIfExists("com.android.server.pm.PackageManagerServiceImpl") ?: return
        val verifyInstallFromShellMethod = packageManagerServiceImplClazz.getDeclaredMethod(
            "verifyInstallFromShell",
            Context::class.java,
            Int::class.javaPrimitiveType,
            String::class.java
        )
        hookBefore(verifyInstallFromShellMethod) { callback ->
            if (Config.isDisableHyperOsAdbInstallRestrictionsEnabled()) {
                callback.returnAndSkip(null)
            }
        }
    }
}
