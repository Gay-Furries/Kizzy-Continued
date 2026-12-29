/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * GetInstalledApps.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.kizzy.data.utils

import android.content.Context
import android.content.Intent

data class AppsInfo(
    val name: String,
    val pkg: String,
    val isChecked: Boolean = false,
)

fun getInstalledApps(
    context: Context,
    isEnabled: (String) -> Boolean,
): List<AppsInfo> {
    val pm = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val infoIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_INFO)
    val launchable = pm.queryIntentActivities(launcherIntent, 0) + pm.queryIntentActivities(infoIntent, 0)
    return launchable
        .asSequence()
        .mapNotNull { it.activityInfo?.applicationInfo }
        .distinctBy { it.packageName }
        .map { app ->
            AppsInfo(
                name = app.loadLabel(pm).toString(),
                pkg = app.packageName,
                isChecked = isEnabled(app.packageName)
            )
        }
        .sortedBy { it.name }
        .toList()
}
