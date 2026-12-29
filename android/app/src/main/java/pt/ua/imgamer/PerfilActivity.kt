package pt.ua.imgamer

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

// perfil de outro jogador, usa o mesmo ecrã da aba Perfil
class PerfilActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_perfil)
        ajustarAoEcra(findViewById(R.id.main))

        // seta para voltar ao anúncio
        setSupportActionBar(findViewById<Toolbar>(R.id.barra))
        supportActionBar?.title = getString(R.string.aba_perfil)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // ao rodar o ecrã o android repõe o perfil sozinho
        if (savedInstanceState == null) {
            val perfil = PerfilFragment()
            perfil.arguments = intent.extras
            supportFragmentManager.beginTransaction()
                .replace(R.id.perfil, perfil)
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
