package com.example.avtopark

import com.example.avtopark.data.AuthStore
import com.example.avtopark.data.Payroll
import com.example.avtopark.data.db.BusEntity
import com.example.avtopark.data.db.RouteEntity
import com.example.avtopark.data.db.depreciationPercent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Проверки расчётной логики автопарка: амортизация, премии,
 * валидация данных авторизации и ссылка на карту маршрута.
 */
class AvtoparkLogicTest {

    @Test
    fun depreciationUsesAgeAndMileage() {
        // 8 лет эксплуатации при норме 10 лет — 80 %
        val oldBus = BusEntity(id = 1, boardNumber = "АВ 1", model = "ЛиАЗ", year = 2018, mileageKm = 100_000, capacity = 90, state = "В работе")
        assertEquals(80, oldBus.depreciationPercent(2026))

        // Пробег 950 000 км при норме 1 000 000 км — 95 %, больше, чем по возрасту (4 года = 40 %)
        val wornBus = BusEntity(id = 2, boardNumber = "АВ 2", model = "ПАЗ", year = 2022, mileageKm = 950_000, capacity = 60, state = "Списан")
        assertEquals(95, wornBus.depreciationPercent(2026))

        // Новый автобус почти без износа
        val newBus = BusEntity(id = 3, boardNumber = "АВ 3", model = "ГАЗель", year = 2026, mileageKm = 1_000, capacity = 22, state = "В работе")
        assertEquals(0, newBus.depreciationPercent(2026))
    }

    @Test
    fun depreciationIsCappedAt100() {
        val ancientBus = BusEntity(id = 9, boardNumber = "АВ 9", model = "Икарус", year = 1990, mileageKm = 3_000_000, capacity = 80, state = "Списан")
        assertEquals(100, ancientBus.depreciationPercent(2026))
    }

    @Test
    fun payrollAddsBusBonusAndExperienceBonus() {
        // Оклад 60 000, премия 15 % = 9 000; стаж 12 лет → 2 % × 9 = 18 % = 10 800
        assertEquals(9_000, Payroll.busBonus(60_000, 15))
        assertEquals(10_800, Payroll.experienceBonus(60_000, 12))
        assertEquals(79_800, Payroll.total(60_000, 15, 12))
    }

    @Test
    fun experienceBonusIsCappedAt20Percent() {
        // 30 лет стажа → 54 %, но надбавка ограничена 20 % = 12 000
        assertEquals(12_000, Payroll.experienceBonus(60_000, 30))
        // Стаж меньше 3 лет — надбавки нет
        assertEquals(0, Payroll.experienceBonus(60_000, 2))
    }

    @Test
    fun moneyFormatsWithSpaces() {
        assertEquals("68 000 ₽", Payroll.money(68_000))
        assertEquals("1 000 000 ₽", Payroll.money(1_000_000))
    }

    @Test
    fun loginValidationAcceptsCorrectData() {
        assertTrue(AuthStore.isValidLogin("dispatcher"))
        assertTrue(AuthStore.isValidLogin("driver_2"))
        assertFalse(AuthStore.isValidLogin("ab"))
        assertFalse(AuthStore.isValidLogin("имя-с-кириллицей"))
        assertFalse(AuthStore.isValidLogin("user name"))
    }

    @Test
    fun emailValidationAcceptsCorrectData() {
        assertTrue(AuthStore.isValidEmail("dispatcher@avtopark.ru"))
        assertTrue(AuthStore.isValidEmail("pavel.koshcheev@mail.ru"))
        assertFalse(AuthStore.isValidEmail("dispatcher"))
        assertFalse(AuthStore.isValidEmail("dispatcher@"))
        assertFalse(AuthStore.isValidEmail("@avtopark.ru"))
    }

    @Test
    fun passwordValidationRequiresLettersAndDigits() {
        assertTrue(AuthStore.isValidPassword("Avtopark123"))
        assertFalse(AuthStore.isValidPassword("Avtopark"))
        assertFalse(AuthStore.isValidPassword("12345678"))
        assertFalse(AuthStore.isValidPassword("Av12"))
    }

    @Test
    fun mapUrlContainsRouteCoordinates() {
        val route = RouteEntity(
            id = 1, number = "37", name = "Вокзал — Академический", description = "",
            lengthKm = 18.4, stopsCount = 27,
            lat = 56.8588, lon = 60.5958, endLat = 56.7901, endLon = 60.5451
        )
        val url = com.example.avtopark.data.MapPhoto.url(route, "KEY")
        assertTrue(url.startsWith("https://static-maps.yandex.ru/1.x/"))
        assertTrue(url.contains("apikey=KEY"))
        assertTrue(url.contains("ll="))
        assertTrue(url.contains("pl="))
        assertTrue(url.contains("pt="))

        val urlNoKey = com.example.avtopark.data.MapPhoto.urlWithoutKey(route)
        assertFalse(urlNoKey.contains("apikey"))
        assertTrue(urlNoKey.contains("pt="))
    }
}
