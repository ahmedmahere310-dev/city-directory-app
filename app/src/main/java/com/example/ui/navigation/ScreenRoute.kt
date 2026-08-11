package com.example.ui.navigation

sealed class ScreenRoute(val route: String, val titleAr: String) {
    object Home : ScreenRoute("home", "الرئيسية")
    object ServicesList : ScreenRoute("services_list", "قائمة الخدمات")
    object ServiceDetail : ScreenRoute("service_detail", "تفاصيل الخدمة")
    object AddService : ScreenRoute("add_service", "إضافة خدمة")
    object AdminApproval : ScreenRoute("admin_approval", "مراجعة الأدمن")
    object Profile : ScreenRoute("profile", "الملف الشخصي")
}
