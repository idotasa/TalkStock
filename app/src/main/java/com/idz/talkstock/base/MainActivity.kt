package com.idz.talkstock.base

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.idz.talkstock.R
import com.idz.talkstock.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var binding: ActivityMainBinding? = null
    private var navController: NavController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding?.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding!!.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        // Apply bottom inset padding to the BottomNavigationView so it clears the system navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding!!.bottomNavigation) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, systemBars.bottom)
            insets
        }
        setupNavigation()
    }

    private fun setupNavigation() {
        val navHost = supportFragmentManager.findFragmentById(R.id.mainNavHost) as? NavHostFragment
        navController = navHost?.navController

        navController?.let { controller ->
            binding?.bottomNavigation?.let { bottomNav ->
                NavigationUI.setupWithNavController(bottomNav, controller)

                // Remove tint only from the Add button's icon so the blue circle renders properly,
                // while all other icons keep the normal itemIconTintList (blue/gray selector from XML)
                bottomNav.post {
                    val addItemView = bottomNav.findViewById<View>(R.id.addPostFragment)
                    val iconView = addItemView?.findViewById<ImageView>(
                        com.google.android.material.R.id.navigation_bar_item_icon_view
                    )
                    iconView?.imageTintList = null
                    // Make the Add circle bigger than the default icon size
                    val size = (44 * resources.displayMetrics.density).toInt()
                    iconView?.layoutParams?.width = size
                    iconView?.layoutParams?.height = size
                    iconView?.requestLayout()
                }
            }

            // Hide bottom bar on auth screens
            controller.addOnDestinationChangedListener { _, destination, _ ->
                val authScreens = setOf(R.id.loginFragment, R.id.registerFragment)
                val visibility = if (destination.id in authScreens) View.GONE else View.VISIBLE
                binding?.bottomNavigation?.visibility = visibility
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController?.navigateUp() ?: false || super.onSupportNavigateUp()
    }
}
