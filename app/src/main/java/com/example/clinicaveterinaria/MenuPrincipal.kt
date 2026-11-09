package com.example.clinicaveterinaria

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MenuPrincipal : AppCompatActivity() {
    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu_principal)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.nav_clientes -> {
                    loadFragment(ClientesFragment())
                    true
                }
                R.id.nav_mascotas -> {
                    loadFragment(MascotasFragment())
                    true
                }
                R.id.nav_diagnosticos -> {
                    loadFragment(DiagnosticoFragment())
                    true
                }
                R.id.nav_ajustes -> {
                    loadFragment(AjustesFragment())
                    true
                }
                else -> false
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    fun selectTab(itemId: Int) {
        if (::bottomNavigationView.isInitialized) {
            bottomNavigationView.selectedItemId = itemId
        }
    }

    private fun handleIntent(intent: Intent?) {
        val targetTab = intent?.getIntExtra("target_tab", R.id.nav_home) ?: R.id.nav_home
        selectTab(targetTab)
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).commit()
    }
}
