package pt.ua.imgamer

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.View
import android.widget.ImageView
import java.net.URL

// as imagens que já vieram ficam guardadas pq assim não se pedem outra vez
object Imagens {

    private val guardadas = HashMap<String, Bitmap>()

    // se a imagem falhar e houver outra tenta essa (nas promoções a da steam nem sempre existe)
    fun mostrar(activity: Activity, endereco: String?, imagem: ImageView, outra: String? = null) {
        if (endereco == null) {
            imagem.visibility = View.GONE
            return
        }

        imagem.visibility = View.VISIBLE
        val guardada = guardadas[endereco]
        if (guardada != null) {
            imagem.setImageBitmap(guardada)
            return
        }

        Thread {
            try {
                val bitmap = BitmapFactory.decodeStream(URL(endereco).openStream())
                if (bitmap != null) {
                    activity.runOnUiThread {
                        guardadas[endereco] = bitmap
                        imagem.setImageBitmap(bitmap)
                    }
                } else if (outra != null) {
                    activity.runOnUiThread { mostrar(activity, outra, imagem) }
                }
            } catch (e: Exception) {
                // se falhar fica sem imagem ou vai à outra
                if (outra != null) {
                    activity.runOnUiThread { mostrar(activity, outra, imagem) }
                }
            }
        }.start()
    }
}
