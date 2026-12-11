package com.ouyangxinwei.unitconverter.data.units

import com.ouyangxinwei.unitconverter.domain.model.UnitCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitCatalogTest {
    @Test fun unitIdsAreUnique() {
        assertEquals(UnitCatalog.all.size, UnitCatalog.all.map { it.id }.toSet().size)
    }
    @Test fun everyCategoryHasItsBaseUnit() {
        UnitCategory.entries.forEach { category ->
            val base = UnitCatalog.findById(category.baseUnitId)
            assertNotNull(base)
            assertEquals(category, base?.category)
        }
    }
    @Test fun catalogContainsTwentyThreeUnits() {
        assertEquals(23, UnitCatalog.all.size)
        UnitCategory.entries.forEach { assertTrue(UnitCatalog.forCategory(it).isNotEmpty()) }
    }
}
