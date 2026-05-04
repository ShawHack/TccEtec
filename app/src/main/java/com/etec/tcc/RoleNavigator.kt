package com.etec.tcc

import android.app.Activity
import android.content.Intent
import com.etec.tcc.auth.UserRole

object RoleNavigator {
    fun openHome(activity: Activity, role: UserRole) {
        val clazz = when (role) {
            UserRole.STUDENT -> dashboard::class.java
            UserRole.GUARDIAN -> MainActivity::class.java
            UserRole.COORDINATOR -> CoordinatorActivity::class.java
        }
        activity.startActivity(Intent(activity, clazz))
    }
}
