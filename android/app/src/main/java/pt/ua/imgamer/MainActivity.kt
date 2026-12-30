package pt.ua.imgamer

import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

// ecrã principal com a barra de baixo (Novidades, LFG, Convites, Pesquisa e Perfil)
class MainActivity : AppCompatActivity() {

    private lateinit var barraBaixo: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_main)
        ajustarAoEcra(findViewById(R.id.main))

        // a toolbar faz de action bar senão o menu não aparece
        setSupportActionBar(findViewById<Toolbar>(R.id.barra))
        supportActionBar?.setDisplayShowTitleEnabled(false)

        barraBaixo = findViewById(R.id.barra_baixo)
        barraBaixo.setOnItemSelectedListener { item ->
            abrirAba(item.itemId)
            true
        }

        // ao rodar o ecrã o android repõe a aba sozinho
        if (savedInstanceState == null) {
            abrirAba(R.id.aba_novidades)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_principal, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.menu_atualizar -> {
                // abre a mesma aba de novo e ela carrega tudo outra vez
                abrirAba(barraBaixo.selectedItemId)
                return true
            }
            R.id.menu_sair -> {
                perguntarSair()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun abrirAba(aba: Int) {
        val fragmento: Fragment = when (aba) {
            R.id.aba_lfg -> LfgFragment()
            R.id.aba_convites -> ConvitesFragment()
            R.id.aba_pesquisa -> PesquisaFragment()
            R.id.aba_perfil -> PerfilFragment()
            else -> NovidadesFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.conteudo, fragmento)
            .commit()
    }

    private fun perguntarSair() {
        AlertDialog.Builder(this)
            .setMessage(R.string.sair_pergunta)
            .setPositiveButton(R.string.sair) { _, _ -> sair() }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    // apaga o token no site e tbm no telemóvel
    private fun sair() {
        Thread {
            Api.pedir(this, "logout.php", mapOf(), true)
            runOnUiThread { voltarAoLogin(this) }
        }.start()
    }
}
