package com.example

import com.example.domain.math.AngleUnit
import com.example.domain.math.EvalResult
import com.example.domain.math.ScientificEvaluator
import com.example.domain.units.DataConverter
import com.example.domain.units.DataUnit
import com.example.domain.units.MeasuringCategory
import com.example.domain.units.MeasuringConverter
import com.example.domain.units.SpeedRateUnit
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun scientificEvaluator_handlesPrecedenceAndImplicitMultiplication() {
    val r1 = ScientificEvaluator.evaluate("2+3×4") as EvalResult.Success
    assertEquals("14", r1.formatted)

    val r2 = ScientificEvaluator.evaluate("2(3+4)") as EvalResult.Success
    assertEquals("14", r2.formatted)

    val r3 = ScientificEvaluator.evaluate("2^3^2") as EvalResult.Success
    assertEquals("512", r3.formatted)
  }

  @Test
  fun scientificEvaluator_handlesTrigLogFactorialAndErrors() {
    val sin30 = ScientificEvaluator.evaluate("sin(30)", AngleUnit.DEG) as EvalResult.Success
    assertEquals("0.5", sin30.formatted)

    val cosPi = ScientificEvaluator.evaluate("cos(π)", AngleUnit.RAD) as EvalResult.Success
    assertEquals("-1", cosPi.formatted)

    val fact5 = ScientificEvaluator.evaluate("5!") as EvalResult.Success
    assertEquals("120", fact5.formatted)

    val log100 = ScientificEvaluator.evaluate("log(100)+ln(e)") as EvalResult.Success
    assertEquals("3", log100.formatted)

    val divZero = ScientificEvaluator.evaluate("5÷0")
    assertTrue(divZero is EvalResult.Error)
  }

  @Test
  fun dataConverter_handlesDecimalAndBinaryUnitsAndTransfer() {
    val bytesInKib = DataConverter.convert(BigDecimal.ONE, DataUnit.KIBIBYTE, DataUnit.BYTE)
    assertEquals("1024", DataConverter.formatDataValue(bytesInKib))

    val bytesInKb = DataConverter.convert(BigDecimal.ONE, DataUnit.KILOBYTE, DataUnit.BYTE)
    assertEquals("1000", DataConverter.formatDataValue(bytesInKb))

    // 1 GB at 100 Mbps = 8000 Mb / 100 Mbps = 80 seconds (1m 20s)
    val estimate =
      DataConverter.estimateTransfer(
        sizeValue = BigDecimal("1"),
        sizeUnit = DataUnit.GIGABYTE,
        speedValue = BigDecimal("100"),
        speedUnit = SpeedRateUnit.MBPS,
      )
    assertNotNull(estimate)
    assertEquals(80.0, estimate!!.totalSeconds, 0.01)
    assertEquals("1m 20s", estimate.formattedDuration)
  }

  @Test
  fun measuringConverter_handlesLengthMassAndTemperature() {
    val tempUnits = MeasuringConverter.unitsByCategory.getValue(MeasuringCategory.TEMPERATURE)
    val c = tempUnits.first { it.id == "c" }
    val f = tempUnits.first { it.id == "f" }
    val k = tempUnits.first { it.id == "k" }

    assertEquals(212.0, MeasuringConverter.convert(100.0, c, f), 1e-6)
    assertEquals(-40.0, MeasuringConverter.convert(-40.0, c, f), 1e-6)
    assertEquals(273.15, MeasuringConverter.convert(0.0, c, k), 1e-6)

    val lenUnits = MeasuringConverter.unitsByCategory.getValue(MeasuringCategory.LENGTH)
    val meter = lenUnits.first { it.id == "m" }
    val foot = lenUnits.first { it.id == "ft" }
    assertEquals(3.280839895, MeasuringConverter.convert(1.0, meter, foot), 1e-6)
  }
}
