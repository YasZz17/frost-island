package com.xynn.island
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

class Hook : IXposedHookLoadPackage {
    override fun handleLoadPackage(lp: XC_LoadPackage.LoadPackageParam) {
        if (lp.packageName != "com.android.systemui") return
        val block = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                param.result = if (param.method is java.lang.reflect.Method &&
                    (param.method as java.lang.reflect.Method).returnType == Boolean::class.javaPrimitiveType) false else null
            }
        }
        val classes = listOf(
            "com.android.systemui.statusbar.notification.headsup.HeadsUpManagerPhone",
            "com.android.systemui.statusbar.notification.headsup.HeadsUpManager",
            "com.miui.systemui.notification.MiuiHeadsUpManager"
        )
        val methods = listOf("showNotification", "addNotification", "showHeadsUpNotification", "addHeadsUpNotification")
        for (c in classes) {
            val cls = XposedHelpers.findClassIfExists(c, lp.classLoader) ?: continue
            for (m in methods) {
                try { XposedBridge.hookAllMethods(cls, m, block) } catch (e: Throwable) {}
            }
        }
    }
}
