package com.example.data.repository

import com.example.data.local.CategoryEntity
import com.example.data.local.CityEntity
import com.example.data.local.NoticeEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.ServiceEntity
import com.example.data.local.UserEntity

object SampleData {

    val CITIES = listOf(
        CityEntity(id = "c1", name = "القاهرة الجديدة", slug = "new-cairo"),
        CityEntity(id = "c2", name = "مدينة الشروق", slug = "el-shorouk"),
        CityEntity(id = "c3", name = "العاصمة الإدارية", slug = "new-capital"),
        CityEntity(id = "c4", name = "مدينة 6 أكتوبر", slug = "october"),
        CityEntity(id = "c5", name = "مدينة بدر", slug = "badr")
    )

    val CATEGORIES = listOf(
        CategoryEntity(id = "cat_tech", name = "فنيين وصيانة", iconName = "build", description = "كهرباء، سباكة، تكييف، أجهزة منزلية"),
        CategoryEntity(id = "cat_shop", name = "محلات وسوبرماركت", iconName = "shopping_cart", description = "بقال، خضار وفواكه، خردوات"),
        CategoryEntity(id = "cat_health", name = "عيادات وصيدليات", iconName = "local_hospital", description = "أطباء، صيدليات 24 ساعة، معامل"),
        CategoryEntity(id = "cat_food", name = "مطاعم وكافيهات", iconName = "restaurant", description = "وجبات سريعة، مشويات، كافيهات"),
        CategoryEntity(id = "cat_delivery", name = "خدمات توصيل", iconName = "delivery_dining", description = "دليفري، نقل عفش، مشاوير خاصة")
    )

    val INITIAL_NOTICES = listOf(
        NoticeEntity(
            id = "n1",
            cityId = "c1",
            title = "جدول صيانة شبكة المياه الدوري",
            content = "تنويه لجميع سكان الأحياء الثالث والرابع بالتجمع الخامس: سيتم ضخ المياه بضغط قوي بعد أعمال الصيانة الدورية مساء اليوم.",
            dateText = "اليوم 10:30 ص",
            tag = "تنويه مهم",
            author = "جهاز القاهرة الجديدة"
        ),
        NoticeEntity(
            id = "n2",
            cityId = "c1",
            title = "افتتاح فرع صيدليات جديد 24 ساعة",
            content = "تمت إضافة صيدلية د. شادي المعتمدة بالخدمة الليلية 24 ساعة لتلبية الحالات العاجلة.",
            dateText = "أمس",
            tag = "خدمات جديدة",
            author = "دليل المدن الذكية"
        ),
        NoticeEntity(
            id = "n3",
            cityId = "c2",
            title = "حملة تطعيمات حرة بالمركز الطبي الشروق",
            content = "تبدأ اليوم حملة التطعيمات الموسمية بالمركز الطبي الثاني من 9 صباحاً حتى 5 مساءً.",
            dateText = "منذ ساعتين",
            tag = "صحة المجتمع",
            author = "الإدارة الطبية بالشروق"
        )
    )

