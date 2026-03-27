package com.e22.locker.components.extra

import android.annotation.SuppressLint
import android.app.admin.DevicePolicyManager
import android.app.admin.FactoryResetProtectionPolicy
import android.content.ComponentName
import android.content.Context
import android.os.UserManager
import com.e22.locker.BuildConfig
import com.e22.locker.LockerApp
import com.e22.locker.data.models.jwt.JwtData
import com.e22.locker.data.models.payments.PaymentsResponse
import com.e22.locker.data.models.payments.PaymentsResponseList
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking

object SharedPreferencesManager {

    private fun getPreferencesMain() =
        LockerApp.context.getSharedPreferences("datos", Context.MODE_PRIVATE)

    fun getTokenApi(): String {
        return runBlocking {
            getPreferencesMain().getString("token_auth", "") ?: ""
        }
    }

    @SuppressLint("ApplySharedPref")
    fun saveTokenApi(tokenAuth: String) {
        getPreferencesMain().edit().putString("token_auth", tokenAuth).commit()
        val token = getPreferencesMain().getString("token_auth", "") ?: ""
        getPreferencesMain().edit().putString("token_auth", token).commit()
        println("Saved token succesfully $token")
    }

    fun deleteTokenApi() {
        getPreferencesMain().edit().putString("token_auth", "").commit()
        val token = getPreferencesMain().getString("token_auth", "") ?: ""
        println("Deleted token succesfully $token")
    }


    fun getidContrato() =
        getPreferencesMain().getString("id_contrato", "") ?: ""

    fun saveIdContrato(idContrato: String) =
        getPreferencesMain().edit().putString("id_contrato", idContrato).commit()

    fun getPaymentsData(): PaymentsResponse {
        return runBlocking {
            val response = getPreferencesMain().getString("list_payments", "")
            if (response.isNullOrEmpty()) {
                PaymentsResponse(
                    data = listOf()
                )
            } else {
                try {
                    val gson = Gson()
                    gson.fromJson(response, PaymentsResponse::class.java)
                } catch (e: Exception) {

                    println("Error at getting saved payments: $e")
                    PaymentsResponse(
                        data = listOf()
                    )
                }
            }
        }
    }

    @SuppressLint("ApplySharedPref")
    fun savePaymentsData(listPayments: PaymentsResponse, devicePolicyManager: DevicePolicyManager, componentName: ComponentName) {
        val gson = Gson()
        val json = gson.toJson(listPayments)
        getPreferencesMain().edit().putString("list_payments", json).commit()


        if(devicePolicyManager.isDeviceOwnerApp(LockerApp.context.packageName)) {
            saveAllPaymentsPayed(listPayments.data, devicePolicyManager, componentName)
        }
    }

    @SuppressLint("ApplySharedPref")
    fun saveInitialTime(ntpTime: Long, elapsedRealtime: Long) {
        getPreferencesMain().edit()
            .putLong("ntpStartTime", ntpTime)
            .putLong("elapsedRealtimeStart", elapsedRealtime).commit()
        val ntpElapsed = getPreferencesMain().getLong("ntpStartTime", 0L)
        val elapsedReal = getPreferencesMain().getLong("elapsedRealtimeStart", 0L)
        println("NTP $ntpElapsed, Real: $elapsedReal")
    }

    fun updateFirstTime(isFirstTime: Boolean): Boolean {
        return getPreferencesMain().edit().putBoolean("is_first_time", isFirstTime)
            .commit()
    }

    fun getNtpStartTime(): Long {
        return getPreferencesMain().getLong("ntpStartTime", 0L)
    }

    fun getElapsedRealTime(): Long {
        return getPreferencesMain().getLong("elapsedRealtimeStart", 0L)
    }

    fun isFirstTime(): Boolean {
        return getPreferencesMain().getBoolean("is_first_time", true)
    }

    @SuppressLint("ApplySharedPref")
    fun saveJwtData(dataFromJwt: JwtData) {
        val gson = Gson()
        val json = gson.toJson(dataFromJwt)
        getPreferencesMain().edit().putString("jwt_data", json).commit()
        val jwtData = getPreferencesMain().getString("jwt_data", "") ?: ""
        println("Saved token succesfully $jwtData")
    }


    fun getJwtData(): JwtData {
        return runBlocking {
            val response = getPreferencesMain().getString("jwt_data", "")
            if (response.isNullOrEmpty()) {
                JwtData()
            } else {
                try {
                    val gson = Gson()
                    gson.fromJson(response, JwtData::class.java)
                } catch (e: Exception) {
                    println("Error at getting jwt data: $e")
                    JwtData()
                }
            }
        }
    }

