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

// adapter da lista de anúncios
class AnunciosAdapter(private val activity: Activity) : RecyclerView.Adapter<AnunciosAdapter.Cartao>() {

    private val anuncios = ArrayList<JSONObject>()

    // views de cada cartão, a RecyclerView reutiliza os cartões ent guardam-se aqui
    class Cartao(view: View) : RecyclerView.ViewHolder(view) {
        val imagem: ImageView = view.findViewById(R.id.imagem)
        val jogo: TextView = view.findViewById(R.id.jogo)
        val detalhe: TextView = view.findViewById(R.id.detalhe)
        val noAr: TextView = view.findViewById(R.id.no_ar)
        val estado: TextView = view.findViewById(R.id.estado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Cartao {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_anuncio, parent, false)
        return Cartao(view)
    }

    override fun onBindViewHolder(cartao: Cartao, posicao: Int) {
        val anuncio = anuncios[posicao]

        Imagens.mostrar(activity, texto(anuncio, "imagem"), cartao.imagem)
        cartao.jogo.text = anuncio.getString("jogo")
        cartao.detalhe.text = activity.getString(R.string.plataforma_dono, plataformaAnuncio(activity, anuncio), anuncio.getString("dono"))
        cartao.noAr.text = activity.getString(R.string.no_ar_ate, dataAnuncio(anuncio))
        cartao.estado.text = estadoAnuncio(activity, anuncio)

        // os que já saíram do ar ficam mais apagados como no site
        cartao.itemView.alpha = if (anuncio.getBoolean("saiu_do_ar")) 0.55f else 1f

        cartao.itemView.setOnClickListener {
            val intent = Intent(activity, AnuncioActivity::class.java)
            intent.putExtra("id", anuncio.getInt("id"))
            activity.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return anuncios.size
    }

    fun limpar() {
        val quantos = anuncios.size
        anuncios.clear()
        notifyItemRangeRemoved(0, quantos)
    }

    // os da página seguinte vão para o fim
    fun juntar(novos: List<JSONObject>) {
        val inicio = anuncios.size
        anuncios.addAll(novos)
        notifyItemRangeInserted(inicio, novos.size)
    }
}
