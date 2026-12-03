package pt.ua.imgamer

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import kotlin.math.roundToInt

// abre quando se carrega num jogo das novidades, mostra o preço em cada loja
class JogoActivity : AppCompatActivity() {

    private lateinit var carregar: ProgressBar
    private lateinit var erro: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_jogo)
        ajustarAoEcra(findViewById(R.id.main))

        setSupportActionBar(findViewById<Toolbar>(R.id.barra))
        supportActionBar?.title = getString(R.string.jogo)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        carregar = findViewById(R.id.carregar)
        erro = findViewById(R.id.erro)

        val nome = intent.getStringExtra("nome") ?: ""
        val gameID = intent.getStringExtra("gameID") ?: ""
        val steam = intent.getStringExtra("steam") ?: ""

        findViewById<TextView>(R.id.nome).text = nome
        Imagens.mostrar(this, intent.getStringExtra("imagem"), findViewById<ImageView>(R.id.imagem), intent.getStringExtra("imagem2"))

        Thread {
            val precos = buscarPrecos(nome, gameID, steam)
            runOnUiThread { mostrar(precos) }
        }.start()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    // devolve as promoções de cada loja (já vêm da mais barata para a mais cara) ou null se a cheapshark falhar
    private fun buscarPrecos(nome: String, gameID: String, steam: String): JSONArray? {
        try {
            var id = gameID

            // os lançamentos não têm o id da cheapshark ent procura pelo jogo da steam ou pelo nome
            if (id == "") {
                val procura = if (steam != "") "games?steamAppID=$steam" else "games?exact=1&title=" + URLEncoder.encode(nome, "UTF-8")
                val encontrados = JSONArray(Api.cheapShark(procura))
                if (encontrados.length() == 0) {
                    return JSONArray()
                }
                id = encontrados.getJSONObject(0).getString("gameID")
            }

            // a cheapshark só dá o número da loja, os nomes vêm à parte
            val nomesLojas = HashMap<String, String>()
            val lojas = JSONArray(Api.cheapShark("stores"))
            for (i in 0 until lojas.length()) {
                val loja = lojas.getJSONObject(i)
                nomesLojas[loja.getString("storeID")] = loja.getString("storeName")
            }

            val precos = JSONObject(Api.cheapShark("games?id=$id")).getJSONArray("deals")
            for (i in 0 until precos.length()) {
                val preco = precos.getJSONObject(i)
                preco.put("loja", nomesLojas[preco.getString("storeID")] ?: "?")
            }
            return precos
        } catch (e: Exception) {
            return null
        }
    }

    private fun mostrar(precos: JSONArray?) {
        carregar.visibility = View.GONE

        if (precos == null) {
            erro.text = getString(R.string.sem_cheapshark)
            erro.visibility = View.VISIBLE
            return
        }

        if (precos.length() == 0) {
            erro.text = getString(R.string.sem_precos)
            erro.visibility = View.VISIBLE
            return
        }

        val lista = findViewById<LinearLayout>(R.id.precos)
        for (i in 0 until precos.length()) {
            val preco = precos.getJSONObject(i)
            val desconto = preco.getDouble("savings").roundToInt()

            val linha = LayoutInflater.from(this).inflate(R.layout.item_linha, lista, false)
            linha.findViewById<TextView>(R.id.titulo).text = preco.getString("loja")
            linha.findViewById<TextView>(R.id.detalhe).text = if (desconto > 0) {
                getString(R.string.preco_desconto, preco.getString("price"), desconto)
            } else {
                getString(R.string.preco, preco.getString("price"))
            }
            lista.addView(linha)
        }
    }
}