    fun getUserInitials(): String {
        return runBlocking {
            val response = getPreferencesMain().getString("jwt_data", "")
            if (response.isNullOrEmpty()) {
                ""
            } else {
                try {
                    val gson = Gson()
                    val user = gson.fromJson(response, JwtData::class.java)
                    val firstNameInitial = user.name?.first()?.uppercase()
                    val lastNameInitial = user.lastName?.first()?.uppercase()
                    val fullNameInitials = firstNameInitial + lastNameInitial
                    fullNameInitials

                } catch (e: Exception) {
                    println("Error at getting jwt data: $e")
                    ""
                }
            }
        }
    }

    fun saveNotificationSent(paymentId: String, key: String) {
        val savedNotifications =
            getPreferencesMain().getStringSet(paymentId, emptySet())?.toMutableSet()
                ?: mutableSetOf()
        savedNotifications.add(key)
        getPreferencesMain().edit().putStringSet(paymentId, savedNotifications).apply()
    }

    fun hasBeenNotified(paymentId: String, key: String): Boolean {
        return runBlocking {
            val savedNotifications =
                getPreferencesMain().getStringSet(paymentId, emptySet()) ?: emptySet()
            savedNotifications.contains(key)
        }
    }

    @SuppressLint("ApplySharedPref")
    fun saveLastRequestDate(date: String) {
        getPreferencesMain().edit().putString("last_request_date", date).commit()
    }

    fun getLastRequestDate(): String {
        return runBlocking {
            getPreferencesMain().getString("last_request_date", "") ?: ""
        }
    }

    fun saveRegisterStatus(registered: Boolean) {
        getPreferencesMain().edit().putBoolean("register_status", registered).commit()
    }

    fun getRegisterStatus(): Boolean {
        return runBlocking {
            getPreferencesMain().getBoolean("register_status", false)
        }
    }

    private fun saveAllPaymentsPayed(allPayed: List<PaymentsResponseList>, devicePolicyManager: DevicePolicyManager, componentName: ComponentName) {


        if(allPayed.isNotEmpty() && allPayed.size > 0){

            val allArePaid = allPayed.isNotEmpty() && allPayed.all { it.status == 1 }

            if(allArePaid){
                devicePolicyManager.clearUserRestriction(componentName, UserManager.DISALLOW_ADD_USER)
                devicePolicyManager.clearUserRestriction(componentName, UserManager.DISALLOW_USER_SWITCH)
                devicePolicyManager.clearUserRestriction(componentName, UserManager.DISALLOW_SAFE_BOOT)
                devicePolicyManager.clearUserRestriction(componentName, UserManager.DISALLOW_FACTORY_RESET)
                devicePolicyManager.clearUserRestriction(
                    componentName,
                    UserManager.DISALLOW_DEBUGGING_FEATURES
                )



                clearFactoryResetProtection(devicePolicyManager, componentName)
            }else{
                devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_ADD_USER)
                devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_USER_SWITCH)
                devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_SAFE_BOOT)
                devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_FACTORY_RESET)
                if(BuildConfig.BUILD_TYPE != "debug") {
                    devicePolicyManager.addUserRestriction(
                        componentName,
                        UserManager.DISALLOW_DEBUGGING_FEATURES
                    )
                }
                updatePolicies(devicePolicyManager, componentName)
            }

            getPreferencesMain()
                .edit()
                .putBoolean("all_payments_payed", allArePaid)
                .apply()

        }else{

            devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_ADD_USER)
            devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_USER_SWITCH)
            devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_SAFE_BOOT)
            devicePolicyManager.addUserRestriction(componentName, UserManager.DISALLOW_FACTORY_RESET)
            if(BuildConfig.BUILD_TYPE != "debug") {
                devicePolicyManager.addUserRestriction(
                    componentName,
                    UserManager.DISALLOW_DEBUGGING_FEATURES
                )
            }
            updatePolicies(devicePolicyManager, componentName)

            getPreferencesMain()
                .edit()
                .putBoolean("all_payments_payed", false)
                .apply()

        }

    }

    fun getAllPaymentsPayed(): Boolean {
        return runBlocking {
            getPreferencesMain().getBoolean("all_payments_payed", false)
        }
    }

    private fun clearFactoryResetProtection(devicePolicyManager: DevicePolicyManager, componentName: ComponentName) {
        try {
            devicePolicyManager.setFactoryResetProtectionPolicy(
                componentName,
                null // Esto remueve la política
            )
        } catch (e: Exception) {
            println("Error al limpiar FRP: $e")
        }
    }

    private fun updatePolicies(devicePolicyManager: DevicePolicyManager, componentName: ComponentName) {
        try {
            devicePolicyManager.setFactoryResetProtectionPolicy(
                componentName,
                FactoryResetProtectionPolicy.Builder()
                    .setFactoryResetProtectionAccounts(listOf("112722528580642833502"))
                    .build()
            )
        } catch (e: Exception) {
            println("$e")
        }
    }

     fun isPasswordCreated() : Boolean {
        return runBlocking {
            getPreferencesMain().getBoolean("password_created", false)
        }
    }

     fun setPasswordCreated(created: Boolean) {
        getPreferencesMain().edit().putBoolean("password_created", created).commit()
    }



}