    val INITIAL_SERVICES = listOf(
        // القاهرة الجديدة
        ServiceEntity(
            id = "s1",
            name = "الأسطى الشبراوي - سباك ممتاز",
            categoryId = "cat_tech",
            cityId = "c1",
            phone = "01012345671",
            whatsapp = "01012345671",
            address = "التجمع الخامس - الحي الثالث، بالقرب من الفاطمية",
            description = "صيانة جميع أعمال السباكة، تأسيس شقق، وتصليح تسريبات المياه وتراكيب الأدوات الصحية على أعلى مستوى.",
            avgRating = 4.8f,
            totalRatings = 15,
            status = "approved",
            isVerified = true,
            is24Hours = false,
            isOpenNow = true,
            priceTier = "اقتصادي",
            workingHours = "8:00 ص - 10:00 م"
        ),
        ServiceEntity(
            id = "s2",
            name = "صيدلية شادي 24 ساعة",
            categoryId = "cat_health",
            cityId = "c1",
            phone = "01123456782",
            whatsapp = "01123456782",
            address = "التجمع الأول - مجاورة 4 بجوار الماركت المركزي",
            description = "خدمة دواء وتوصيل للمنازل على مدار 24 ساعة، قياس ضغط وسكر واستشارات صيدلانية.",
            avgRating = 4.6f,
            totalRatings = 28,
            status = "approved",
            isVerified = true,
            is24Hours = true,
            isOpenNow = true,
            priceTier = "متوسط",
            workingHours = "مفتوح 24/7"
        ),
        ServiceEntity(
            id = "s3",
            name = "مطعم العمدة للمشويات",
            categoryId = "cat_food",
            cityId = "c1",
            phone = "01234567893",
            whatsapp = "01234567893",
            address = "التجمع الخامس - شارع التسعين الشمالي، مول جاردنيا",
            description = "أشهى أنواع المشويات والوجبات الشرقية، كباب وكفتة، وتجهيز العزومات والطلبات الخارجية.",
            avgRating = 4.9f,
            totalRatings = 42,
            status = "approved",
            isVerified = true,
            is24Hours = false,
            isOpenNow = true,
            priceTier = "مميز",
            workingHours = "11:00 ص - 2:00 ص"
        ),
        ServiceEntity(
            id = "s4",
            name = "سوبرماركت البركة والتوصيل السريع",
            categoryId = "cat_shop",
            cityId = "c1",
            phone = "01098765432",
            whatsapp = "01098765432",
            address = "حي النرجس 2 - بالقرب من مسجد الشربتلي",
            description = "جميع المواد الغذائية، الألبان، والمنتجات الطازجة، مع توصيل مجاني خلال 20 دقيقة.",
            avgRating = 4.4f,
            totalRatings = 19,
            status = "approved",
            isVerified = true,
            is24Hours = true,
            isOpenNow = true,
            priceTier = "اقتصادي",
            workingHours = "مفتوح 24/7"
        ),

        // الشروق
        ServiceEntity(
            id = "s5",
            name = "المهندس محمود - صيانة تكييفات",
            categoryId = "cat_tech",
            cityId = "c2",
            phone = "01055544332",
            whatsapp = "01055544332",
            address = "الشروق 1 - المنطقة الأولى عمارات",
            description = "تركيب وصيانة وتنظيف جميع أنواع التكييفات، شحن فريون أصلي بضمان 6 أشهر.",
            avgRating = 4.7f,
            totalRatings = 11,
            status = "approved",
            isVerified = true,
            is24Hours = false,
            isOpenNow = true,
            priceTier = "متوسط",
            workingHours = "9:00 ص - 9:00 م"
        ),
        ServiceEntity(
            id = "s6",
            name = "عيادة د. أحمد طاهر - أطفال وتطعيمات",
            categoryId = "cat_health",
            cityId = "c2",
            phone = "01188899001",
            whatsapp = "01188899001",
            address = "الشروق 2 - المركز الطبي الثاني",
            description = "استشاري طب الأطفال وحديثي الولادة، متابعة النمو والتغذية وتطعيمات الأطفال.",
            avgRating = 5.0f,
            totalRatings = 24,
            status = "approved",
            isVerified = true,
            is24Hours = false,
            isOpenNow = true,
            priceTier = "مميز",
            workingHours = "4:00 م - 10:00 م"
        ),
        ServiceEntity(
            id = "s7",
            name = "خدمة مشوارك دليفري الشروق",
            categoryId = "cat_delivery",
            cityId = "c2",
            phone = "01200112233",
            whatsapp = "01200112233",
            address = "تغطية شاملة لكافة أحياء مدينة الشروق والجامعة الفرنسية",
            description = "توصيل طلبات، شراء مستلزمات، ونقل أوراق وطانيات بأسعار مناسبة وأمان تام.",
            avgRating = 4.5f,
            totalRatings = 16,
            status = "approved",
            isVerified = true,
            is24Hours = true,
            isOpenNow = true,
            priceTier = "اقتصادي",
            workingHours = "مفتوح 24/7"
        ),

        // العاصمة الإدارية
        ServiceEntity(
            id = "s8",
            name = "مركز النور لخدمات الكهرباء الذكية",
            categoryId = "cat_tech",
            cityId = "c3",
            phone = "01011223344",
            whatsapp = "01011223344",
            address = "العاصمة الإدارية - الحي السكني R3",
            description = "تأسيس وصيانة سمارت هوم، تركيب إنتركم، وكاميرات مراقبة وأعمال الكهرباء الحديثة.",
            avgRating = 4.8f,
            totalRatings = 9,
            status = "approved",
            isVerified = true,
            is24Hours = false,
            isOpenNow = true,
            priceTier = "مميز",
            workingHours = "9:00 ص - 8:00 م"
        ),

        // Pending service for Admin demo!
        ServiceEntity(
            id = "s_pending_1",
            name = "مخبز وبلدي الشروق الفاخر",
            categoryId = "cat_food",
            cityId = "c2",
            phone = "01077665544",
            whatsapp = "01077665544",
            address = "الشروق - حي الشباب بجوار المول التجاري",
            description = "مخبوزات طازجة وفطير مشلتت وحلويات شرقية، بانتظار موافقة الأدمن.",
            avgRating = 0.0f,
            totalRatings = 0,
            status = "pending",
            addedBy = "أحمد مصطفى"
        )
    )

    val INITIAL_REVIEWS = listOf(
        ReviewEntity(
            id = "r1",
            serviceId = "s1",
            userName = "محمد السيد",
            rating = 5,
            comment = "فني ممتاز ومحترم جداً، جاء في الميعاد بالضبط وحل مشكلة التسريب بمهارة."
        ),
        ReviewEntity(
            id = "r2",
            serviceId = "s1",
            userName = "مهندس وائل",
            rating = 4,
            comment = "شغل نضيف وأسعار معقولة جداً مقارنة بالسوق."
        ),
        ReviewEntity(
            id = "r3",
            serviceId = "s3",
            userName = "أميرة حسن",
            rating = 5,
            comment = "المشويات سخنة وجميلة جداً والتوصيل سريع. أنصح الجميع بالتجربة!"
        ),
        ReviewEntity(
            id = "r4",
            serviceId = "s6",
            userName = "داليا خالد",
            rating = 5,
            comment = "دكتور خلوق وصبور جداً مع الأطفال وتشخيصه دقيق جداً."
        )
    )

    val DEFAULT_USER = UserEntity(
        id = "current_user",
        name = "محمد عبد الله",
        phone = "01099887766",
        defaultCityId = "c1",
        isAdmin = true // Set default admin true so user can easily test the admin panel directly!
    )
}
