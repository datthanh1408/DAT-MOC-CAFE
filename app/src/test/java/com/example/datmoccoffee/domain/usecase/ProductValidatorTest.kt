package com.example.datmoccoffee.domain.usecase

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductValidatorTest {

    @Test
    fun `valid name and price returns valid result`() {
        val result = ProductValidator.validateInput("Bạc Xỉu Đá", "35000", "Cà Phê Mộc")
        assertTrue(result.isValid)
        assertNull(result.nameError)
        assertNull(result.priceError)
        assertNull(result.categoryError)
    }

    @Test
    fun `blank name or single character name returns nameError`() {
        val blankResult = ProductValidator.validateInput("   ", "35000")
        assertFalse(blankResult.isValid)
        assertNotNull(blankResult.nameError)

        val shortResult = ProductValidator.validateInput("A", "35000")
        assertFalse(shortResult.isValid)
        assertNotNull(shortResult.nameError)

        val digitsOnlyResult = ProductValidator.validateInput("12345", "35000")
        assertFalse(digitsOnlyResult.isValid)
        assertNotNull(digitsOnlyResult.nameError)
    }

    @Test
    fun `zero negative or non-numeric price returns priceError`() {
        val zeroResult = ProductValidator.validateInput("Cà Phê Sữa", "0")
        assertFalse(zeroResult.isValid)
        assertNotNull(zeroResult.priceError)

        val negativeResult = ProductValidator.validateInput("Cà Phê Sữa", "-15000")
        assertFalse(negativeResult.isValid)
        assertNotNull(negativeResult.priceError)

        val textResult = ProductValidator.validateInput("Cà Phê Sữa", "abc")
        assertFalse(textResult.isValid)
        assertNotNull(textResult.priceError)
    }
}
