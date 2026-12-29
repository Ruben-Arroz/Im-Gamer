package pt.ua.imgamer

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import org.json.JSONArray
import org.json.JSONObject

// abre quando se carrega num anúncio, dá para entrar e sair da equipa
class AnuncioActivity : AppCompatActivity() {

    private var id = 0

    private lateinit var carregar: ProgressBar
    private lateinit var erro: TextView
    private lateinit var conteudo: LinearLayout
    private lateinit var entrar: Button
    private lateinit var cancelarPedido: Button
    private lateinit var sairEquipa: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_anuncio)
        ajustarAoEcra(findViewById(R.id.main))

        // seta para voltar à lista
        setSupportActionBar(findViewById<Toolbar>(R.id.barra))
        supportActionBar?.title = getString(R.string.anuncio)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        carregar = findViewById(R.id.carregar)
        erro = findViewById(R.id.erro)
        conteudo = findViewById(R.id.conteudo)
        entrar = findViewById(R.id.entrar)
        cancelarPedido = findViewById(R.id.cancelar_pedido)
        sairEquipa = findViewById(R.id.sair_equipa)

        id = intent.getIntExtra("id", 0)

        entrar.setOnClickListener { fazer("entrar") }
        cancelarPedido.setOnClickListener { fazer("cancelar_pedido") }
        sairEquipa.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage(R.string.sair_equipa_pergunta)
                .setPositiveButton(R.string.sair) { _, _ -> fazer("sair") }
                .setNegativeButton(R.string.cancelar, null)
                .show()
        }

        pedir(mapOf("id" to id.toString()), false)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    // entrar, sair ou cancelar o pedido, o site devolve logo o anúncio atualizado
    private fun fazer(acao: String) {
        pedir(mapOf("id" to id.toString(), "acao" to acao), true)
    }

    private fun pedir(parametros: Map<String, String>, post: Boolean) {
        carregar.visibility = View.VISIBLE
        erro.visibility = View.GONE
        entrar.isEnabled = false
        cancelarPedido.isEnabled = false
        sairEquipa.isEnabled = false

        Thread {
            val resposta = Api.pedir(this, "lfg_ver.php", parametros, post)
            runOnUiThread { mostrar(resposta, post) }
        }.start()
    }

    private fun mostrar(resposta: JSONObject, post: Boolean) {
        carregar.visibility = View.GONE
        entrar.isEnabled = true
        cancelarPedido.isEnabled = true
        sairEquipa.isEnabled = true

        if (semSessao(this, resposta)) {
            return
        }

        if (resposta.has("erro")) {
            // sem ligação mostra o erro da ligação, ao entrar ou sair foi a ação que falhou, senão o anúncio já não existe
            erro.text = if (resposta.optBoolean("sem_ligacao")) {
                resposta.getString("erro")
            } else if (post) {
                getString(R.string.acao_falhou)
            } else {
                getString(R.string.anuncio_nao_existe)
            }
            erro.visibility = View.VISIBLE
            return
        }

        conteudo.visibility = View.VISIBLE
        Imagens.mostrar(this, texto(resposta, "imagem"), findViewById<ImageView>(R.id.imagem))

        findViewById<TextView>(R.id.jogo).text = resposta.getString("jogo")
        findViewById<TextView>(R.id.plataforma).text = plataformaAnuncio(this, resposta)
        findViewById<TextView>(R.id.dono).text = getString(R.string.publicado_por, resposta.getString("dono"))

        val data = dataAnuncio(resposta)
        findViewById<TextView>(R.id.no_ar).text = if (resposta.getBoolean("saiu_do_ar")) {
            getString(R.string.saiu_do_ar_a, data)
        } else {
            getString(R.string.no_ar_ate, data)
        }

        findViewById<TextView>(R.id.estado).text = estadoAnuncio(this, resposta)
        findViewById<TextView>(R.id.descricao).text = resposta.getString("descricao")

        mostrarEquipa(resposta.getJSONArray("participantes"))

        val discord = texto(resposta, "discord")
        mostrarOuEsconder(findViewById(R.id.discord), if (discord != null) getString(R.string.discord, discord) else null)

        mostrarBotoes(resposta)
    }

    // ao carregar num jogador abre o perfil dele
    private fun mostrarEquipa(participantes: JSONArray) {
        val lista = findViewById<LinearLayout>(R.id.participantes)
        lista.removeAllViews()

        for (i in 0 until participantes.length()) {
            val jogador = participantes.getJSONObject(i)
            val linha = LayoutInflater.from(this).inflate(R.layout.item_linha, lista, false)
            linha.findViewById<TextView>(R.id.titulo).text = jogador.getString("nome")
            linha.findViewById<TextView>(R.id.detalhe).text = getString(R.string.ver_perfil)
            linha.setOnClickListener {
                val intent = Intent(this, PerfilActivity::class.java)
                intent.putExtra("id", jogador.getInt("id"))
                startActivity(intent)
            }
            lista.addView(linha)
        }

        findViewById<TextView>(R.id.sem_equipa).visibility = if (participantes.length() == 0) View.VISIBLE else View.GONE
    }

    private fun mostrarBotoes(resposta: JSONObject) {
        // nos anúncios com aprovação o entrar faz um pedido ao dono
        entrar.text = if (resposta.getBoolean("aprovar")) getString(R.string.pedir_entrar) else getString(R.string.entrar_equipa)
        entrar.visibility = if (resposta.getBoolean("pode_entrar")) View.VISIBLE else View.GONE
        sairEquipa.visibility = if (resposta.getBoolean("participo")) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.nota_dono).visibility = if (resposta.getBoolean("sou_dono")) View.VISIBLE else View.GONE

        val pedido = texto(resposta, "meu_pedido")
        val textoPedido = when (pedido) {
            "pendente" -> getString(R.string.pedido_pendente)
            "recusado" -> getString(R.string.pedido_recusado)
            else -> null
        }
        mostrarOuEsconder(findViewById(R.id.pedido), textoPedido)
        cancelarPedido.visibility = if (pedido == "pendente") View.VISIBLE else View.GONE
    }
}
