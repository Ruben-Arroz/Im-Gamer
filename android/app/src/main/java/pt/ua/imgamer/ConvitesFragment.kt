package pt.ua.imgamer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import org.json.JSONObject

// aba Convites, os recebidos (aceitar e recusar), os avisos e os enviados
class ConvitesFragment : Fragment(R.layout.fragment_convites) {

    private lateinit var carregar: ProgressBar
    private lateinit var erro: TextView
    private lateinit var recebidos: LinearLayout
    private lateinit var avisos: LinearLayout
    private lateinit var enviados: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        carregar = view.findViewById(R.id.carregar)
        erro = view.findViewById(R.id.erro)
        recebidos = view.findViewById(R.id.recebidos)
        avisos = view.findViewById(R.id.avisos)
        enviados = view.findViewById(R.id.enviados)

        pedir(mapOf(), false)
    }

    // com post responde a um convite, o site devolve sempre a lista atualizada
    private fun pedir(parametros: Map<String, String>, post: Boolean) {
        carregar.visibility = View.VISIBLE
        erro.visibility = View.GONE
        val contexto = requireContext().applicationContext

        Thread {
            val resposta = Api.pedir(contexto, "convites.php", parametros, post)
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

        mostrarRecebidos(resposta)
        mostrarAvisos(resposta)
        mostrarEnviados(resposta)
    }

    private fun mostrarRecebidos(resposta: JSONObject) {
        recebidos.removeAllViews()
        val lista = resposta.getJSONArray("recebidos")

        for (i in 0 until lista.length()) {
            val convite = lista.getJSONObject(i)
            val item = LayoutInflater.from(requireContext()).inflate(R.layout.item_convite, recebidos, false)

            item.findViewById<TextView>(R.id.de).text = convite.getString("de")

            val nomeJogo = texto(convite, "jogo")
            item.findViewById<TextView>(R.id.jogo).text = if (nomeJogo != null) {
                getString(R.string.para_jogar_jogo, nomeJogo)
            } else {
                getString(R.string.para_jogar)
            }

            mostrarOuEsconder(item.findViewById(R.id.mensagem), texto(convite, "mensagem"))
            val discord = texto(convite, "discord")
            mostrarOuEsconder(item.findViewById(R.id.discord), if (discord != null) getString(R.string.discord, discord) else null)
            item.findViewById<TextView>(R.id.estado).text = getString(R.string.estado_data, estadoConvite(convite), convite.getString("data"))

            // só os que estão à espera de resposta têm os botões
            if (convite.getBoolean("pendente")) {
                val id = convite.getInt("id").toString()
                item.findViewById<Button>(R.id.aceitar).setOnClickListener {
                    pedir(mapOf("acao" to "aceitar", "convite_id" to id), true)
                }
                item.findViewById<Button>(R.id.recusar).setOnClickListener {
                    pedir(mapOf("acao" to "recusar", "convite_id" to id), true)
                }
            } else {
                item.findViewById<View>(R.id.botoes).visibility = View.GONE
                item.alpha = 0.7f
            }

            recebidos.addView(item)
        }

        requireView().findViewById<TextView>(R.id.sem_recebidos).visibility = if (lista.length() == 0) View.VISIBLE else View.GONE
    }

    private fun mostrarAvisos(resposta: JSONObject) {
        avisos.removeAllViews()
        val lista = resposta.getJSONArray("avisos")

        for (i in 0 until lista.length()) {
            val aviso = lista.getJSONObject(i)
            val linha = LayoutInflater.from(requireContext()).inflate(R.layout.item_linha, avisos, false)
            linha.findViewById<TextView>(R.id.titulo).text = aviso.getString("texto")

            // os avisos por ler têm "Novo" à frente, como no site
            val data = aviso.getString("data")
            linha.findViewById<TextView>(R.id.detalhe).text = if (aviso.getBoolean("novo")) getString(R.string.aviso_novo, data) else data
            avisos.addView(linha)
        }

        requireView().findViewById<TextView>(R.id.sem_avisos).visibility = if (lista.length() == 0) View.VISIBLE else View.GONE
    }

    private fun mostrarEnviados(resposta: JSONObject) {
        enviados.removeAllViews()
        val lista = resposta.getJSONArray("enviados")

        for (i in 0 until lista.length()) {
            val convite = lista.getJSONObject(i)
            val linha = LayoutInflater.from(requireContext()).inflate(R.layout.item_linha, enviados, false)

            val nomeJogo = texto(convite, "jogo")
            linha.findViewById<TextView>(R.id.titulo).text = if (nomeJogo != null) {
                getString(R.string.convite_para_jogo, convite.getString("para"), nomeJogo)
            } else {
                getString(R.string.convite_para, convite.getString("para"))
            }
            linha.findViewById<TextView>(R.id.detalhe).text = getString(R.string.estado_data, estadoConvite(convite), convite.getString("data"))
            enviados.addView(linha)
        }

        requireView().findViewById<TextView>(R.id.sem_enviados).visibility = if (lista.length() == 0) View.VISIBLE else View.GONE
    }

    // o estado é escrito aqui pq tem de ficar na língua do telemóvel
    // se o site ainda não mandar o codigo fica o texto que vem do site
    private fun estadoConvite(convite: JSONObject): String {
        return when (texto(convite, "codigo")) {
            "pendente" -> getString(R.string.estado_pendente)
            "aceite" -> getString(R.string.estado_aceite)
            "recusado" -> getString(R.string.estado_recusado)
            else -> convite.getString("estado")
        }
    }
}
