package pt.ua.imgamer

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.json.JSONArray
import org.json.JSONObject

// aba Perfil, só para ver. tbm é usado no perfil dos outros jogadores (PerfilActivity)
class PerfilFragment : Fragment(R.layout.fragment_perfil) {

    private lateinit var carregar: ProgressBar
    private lateinit var erro: TextView
    private lateinit var conteudo: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        carregar = view.findViewById(R.id.carregar)
        erro = view.findViewById(R.id.erro)
        conteudo = view.findViewById(R.id.conteudo)

        val contexto = requireContext().applicationContext
        val id = arguments?.getInt("id") ?: 0
        val parametros = if (id > 0) mapOf("u" to id.toString()) else mapOf()

        Thread {
            // sem ?u= o site devolve o perfil de quem tem o token
            val resposta = Api.pedir(contexto, "perfil.php", parametros)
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
            erro.text = resposta.getString("erro")
            erro.visibility = View.VISIBLE
            return
        }

        val view = requireView()
        conteudo.visibility = View.VISIBLE

        Imagens.mostrar(requireActivity(), texto(resposta, "capa"), view.findViewById<ImageView>(R.id.capa))
        Imagens.mostrar(requireActivity(), texto(resposta, "foto"), view.findViewById<ImageView>(R.id.foto))
        view.findViewById<TextView>(R.id.nome).text = resposta.getString("nome")
        view.findViewById<TextView>(R.id.membro).text = getString(R.string.membro_desde, resposta.getString("membro_desde"))

        val plataforma = texto(resposta, "plataforma_preferida")
        val favorito = texto(resposta, "jogo_favorito")
        val discord = texto(resposta, "discord")
        val extra = ArrayList<String>()
        if (plataforma != null) {
            extra.add(getString(R.string.joga_mais_em, plataforma))
        }
        if (favorito != null) {
            extra.add(getString(R.string.jogo_favorito, favorito))
        }
        if (discord != null) {
            extra.add(getString(R.string.discord, discord))
        }
        mostrarOuEsconder(view.findViewById(R.id.extra), extra.joinToString("\n"))
        mostrarOuEsconder(view.findViewById(R.id.bio), texto(resposta, "bio"))

        val jogos = resposta.getInt("jogos")
        val conquistas = resposta.getInt("conquistas")
        view.findViewById<TextView>(R.id.num_jogos).text = resources.getQuantityString(R.plurals.caixa_jogos, jogos, jogos)
        view.findViewById<TextView>(R.id.num_horas).text = getString(R.string.caixa_horas, resposta.getString("horas"))
        view.findViewById<TextView>(R.id.num_conquistas).text = resources.getQuantityString(R.plurals.caixa_conquistas, conquistas, conquistas)
        // os outros jogadores podem esconder o valor
        view.findViewById<TextView>(R.id.num_valor).text = getString(R.string.caixa_valor, texto(resposta, "valor") ?: "-")

        mostrarContas(resposta.getJSONArray("contas"))
        mostrarMaisJogados(resposta.getJSONArray("mais_jogados"))
        mostrarEquipas(resposta.getJSONArray("equipas"))
    }

    private fun mostrarContas(contas: JSONArray) {
        val lista = requireView().findViewById<LinearLayout>(R.id.contas)
        lista.removeAllViews()

        for (i in 0 until contas.length()) {
            val conta = contas.getJSONObject(i)
            val linha = LayoutInflater.from(requireContext()).inflate(R.layout.item_linha, lista, false)
            linha.findViewById<TextView>(R.id.titulo).text = conta.getString("plataforma") + " · " + conta.getString("nome")

            val jogos = conta.getInt("jogos")
            var detalhe = resources.getQuantityString(R.plurals.jogos_conta, jogos, jogos)
            val horas = texto(conta, "horas")
            if (horas != null) {
                detalhe += " · $horas"
            }
            linha.findViewById<TextView>(R.id.detalhe).text = detalhe
            lista.addView(linha)
        }

        esconderSeVazio(R.id.titulo_contas, lista, contas.length())
    }

    private fun mostrarMaisJogados(jogos: JSONArray) {
        val lista = requireView().findViewById<LinearLayout>(R.id.mais_jogados)
        lista.removeAllViews()

        for (i in 0 until jogos.length()) {
            val jogo = jogos.getJSONObject(i)
            val linha = LayoutInflater.from(requireContext()).inflate(R.layout.item_jogo, lista, false)
            linha.findViewById<TextView>(R.id.nome).text = jogo.getString("nome")
            linha.findViewById<TextView>(R.id.detalhe).text = jogo.getString("horas")
            linha.findViewById<TextView>(R.id.preco).visibility = View.GONE
            Imagens.mostrar(requireActivity(), texto(jogo, "imagem"), linha.findViewById<ImageView>(R.id.imagem))
            lista.addView(linha)
        }

        esconderSeVazio(R.id.titulo_mais_jogados, lista, jogos.length())
    }

    private fun mostrarEquipas(equipas: JSONArray) {
        val lista = requireView().findViewById<LinearLayout>(R.id.equipas)
        lista.removeAllViews()

        for (i in 0 until equipas.length()) {
            val anuncio = equipas.getJSONObject(i)
            val linha = LayoutInflater.from(requireContext()).inflate(R.layout.item_linha, lista, false)
            linha.findViewById<TextView>(R.id.titulo).text = anuncio.getString("jogo")
            linha.findViewById<TextView>(R.id.detalhe).text = getString(R.string.dono_estado, anuncio.getString("dono"), estadoAnuncio(requireContext(), anuncio))

            val id = anuncio.getInt("id")
            linha.setOnClickListener {
                val intent = Intent(requireContext(), AnuncioActivity::class.java)
                intent.putExtra("id", id)
                startActivity(intent)
            }
            lista.addView(linha)
        }

        esconderSeVazio(R.id.titulo_equipas, lista, equipas.length())
    }

    // as secções vazias ficam escondidas, com o título
    private fun esconderSeVazio(titulo: Int, lista: LinearLayout, quantos: Int) {
        val visivel = if (quantos > 0) View.VISIBLE else View.GONE
        requireView().findViewById<TextView>(titulo).visibility = visivel
        lista.visibility = visivel
    }
}
