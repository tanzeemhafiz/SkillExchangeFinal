package com.skillexchange.ui

sealed class Screen(val route: String) {
    // Auth
    object PhoneAuth     : Screen("phone_auth")
    object OtpVerify     : Screen("otp_verify/{phone}?vid={vid}") {
        fun withArgs(phone: String, vid: String) = "otp_verify/$phone?vid=$vid"
    }

    // Main
    object SkillBoard    : Screen("skill_board")
    object PostDetail    : Screen("post_detail/{postId}") {
        fun withId(id: String) = "post_detail/$id"
    }
    object CreatePost    : Screen("create_post")
    
    object Profile       : Screen("profile/{uid}") {
        fun withUid(uid: String) = "profile/$uid"
    }
    
    object Chat          : Screen("chat/{swapId}") {
        fun withId(id: String) = "chat/$id"
    }

    object Dashboard     : Screen("dashboard")
}
