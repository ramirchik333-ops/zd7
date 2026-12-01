package com.example.avtopark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.avtopark.ui.AvtoparkAppRoot

/**
 * Единственная активность приложения: экран авторизации и основная часть
 * на Jetpack Compose. Карусель маршрутов открывается отдельной активностью
 * [com.example.avtopark.carousel.CarouselActivity] — это второй вид навигации.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AvtoparkAppRoot()
        }
    }
}
