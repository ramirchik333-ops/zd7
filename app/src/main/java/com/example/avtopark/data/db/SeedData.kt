package com.example.avtopark.data.db

/**
 * Готовая и заполненная база автопарка (требование варианта 5:
 * «Создайте и заполните готовую базу и подключите её в проекте через ROOM»).
 *
 * Маршруты — реальные городские маршруты Екатеринбурга с координатами,
 * по которым строится фотография участка маршрута на Яндекс.Картах.
 */
object SeedData {

    val buses = listOf(
        BusEntity(id = 1, boardNumber = "АВ 104", model = "ЛиАЗ-5292.67", year = 2018, mileageKm = 412_000, capacity = 108, state = "В работе"),
        BusEntity(id = 2, boardNumber = "АВ 217", model = "MAN Lion's City", year = 2021, mileageKm = 188_500, capacity = 96, state = "В работе"),
        BusEntity(id = 3, boardNumber = "АВ 305", model = "ПАЗ-320435", year = 2015, mileageKm = 689_000, capacity = 64, state = "На ремонте"),
        BusEntity(id = 4, boardNumber = "АВ 412", model = "Volgabus-5270", year = 2022, mileageKm = 96_400, capacity = 105, state = "В работе"),
        BusEntity(id = 5, boardNumber = "АВ 508", model = "НефАЗ-5299", year = 2012, mileageKm = 945_000, capacity = 100, state = "Списан"),
        BusEntity(id = 6, boardNumber = "АВ 603", model = "ГАЗель Next", year = 2023, mileageKm = 41_200, capacity = 22, state = "В работе")
    )

    val routes = listOf(
        RouteEntity(
            id = 1, number = "37", name = "Вокзал — Академический",
            description = "Магистральный маршрут через центр города: железнодорожный вокзал, площадь 1905 года, район Академический.",
            lengthKm = 18.4, stopsCount = 27,
            lat = 56.858_800, lon = 60.595_800, endLat = 56.790_100, endLon = 60.545_100, intervalMin = 7
        ),
        RouteEntity(
            id = 2, number = "14", name = "Уралмаш — Ботанический",
            description = "Соединяет север города с Ботаническим микрорайоном, проходит по улице Малышева.",
            lengthKm = 14.2, stopsCount = 21,
            lat = 56.892_100, lon = 60.608_700, endLat = 56.795_200, endLon = 60.634_300, intervalMin = 9
        ),
        RouteEntity(
            id = 3, number = "61", name = "ВИЗ — Компрессорный",
            description = "Маршрут для работников промышленной зоны: ВИЗ, Эльмаш, Компрессорный.",
            lengthKm = 16.7, stopsCount = 24,
            lat = 56.843_300, lon = 60.554_500, endLat = 56.887_600, endLon = 60.687_300, intervalMin = 12
        ),
        RouteEntity(
            id = 4, number = "9", name = "Шарташ — Юго-Запад",
            description = "Диаметральный маршрут через центр: озеро Шарташ, ЖК «Цветной бульвар», Юго-Западный район.",
            lengthKm = 19.8, stopsCount = 30,
            lat = 56.842_900, lon = 60.679_600, endLat = 56.813_500, endLon = 60.549_200, intervalMin = 8
        ),
        RouteEntity(
            id = 5, number = "24", name = "Аэропорт — Цирк",
            description = "Аэроэкспресс-маршрут: аэропорт Кольцово, площадь 1905 года, Екатеринбургский цирк.",
            lengthKm = 22.3, stopsCount = 12,
            lat = 56.743_100, lon = 60.802_700, endLat = 56.836_100, endLon = 60.608_300, intervalMin = 15
        )
    )

    val drivers = listOf(
        DriverEntity(id = 1, fullName = "Кощеев Павел Сергеевич", phone = "+7 (912) 340-18-02", license = "66 АК 104287", experienceYears = 12, salary = 68_000, busId = 1, bonusPercent = 15),
        DriverEntity(id = 2, fullName = "Мельников Андрей Викторович", phone = "+7 (912) 771-45-19", license = "66 АК 227104", experienceYears = 8, salary = 61_000, busId = 1, bonusPercent = 15),
        DriverEntity(id = 3, fullName = "Сафин Ринат Маратович", phone = "+7 (922) 118-63-77", license = "66 АК 330591", experienceYears = 17, salary = 74_500, busId = 2, bonusPercent = 20),
        DriverEntity(id = 4, fullName = "Воронина Ольга Ивановна", phone = "+7 (912) 204-88-31", license = "66 АК 412093", experienceYears = 5, salary = 58_000, busId = 4, bonusPercent = 10),
        DriverEntity(id = 5, fullName = "Ткачук Сергей Петрович", phone = "+7 (950) 664-27-40", license = "66 АК 508812", experienceYears = 21, salary = 79_000, busId = 4, bonusPercent = 20),
        DriverEntity(id = 6, fullName = "Ибрагимов Тимур Ринатович", phone = "+7 (912) 903-56-12", license = "66 АК 603344", experienceYears = 3, salary = 52_000, busId = 6, bonusPercent = 10)
    )

    /** Какие водители знают какие маршруты (многие ко многим). */
    val links = listOf(
        DriverRouteEntity(1, 1), DriverRouteEntity(1, 4), DriverRouteEntity(1, 2),
        DriverRouteEntity(2, 1), DriverRouteEntity(2, 3),
        DriverRouteEntity(3, 2), DriverRouteEntity(3, 5),
        DriverRouteEntity(4, 3), DriverRouteEntity(4, 4),
        DriverRouteEntity(5, 4), DriverRouteEntity(5, 5), DriverRouteEntity(5, 1),
        DriverRouteEntity(6, 3), DriverRouteEntity(6, 2)
    )

    /** Заполняет базу, если она пуста. */
    suspend fun fillIfEmpty(db: AvtoparkDatabase) {
        val dao = db.seedDao()
        if (dao.busCount() == 0) dao.upsertBuses(buses)
        if (dao.routeCount() == 0) dao.upsertRoutes(routes)
        if (dao.driverCount() == 0) {
            dao.upsertDrivers(drivers)
            dao.upsertLinks(links)
        }
    }
}
