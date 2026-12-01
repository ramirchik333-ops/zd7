package com.example.avtopark.carousel

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.avtopark.R
import com.example.avtopark.data.MapPhoto
import com.example.avtopark.data.db.RouteEntity
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

/**
 * Фрагмент — содержимое одной карточки карусели маршрутов.
 *
 * Фотография маршрута загружается библиотекой Picasso, как требует задание:
 * ```
 * Picasso.get()
 *     .load(MapPhoto.cachedFile(context, route, apiKey))
 *     .placeholder(R.drawable.route_placeholder)
 *     .into(imageView)
 * ```
 */
class RouteCarouselFragment : Fragment() {

    private var route: RouteEntity? = null
    private var apiKey: String? = null
    private var driverCount: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.content_route_carousel, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bind(view)
    }

    /** Задаёт данные карточки и сразу обновляет представление. */
    fun bind(route: RouteEntity, driverCount: Int, apiKey: String?) {
        this.route = route
        this.driverCount = driverCount
        this.apiKey = apiKey
        view?.let { bind(it) }
    }

    private fun bind(view: View) {
        val route = route ?: return
        view.findViewById<TextView>(R.id.routeNumber).text = "№ ${route.number}"
        view.findViewById<TextView>(R.id.routeName).text = route.name
        view.findViewById<TextView>(R.id.routeDescription).text = route.description
        view.findViewById<TextView>(R.id.routeStats).text =
            "${route.lengthKm} км · ${route.stopsCount} остановок"
        view.findViewById<TextView>(R.id.routeInterval).text = "интервал ${route.intervalMin} мин"
        view.findViewById<TextView>(R.id.routeDrivers).text =
            "За маршрутом закреплено водителей: $driverCount"

        loadMap(view.findViewById(R.id.routeMap), route)
    }

    /**
     * Готовит файл фотографии маршрута (Static API Яндекс.Карт)
     * и загружает его через Picasso.
     */
    private fun loadMap(image: ImageView, route: RouteEntity) {
        image.setImageResource(R.drawable.route_placeholder)
        viewLifecycleOwner.lifecycleScope.launch {
            val file = MapPhoto.cachedFile(requireContext(), route, apiKey)
            if (file != null) {
                Picasso.get()
                    .load(file)
                    .placeholder(R.drawable.route_placeholder)
                    .error(R.drawable.route_placeholder)
                    .fit()
                    .centerCrop()
                    .into(image)
            } else {
                Picasso.get()
                    .load(MapPhoto.urlWithoutKey(route))
                    .placeholder(R.drawable.route_placeholder)
                    .error(R.drawable.route_placeholder)
                    .fit()
                    .centerCrop()
                    .into(image)
            }
        }
    }
}
