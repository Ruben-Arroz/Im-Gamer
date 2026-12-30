package pt.ua.imgamer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.json.JSONArray
import org.json.JSONObject

// aba Pesquisa, procura jogadores e jogos
class PesquisaFragment : Fragment(R.layout.fragment_pesquisa) {

    private lateinit var campo: EditText
    private lateinit var aviso: TextView
    private lateinit var carregar: ProgressBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        campo = view.findViewById(R.id.pesquisa)
        aviso = view.findViewById(R.id.aviso)
        carregar = view.findViewById(R.id.carregar)

        view.findViewById<Button>(R.id.procurar).setOnClickListener { procurar() }
        // o botão de pesquisa do teclado tbm procura
        campo.setOnEditorActionListener { _, _, _ ->
            procurar()
            true
        }
    }

    // ao rodar o ecrã o texto fica mas os resultados não, ent procura outra vez
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        if (campo.text.isNotEmpty()) {
            procurar()
        }
    }

    private fun procurar() {
        aviso.visibility = View.GONE
        carregar.visibility = View.VISIBLE
        val contexto = requireContext().applicationContext
        val parametros = mapOf("q" to campo.text.toString().trim())

        Thread {
            val resposta = Api.pedir(contexto, "pesquisa.php", parametros)
            activity?.runOnUiThread {
                if (isAdded) {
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
            aviso.text = resposta.getString("erro")
            aviso.visibility = View.VISIBLE
            return
        }

        val jogadores = resposta.getJSONArray("jogadores")
        val jogos = resposta.getJSONArray("jogos")
        mostrarJogadores(jogadores)
        mostrarJogos(jogos)

        if (jogadores.length() == 0 && jogos.length() == 0) {
            aviso.text = getString(R.string.nada_encontrado)
            aviso.visibility = View.VISIBLE
        }
    }

    private fun mostrarJogadores(jogadores: JSONArray) {
        val lista = requireView().findViewById<LinearLayout>(R.id.jogadores)
        lista.removeAllViews()

        for (i in 0 until jogadores.length()) {
            val jogador = jogadores.getJSONObject(i)
            val linha = LayoutInflater.from(requireContext()).inflate(R.layout.item_linha, lista, false)
            linha.findViewById<TextView>(R.id.titulo).text = jogador.getString("nome")
            linha.findViewById<TextView>(R.id.detalhe).text = getString(R.string.ver_perfil)
            linha.setOnClickListener {
                val intent = Intent(requireContext(), PerfilActivity::class.java)
                intent.putExtra("id", jogador.getInt("id"))
                startActivity(intent)
            }
            lista.addView(linha)
        }
    }

    private fun mostrarJogos(jogos: JSONArray) {
        val lista = requireView().findViewById<LinearLayout>(R.id.jogos)
        lista.removeAllViews()

        for (i in 0 until jogos.length()) {
            val jogo = jogos.getJSONObject(i)
            val linha = LayoutInflater.from(requireContext()).inflate(R.layout.item_jogo, lista, false)
            linha.findViewById<TextView>(R.id.nome).text = jogo.getString("nome")
            linha.findViewById<TextView>(R.id.detalhe).text = getString(R.string.ver_precos)
            linha.findViewById<TextView>(R.id.preco).visibility = View.GONE
            Imagens.mostrar(requireActivity(), texto(jogo, "imagem"), linha.findViewById<ImageView>(R.id.imagem))
            linha.setOnClickListener {
                val intent = Intent(requireContext(), JogoActivity::class.java)
                intent.putExtra("nome", jogo.getString("nome"))
                intent.putExtra("imagem", texto(jogo, "imagem"))
                startActivity(intent)
            }
            lista.addView(linha)
        }
    }
}
