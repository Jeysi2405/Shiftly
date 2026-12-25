package com.example.shiftly.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BankBrandCatalogTest {

    @Test
    fun matchesDedicatedSingleColorBanksAndLocksColorCustomization() {
        val gcash = BankBrandCatalog.match("GCash")
        assertNotNull(gcash)
        assertEquals("gcash", gcash!!.id)
        assertFalse(gcash.allowsColorCustomization)

        val seabank = BankBrandCatalog.match("SeaBank PH")
        val maribank = BankBrandCatalog.match("MariBank")
        assertNotNull(seabank)
        assertNotNull(maribank)
        assertEquals("maribank", seabank!!.id)
        assertEquals(seabank.id, maribank!!.id)
        assertFalse(maribank.allowsColorCustomization)

        val landbank = BankBrandCatalog.match("Land Bank Payroll")
        assertNotNull(landbank)
        assertEquals("landbank", landbank!!.id)
        assertFalse(landbank.allowsColorCustomization)
    }

    @Test
    fun matchesMultiColorBanksAndAllowsCustomization() {
        listOf("Maya", "BDO", "BPI", "UnionBank", "Metrobank", "RCBC", "Security Bank", "Chinabank", "EastWest", "PNB", "GoTyme Bank")
            .forEach { name ->
                val brand = BankBrandCatalog.match(name)
                assertNotNull("Expected match for $name", brand)
                assertTrue("Expected multi-color customization for $name", brand!!.allowsColorCustomization)
                assertTrue("Expected >= 2 variants for $name", brand.colorVariants.size >= 2)
            }
    }

    @Test
    fun specificSubBrandsBeatParentAliases() {
        assertEquals("bdopay", BankBrandCatalog.match("BDO Pay")?.id)
        assertEquals("banko", BankBrandCatalog.match("BPI BanKo")?.id)
        assertEquals("vybe", BankBrandCatalog.match("VYBE by BPI")?.id)
        assertEquals("uniondigital", BankBrandCatalog.match("UnionDigital Bank")?.id)
        assertEquals("diskartech", BankBrandCatalog.match("RCBC DiskarTech")?.id)
        assertEquals("hellomoney", BankBrandCatalog.match("HelloMoney by AUB")?.id)
    }

    @Test
    fun genericWalletNamesDoNotMatchBanks() {
        assertNull(BankBrandCatalog.match("Cash on hand"))
        assertNull(BankBrandCatalog.match("Emergency Fund"))
        assertNull(BankBrandCatalog.match("Savings"))
        assertNull(BankBrandCatalog.match("Allowance"))
    }
}
