package com.example.avtopark.carousel

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.helper.widget.Carousel
import androidx.lifecycle.lifecycleScope
import com.example.avtopark.R
import com.example.avtopark.data.AuthStore
import com.example.avtopark.data.AvtoparkRepository
import com.example.avtopark.data.db.RouteEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Экран «Карусель маршрутов» на Carousel with MotionLayout — второй вид навигации.
 *
 * Карточки маршрутов листаются свайпом или кнопками. Каждая карточка —
 * отдельный фрагмент [RouteCarouselFragment]; фотографии маршрутов
 * загружаются библиотекой Picasso.
 */
class CarouselActivity : AppCompatActivity() {

    private lateinit var carousel: Carousel
    private lateinit var counter: TextView
    private lateinit var repository: AvtoparkRepository

    private var routes: List<RouteEntity> = emptyList()
    private var driversByRoute: Map<Long, Int> = emptyMap()
    private val apiKey: String by lazy { AuthStore(this).apiKey() }

    /** Три фрагмента карточек, которые переиспользуются каруселью. */
    private val fragments = mutableListOf<RouteCarouselFragment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_carousel)
        repository = AvtoparkRepository(this)

        carousel = findViewById(R.id.carousel)
        counter = findViewById(R.id.counter)

        findViewById<View>(R.id.buttonNext).setOnClickListener { move(1) }
        findViewById<View>(R.id.buttonPrevious).setOnClickListener { move(-1) }

        lifecycleScope.launch {
            repository.seedIfEmpty()
            routes = repository.routes().first()
            driversByRoute = buildMap {
                repository.driversWithBus().first().forEach { item ->
                    item.routes.forEach { route -> put(route.id, (get(route.id) ?: 0) + 1) }
                }
            }
            setupCarousel()
        }
    }

    /** Переход к следующей или предыдущей карточке по кругу. */
    private fun move(direction: Int) {
        if (routes.isEmpty()) return
        val next = (carousel.currentIndex + direction + routes.size) % routes.size
        carousel.transitionToIndex(next, 0)
    }

    private fun setupCarousel() {
        val containerIds = intArrayOf(R.id.carouselItem1, R.id.carouselItem2, R.id.carouselItem3)
        containerIds.forEach { containerId ->
            val fragment = RouteCarouselFragment()
            supportFragmentManager.beginTransaction()
                .replace(containerId, fragment)
                .commitNow()
            fragments.add(fragment)
        }

        carousel.setAdapter(object : Carousel.Adapter {
            override fun count(): Int = routes.size

            override fun populate(view: View, index: Int) {
                val route = routes.getOrNull(index) ?: return
                fragments.getOrNull(index)
                    ?.bind(route, driversByRoute[route.id] ?: 0, apiKey)
            }

            override fun onNewItem(index: Int) {
                counter.text = "${index + 1} / ${routes.size}"
            }
        })
        carousel.setInfinite(true)
        carousel.refresh()
        counter.text = if (routes.isEmpty()) "0 / 0" else "1 / ${routes.size}"
    }
}
