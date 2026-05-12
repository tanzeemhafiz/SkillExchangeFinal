package com.skillexchange

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import com.skillexchange.ui.Screen
import com.skillexchange.ui.screens.auth.OtpVerifyScreen
import com.skillexchange.ui.screens.auth.PhoneAuthScreen
import com.skillexchange.ui.screens.board.CreatePostScreen
import com.skillexchange.ui.screens.board.SkillBoardScreen
import com.skillexchange.ui.screens.chat.ChatScreen
import com.skillexchange.ui.screens.dashboard.DashboardScreen
import com.skillexchange.ui.screens.profile.ProfileScreen
import com.skillexchange.ui.screens.swap.SwapDetailScreen
import com.skillexchange.ui.theme.SkillExchangeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkillExchangeTheme {
                // Renamed to avoid collision with SkillExchangeApp Application class
                MainNavigation(auth = auth)
            }
        }
    }
}

@Composable
fun MainNavigation(auth: FirebaseAuth) {
    val navController = rememberNavController()
    val startDestination = if (auth.currentUser != null) Screen.SkillBoard.route
                           else Screen.PhoneAuth.route

    val navBackStack by navController.currentBackStackEntryAsState()
    val currentDest  = navBackStack?.destination

    val bottomNavRoutes = listOf(Screen.SkillBoard.route, Screen.Dashboard.route)
    val showBottomBar   = auth.currentUser != null &&
                          currentDest?.route in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    listOf(
                        Triple(Screen.SkillBoard.route, "Board",   Icons.Default.Home),
                        Triple(Screen.Dashboard.route,  "Profile", Icons.Default.Person)
                    ).forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentDest?.hierarchy?.any { it.route == route } == true,
                            onClick  = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState    = true
                                }
                            },
                            icon  = { Icon(icon, label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(innerPadding)
        ) {

            // ── Auth ──────────────────────────────────────────────────────────
            composable(Screen.PhoneAuth.route) {
                PhoneAuthScreen(
                    onOtpSent = { phone, verificationId ->
                        navController.navigate(Screen.OtpVerify.withArgs(phone, verificationId))
                    }
                )
            }

            composable(
                route = Screen.OtpVerify.route,
                arguments = listOf(
                    navArgument("phone") { type = NavType.StringType },
                    navArgument("vid")   { type = NavType.StringType }
                )
            ) { back ->
                val phone          = back.arguments?.getString("phone") ?: ""
                val verificationId = back.arguments?.getString("vid")   ?: ""
                OtpVerifyScreen(
                    phone = phone,
                    verificationId = verificationId,
                    onSuccess = {
                        navController.navigate(Screen.SkillBoard.route) {
                            popUpTo(Screen.PhoneAuth.route) { inclusive = true }
                        }
                    }
                )
            }

            // ── Skill Board ───────────────────────────────────────────────────
            composable(Screen.SkillBoard.route) {
                SkillBoardScreen(
                    onPostClick  = { postId ->
                        navController.navigate(Screen.PostDetail.withId(postId))
                    },
                    onCreatePost = { navController.navigate(Screen.CreatePost.route) }
                )
            }

            composable(Screen.CreatePost.route) {
                CreatePostScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Screen.PostDetail.route,
                arguments = listOf(navArgument("postId") { type = NavType.StringType })
            ) { back ->
                val postId = back.arguments?.getString("postId") ?: return@composable
                SwapDetailScreen(
                    postId = postId,
                    onBack = { navController.popBackStack() },
                    onOpenChat = { swapId ->
                        navController.navigate(Screen.Chat.withId(swapId))
                    }
                )
            }

            // ── Chat ──────────────────────────────────────────────────────────
            composable(
                route = Screen.Chat.route,
                arguments = listOf(navArgument("swapId") { type = NavType.StringType })
            ) { back ->
                val swapId = back.arguments?.getString("swapId") ?: return@composable
                ChatScreen(
                    swapId = swapId,
                    onBack = { navController.popBackStack() }
                )
            }

            // ── Dashboard ─────────────────────────────────────────────────────
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onEditProfile = {
                        val uid = auth.currentUser?.uid ?: return@DashboardScreen
                        navController.navigate(Screen.Profile.withUid(uid))
                    },
                    onSignOut = {
                        navController.navigate(Screen.PhoneAuth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // ── Profile edit ──────────────────────────────────────────────────
            composable(
                Screen.Profile.route,
                arguments = listOf(navArgument("uid") { type = NavType.StringType })
            ) { back ->
                val uid = back.arguments?.getString("uid") ?: return@composable
                ProfileScreen(
                    uid    = uid,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
