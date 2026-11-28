package com.temuunri.lostcampus.utils

object Constants {
    // URL Ngrok untuk akses multi-device online
    const val BASE_URL = "https://temerariously-championlike-lia.ngrok-free.dev/"
    const val API_ENDPOINT = "api/"

    const val PREF_NAME = "lostcampus_prefs"
    const val KEY_TOKEN = "key_token"
    const val KEY_USER_ID = "key_user_id"
    const val KEY_USER_NAME = "key_user_name"
    const val KEY_USER_EMAIL = "key_user_email"
    const val KEY_USER_ROLE = "key_user_role"
    const val KEY_USER_NIM = "key_user_nim"
    const val KEY_USER_AVATAR = "key_user_avatar"

    const val EXTRA_REPORT_ID = "extra_report_id"
    const val EXTRA_REPORT = "extra_report"
    const val EXTRA_CLAIM_ID = "extra_claim_id"
    const val EXTRA_CONVERSATION_ID = "extra_conversation_id"
    const val EXTRA_OTHER_USER_NAME = "extra_other_user_name"
    const val EXTRA_FILTER_STATUS = "extra_filter_status"

    // Share Location Extras & Default Kampus UNRI Bina Widya Panam
    const val EXTRA_LATITUDE = "extra_latitude"
    const val EXTRA_LONGITUDE = "extra_longitude"
    const val EXTRA_LOCATION_NAME = "extra_location_name"
    const val EXTRA_LOCATION_ADDRESS = "extra_location_address"
    const val DEFAULT_UNRI_LAT = 0.4789
    const val DEFAULT_UNRI_LNG = 101.3806

    val DEFAULT_CATEGORIES = listOf(
        "Elektronik & Gadget",
        "Dokumen & Kartu Identitas",
        "Dompet & Tas",
        "Kunci & Kendaraan",
        "Pakaian & Aksesoris",
        "Buku & Alat Tulis",
        "Lain-lain"
    )
}
