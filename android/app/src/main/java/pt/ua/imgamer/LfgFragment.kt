package pt.ua.imgamer

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

// aba LFG com os anúncios de todos e os meus
class LfgFragment : Fragment(R.layout.fragment_lfg) {

    private var aba = "proximos"
    private var pagina = 1
    // conta os pedidos pq se mudar de filtro a meio a resposta antiga é ignorada
    private var pedido = 0

    private lateinit var abaAnuncios: TextView
    private lateinit var abaMeus: TextView
    private lateinit var pesquisa: EditText
    private lateinit var soVagas: CheckBox
    private lateinit var total: TextView
    private lateinit var erro: TextView
    private lateinit var carregar: ProgressBar
    private lateinit var mais: Button
    private lateinit var adapter: AnunciosAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // ao rodar o ecrã fica na mesma aba
        aba = savedInstanceState?.getString("aba") ?: "proximos"

        abaAnuncios = view.findViewById(R.id.aba_anuncios)
        abaMeus = view.findViewById(R.id.aba_meus)
        pesquisa = view.findViewById(R.id.pesquisa)
        soVagas = view.findViewById(R.id.so_vagas)
        total = view.findViewById(R.id.total)
        erro = view.findViewById(R.id.erro)
        carregar = view.findViewById(R.id.carregar)
        mais = view.findViewById(R.id.mais)

        adapter = AnunciosAdapter(requireActivity())
        val lista = view.findViewById<RecyclerView>(R.id.lista)
        lista.layoutManager = LinearLayoutManager(requireContext())
        lista.adapter = adapter

        abaAnuncios.setOnClickListener {
            aba = "proximos"
            carregarAnuncios(true)
        }
        abaMeus.setOnClickListener {
            aba = "meus"
            carregarAnuncios(true)
        }
        view.findViewById<Button>(R.id.procurar).setOnClickListener { carregarAnuncios(true) }
        // o botão de pesquisa do teclado tbm procura
        pesquisa.setOnEditorActionListener { _, _, _ ->
            carregarAnuncios(true)
            true
        }
        soVagas.setOnCheckedChangeListener { _, _ -> carregarAnuncios(true) }
        mais.setOnClickListener {
            pagina++
            carregarAnuncios(false)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("aba", aba)
    }

    // carrega ao abrir e ao voltar de um anúncio (pode ter entrado ou saído da equipa)
    override fun onResume() {
        super.onResume()
        carregarAnuncios(true)
    }

    // do zero quando muda o filtro, senão é a página seguinte que vai para o fim
    private fun carregarAnuncios(doZero: Boolean) {
        if (doZero) {
            pagina = 1
            adapter.limpar()
            total.text = ""
        }

        marcarAba(abaAnuncios, aba == "proximos")
        marcarAba(abaMeus, aba == "meus")
        erro.visibility = View.GONE
        mais.visibility = View.GONE
        carregar.visibility = View.VISIBLE

        val parametros = mapOf(
            "aba" to aba,
            "jogo" to pesquisa.text.toString().trim(),
            "vagas" to if (soVagas.isChecked) "1" else "0",
            "pagina" to pagina.toString()
        )

        pedido++
        val estePedido = pedido
        val contexto = requireContext().applicationContext

        Thread {
            val resposta = Api.pedir(contexto, "lfg.php", parametros)
            activity?.runOnUiThread {
                if (isAdded && estePedido == pedido) {
                    mostrar(resposta)
                }
            }
        }.start()
    }

    private fun mostrar(resposta: JSONObject) {
        carregar.visibility = View.GONE

        if (semSessao(requireActivity(), resposta)) {
            return
        }

        if (resposta.has("erro")) {
            erro.text = resposta.getString("erro")
            erro.visibility = View.VISIBLE
            return
        }

        val quantos = resposta.getInt("total")
        total.text = if (quantos == 0) {
            getString(R.string.sem_anuncios)
        } else {
            resources.getQuantityString(R.plurals.total_anuncios, quantos, quantos)
        }

        val json = resposta.getJSONArray("anuncios")
        val anuncios = ArrayList<JSONObject>()
        for (i in 0 until json.length()) {
            anuncios.add(json.getJSONObject(i))
        }
        adapter.juntar(anuncios)

        if (pagina < resposta.getInt("paginas")) {
            mais.visibility = View.VISIBLE
        }
    }
}
