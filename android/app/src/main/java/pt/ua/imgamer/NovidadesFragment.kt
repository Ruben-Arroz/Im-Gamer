package pt.ua.imgamer

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

// aba Novidades com as promoções da cheapshark e os lançamentos da steam que o site guarda
class NovidadesFragment : Fragment(R.layout.fragment_novidades) {

    // promocoes, recentes ou breve
    private var aba = "promocoes"
    private var pedido = 0

    private lateinit var abaPromocoes: TextView
    private lateinit var abaRecentes: TextView
    private lateinit var abaBreve: TextView
    private lateinit var aviso: TextView
    private lateinit var erro: TextView
    private lateinit var carregar: ProgressBar
    private lateinit var adapter: JogosAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        aba = savedInstanceState?.getString("aba") ?: "promocoes"

        abaPromocoes = view.findViewById(R.id.aba_promocoes)
        abaRecentes = view.findViewById(R.id.aba_recentes)
        abaBreve = view.findViewById(R.id.aba_breve)
        aviso = view.findViewById(R.id.aviso)
        erro = view.findViewById(R.id.erro)
        carregar = view.findViewById(R.id.carregar)

        adapter = JogosAdapter(requireActivity())
        val lista = view.findViewById<RecyclerView>(R.id.lista)
        lista.layoutManager = LinearLayoutManager(requireContext())
        lista.adapter = adapter

        abaPromocoes.setOnClickListener { mudarAba("promocoes") }
        abaRecentes.setOnClickListener { mudarAba("recentes") }
        abaBreve.setOnClickListener { mudarAba("breve") }

        carregarJogos()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("aba", aba)
    }

    private fun mudarAba(nova: String) {
        aba = nova
        carregarJogos()
    }

    private fun carregarJogos() {
        marcarAba(abaPromocoes, aba == "promocoes")
        marcarAba(abaRecentes, aba == "recentes")
        marcarAba(abaBreve, aba == "breve")
        adapter.limpar()
        aviso.text = ""
        erro.visibility = View.GONE
        carregar.visibility = View.VISIBLE

        pedido++
        val estePedido = pedido
        val abaPedida = aba
        val contexto = requireContext().applicationContext

        Thread {
            if (abaPedida == "promocoes") {
                // promoções das lojas oficiais (steam, humble, gog e epic), já vêm ordenadas pelas melhores
                val texto = Api.cheapShark("deals?storeID=1,7,13,25&onSale=1&pageSize=40")
                activity?.runOnUiThread {
                    if (isAdded && estePedido == pedido) {
                        mostrarPromocoes(texto)
                    }
                }
            } else {
                val resposta = Api.pedir(contexto, "lancamentos.php", mapOf("tipo" to abaPedida))
                activity?.runOnUiThread {
                    if (isAdded && estePedido == pedido) {
                        mostrarLancamentos(resposta)
                    }
                }
            }
        }.start()
    }

    private fun mostrarPromocoes(texto: String) {
        carregar.visibility = View.GONE

        val promocoes: JSONArray
        try {
            promocoes = JSONArray(texto)
        } catch (e: Exception) {
            mostrarErro(getString(R.string.sem_cheapshark))
            return
        }

        val jogos = ArrayList<JSONObject>()
        val vistos = HashSet<String>()
        for (i in 0 until promocoes.length()) {
            val promocao = promocoes.getJSONObject(i)

            // o mesmo jogo pode estar em promoção em várias lojas, fica só a primeira
            if (!vistos.add(promocao.getString("gameID"))) {
                continue
            }

            val steam = texto(promocao, "steamAppID")
            val jogo = JSONObject()
            jogo.put("nome", promocao.getString("title"))
            // a imagem da steam é maior que a da cheapshark, mas nos bundles não existe e fica a da cheapshark
            jogo.put("imagem", if (steam != null) "https://cdn.akamai.steamstatic.com/steam/apps/$steam/header.jpg" else promocao.getString("thumb"))
            jogo.put("imagem2", promocao.getString("thumb"))
            jogo.put("detalhe", getString(R.string.desconto, promocao.getDouble("savings").roundToInt()))
            jogo.put("preco", getString(R.string.preco_promo, promocao.getString("salePrice"), promocao.getString("normalPrice")))
            jogo.put("gameID", promocao.getString("gameID"))
            jogo.put("steam", steam ?: "")
            jogos.add(jogo)
        }

        aviso.text = if (jogos.isEmpty()) getString(R.string.sem_jogos) else getString(R.string.aviso_promocoes)
        adapter.juntar(jogos)
    }

    private fun mostrarLancamentos(resposta: JSONObject) {
        carregar.visibility = View.GONE

        if (resposta.has("erro")) {
            mostrarErro(resposta.getString("erro"))
            return
        }

        val lancamentos = resposta.getJSONArray("jogos")
        val jogos = ArrayList<JSONObject>()
        for (i in 0 until lancamentos.length()) {
            val lancamento = lancamentos.getJSONObject(i)
            val data = texto(lancamento, "released")

            val jogo = JSONObject()
            jogo.put("nome", lancamento.getString("name"))
            jogo.put("imagem", texto(lancamento, "background_image"))
            jogo.put("detalhe", if (data != null) dataJogo(data) else getString(R.string.sem_data))
            // o preço só aparece ao abrir o jogo
            jogo.put("preco", "")
            jogo.put("gameID", "")
            jogo.put("steam", if (lancamento.isNull("steam")) "" else lancamento.getInt("steam").toString())
            jogos.add(jogo)
        }

        // a data vem como 20/11/2026 às 10:00, fica só o dia
        val atualizado = texto(resposta, "atualizado")
        aviso.text = if (jogos.isEmpty() || atualizado == null) {
            getString(R.string.sem_jogos)
        } else {
            getString(R.string.aviso_lancamentos, atualizado.substring(0, 10))
        }
        adapter.juntar(jogos)
    }

    private fun mostrarErro(mensagem: String) {
        erro.text = mensagem
        erro.visibility = View.VISIBLE
    }
}
