package pt.ua.imgamer

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject

// adapter das listas de jogos das novidades (promoções e lançamentos)
// cada jogo já vem com nome, imagem, imagem2 (se a primeira falhar), detalhe, preco, gameID e steam
class JogosAdapter(private val activity: Activity) : RecyclerView.Adapter<JogosAdapter.Linha>() {

    private val jogos = ArrayList<JSONObject>()

    class Linha(view: View) : RecyclerView.ViewHolder(view) {
        val imagem: ImageView = view.findViewById(R.id.imagem)
        val nome: TextView = view.findViewById(R.id.nome)
        val detalhe: TextView = view.findViewById(R.id.detalhe)
        val preco: TextView = view.findViewById(R.id.preco)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Linha {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_jogo, parent, false)
        return Linha(view)
    }

    override fun onBindViewHolder(linha: Linha, posicao: Int) {
        val jogo = jogos[posicao]

        Imagens.mostrar(activity, texto(jogo, "imagem"), linha.imagem, texto(jogo, "imagem2"))
        linha.nome.text = jogo.getString("nome")
        linha.detalhe.text = jogo.getString("detalhe")
        mostrarOuEsconder(linha.preco, jogo.getString("preco"))

        // abre os preços do jogo nas lojas
        linha.itemView.setOnClickListener {
            val intent = Intent(activity, JogoActivity::class.java)
            intent.putExtra("nome", jogo.getString("nome"))
            intent.putExtra("imagem", texto(jogo, "imagem"))
            intent.putExtra("imagem2", texto(jogo, "imagem2"))
            intent.putExtra("gameID", jogo.getString("gameID"))
            intent.putExtra("steam", jogo.getString("steam"))
            activity.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return jogos.size
    }

    fun limpar() {
        val quantos = jogos.size
        jogos.clear()
        notifyItemRangeRemoved(0, quantos)
    }

    fun juntar(novos: List<JSONObject>) {
        val inicio = jogos.size
        jogos.addAll(novos)
        notifyItemRangeInserted(inicio, novos.size)
    }
}
