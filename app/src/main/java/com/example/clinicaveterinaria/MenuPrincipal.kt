package com.example.clinicaveterinaria

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

class MenuPrincipal : AppCompatActivity() {
    companion object {
        private const val EXTRA_SECCION = "target_tab"

        fun intentSeccion(context: Context, seccion: Int): Intent =
            Intent(context, MenuPrincipal::class.java)
                .putExtra(EXTRA_SECCION, seccion)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        internal fun volverASeccion(actividad: AppCompatActivity, seccion: Int) {
            actividad.startActivity(intentSeccion(actividad, seccion))
            actividad.finish()
        }

        internal fun configurarNavegacionFormulario(actividad: AppCompatActivity, seccionActual: Int) {
            val barra = actividad.findViewById<BottomNavigationView>(R.id.bottom_navigation)
            barra.selectedItemId = seccionActual
            barra.setOnItemSelectedListener { item ->
                volverASeccion(actividad, item.itemId)
                true
            }
            barra.setOnItemReselectedListener { item -> volverASeccion(actividad, item.itemId) }
        }
    }

    private lateinit var bottomNavigationView: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu_principal)

        bottomNavigationView = findViewById(R.id.bottom_navigation)

        bottomNavigationView.setOnItemSelectedListener { item ->
            mostrarSeccion(item.itemId)
            true
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        if (savedInstanceState == null) {
            handleIntent(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    fun selectTab(itemId: Int) {
        if (bottomNavigationView.selectedItemId != itemId) {
            bottomNavigationView.selectedItemId = itemId
        } else if (supportFragmentManager.findFragmentById(R.id.fragment_container) == null) {
            mostrarSeccion(itemId)
        }
    }

    private fun handleIntent(intent: Intent) {
        val seccion = intent.getIntExtra(EXTRA_SECCION, R.id.nav_home)
        selectTab(seccion)
        if (seccion == R.id.nav_diagnosticos && intent.getBooleanExtra(DiagnosticoFragment.MOSTRAR_TODOS, false)) {
            supportFragmentManager.setFragmentResult(DiagnosticoFragment.MOSTRAR_TODOS, Bundle())
        }
    }

    private fun mostrarSeccion(itemId: Int) {
        val fragment = when (itemId) {
            R.id.nav_clientes -> ClientesFragment()
            R.id.nav_mascotas -> MascotasFragment()
            R.id.nav_diagnosticos -> DiagnosticoFragment()
            R.id.nav_ajustes -> AjustesFragment()
            else -> HomeFragment()
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
