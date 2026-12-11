package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MockShipmentRepository
import com.example.model.ShipmentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ZipitDelivery", appName)
    }

    @Test
    fun `advance shipment status updates repository state`() {
        val targetId = "shp-004"
        MockShipmentRepository.advanceShipmentStatus(
            shipmentId = targetId,
            targetStatus = ShipmentStatus.IN_TRANSIT,
        )
        val updated = MockShipmentRepository.getShipmentById(targetId)
        assertEquals(ShipmentStatus.IN_TRANSIT, updated?.status)
        assertTrue(updated?.timeline?.lastOrNull()?.isCurrent == true)
    }
}
