package com.example

import com.example.data.local.GuelmaCatalog
import com.example.data.local.SavedRouteDao
import com.example.data.local.SavedRouteEntity
import com.example.data.repository.RoutingRepository
import com.example.model.AppLanguage
import com.example.model.TravelMode
import com.example.model.stringsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeSavedRouteDao : SavedRouteDao {
    private val items = MutableStateFlow<List<SavedRouteEntity>>(emptyList())

    override fun observeAllRoutes(): Flow<List<SavedRouteEntity>> = items

    override suspend fun getRouteForDestination(
        destinationId: String,
        travelMode: String
    ): SavedRouteEntity? {
        return items.value.firstOrNull {
            it.destinationId == destinationId && it.travelMode == travelMode
        }
    }

    override suspend fun upsertRoute(route: SavedRouteEntity) {
        val current = items.value.filterNot { it.id == route.id }
        items.value = current + route
    }

    override suspend fun deleteRouteById(id: String) {
        items.value = items.value.filterNot { it.id == id }
    }
}

class RoutingRepositoryTest {

    @Test
    fun guelmaCatalog_containsKeyThermalAndMountainSites() {
        val ids = GuelmaCatalog.places.map { it.id }.toSet()
        assertTrue(ids.contains("hammam_debagh"))
        assertTrue(ids.contains("hammam_nbail"))
        assertTrue(ids.contains("jebel_maouna"))
        assertTrue(ids.contains("gare_routiere_guelma"))
    }

    @Test
    fun guelmaCatalog_containsAllSixInterWilayaCorridors() {
        val codes = GuelmaCatalog.corridors.map { it.wilayaCode }.toSet()
        assertEquals(setOf("23", "25", "21", "41", "16", "31"), codes)
    }

    @Test
    fun offlineRouting_computesJebelMaounaWithMountainAlert() = runTest {
        val dao = FakeSavedRouteDao()
        val repo = RoutingRepository(dao)
        val maouna = GuelmaCatalog.places.first { it.id == "jebel_maouna" }

        val route = repo.computeRouteToPlace(
            origin = GuelmaCatalog.GUELMA_CENTER,
            place = maouna,
            travelMode = TravelMode.DRIVING,
            offlineOnly = true
        )

        assertTrue(route.isFromOfflineCache)
        assertTrue(route.distanceKm > 5.0)
        assertTrue(route.alerts.isNotEmpty())

        repo.saveRouteOffline(route)
        val saved = repo.savedRoutes.first()
        assertEquals(1, saved.size)
        assertEquals("jebel_maouna", saved.first().destinationId)
    }

    @Test
    fun localization_supportsArabicDarjaAndFrench() {
        val ar = stringsFor(AppLanguage.AR)
        val dz = stringsFor(AppLanguage.DZ)
        val fr = stringsFor(AppLanguage.FR)

        assertTrue(ar.appTitle.isNotBlank())
        assertTrue(dz.mountainAlertsTitle.contains("فيراجات"))
        assertEquals("Carte", fr.tabMap)
    }
}
