package com.example.domain.units

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs

enum class MeasuringCategory(val title: String) {
  LENGTH("Length"),
  MASS("Weight"),
  TEMPERATURE("Temperature"),
  VOLUME("Volume"),
  AREA("Area"),
  SPEED("Speed"),
  TIME("Time"),
  PRESSURE("Pressure"),
  ENERGY("Energy"),
  ANGLE("Angle"),
}

data class MeasuringUnit(
  val id: String,
  val symbol: String,
  val name: String,
  val category: MeasuringCategory,
  val toBaseFactor: Double, // factor to category base unit (ignored for temperature)
)

object MeasuringConverter {

  val unitsByCategory: Map<MeasuringCategory, List<MeasuringUnit>> =
    mapOf(
      MeasuringCategory.LENGTH to
        listOf(
          MeasuringUnit("mm", "mm", "Millimeter", MeasuringCategory.LENGTH, 0.001),
          MeasuringUnit("cm", "cm", "Centimeter", MeasuringCategory.LENGTH, 0.01),
          MeasuringUnit("m", "m", "Meter", MeasuringCategory.LENGTH, 1.0),
          MeasuringUnit("km", "km", "Kilometer", MeasuringCategory.LENGTH, 1000.0),
          MeasuringUnit("in", "in", "Inch", MeasuringCategory.LENGTH, 0.0254),
          MeasuringUnit("ft", "ft", "Foot", MeasuringCategory.LENGTH, 0.3048),
          MeasuringUnit("yd", "yd", "Yard", MeasuringCategory.LENGTH, 0.9144),
          MeasuringUnit("mi", "mi", "Mile", MeasuringCategory.LENGTH, 1609.344),
          MeasuringUnit("nmi", "nmi", "Nautical Mile", MeasuringCategory.LENGTH, 1852.0),
          MeasuringUnit("um", "μm", "Micrometer", MeasuringCategory.LENGTH, 1e-6),
        ),
      MeasuringCategory.MASS to
        listOf(
          MeasuringUnit("mg", "mg", "Milligram", MeasuringCategory.MASS, 1e-6),
          MeasuringUnit("g", "g", "Gram", MeasuringCategory.MASS, 0.001),
          MeasuringUnit("kg", "kg", "Kilogram", MeasuringCategory.MASS, 1.0),
          MeasuringUnit("t", "t", "Metric Ton", MeasuringCategory.MASS, 1000.0),
          MeasuringUnit("oz", "oz", "Ounce", MeasuringCategory.MASS, 0.028349523125),
          MeasuringUnit("lb", "lb", "Pound", MeasuringCategory.MASS, 0.45359237),
          MeasuringUnit("st", "st", "Stone", MeasuringCategory.MASS, 6.35029318),
        ),
      MeasuringCategory.TEMPERATURE to
        listOf(
          MeasuringUnit("c", "°C", "Celsius", MeasuringCategory.TEMPERATURE, 1.0),
          MeasuringUnit("f", "°F", "Fahrenheit", MeasuringCategory.TEMPERATURE, 1.0),
          MeasuringUnit("k", "K", "Kelvin", MeasuringCategory.TEMPERATURE, 1.0),
        ),
      MeasuringCategory.VOLUME to
        listOf(
          MeasuringUnit("ml", "mL", "Milliliter", MeasuringCategory.VOLUME, 0.001),
          MeasuringUnit("cl", "cL", "Centiliter", MeasuringCategory.VOLUME, 0.01),
          MeasuringUnit("l", "L", "Liter", MeasuringCategory.VOLUME, 1.0),
          MeasuringUnit("m3", "m³", "Cubic Meter", MeasuringCategory.VOLUME, 1000.0),
          MeasuringUnit("tsp", "tsp", "Teaspoon (US)", MeasuringCategory.VOLUME, 0.00492892159375),
          MeasuringUnit("tbsp", "tbsp", "Tablespoon (US)", MeasuringCategory.VOLUME, 0.01478676478125),
          MeasuringUnit("floz", "fl oz", "Fluid Ounce (US)", MeasuringCategory.VOLUME, 0.0295735295625),
          MeasuringUnit("cup", "cup", "Cup (US)", MeasuringCategory.VOLUME, 0.2365882365),
          MeasuringUnit("pt", "pt", "Pint (US)", MeasuringCategory.VOLUME, 0.473176473),
          MeasuringUnit("qt", "qt", "Quart (US)", MeasuringCategory.VOLUME, 0.946352946),
          MeasuringUnit("gal", "gal", "Gallon (US)", MeasuringCategory.VOLUME, 3.785411784),
        ),
      MeasuringCategory.AREA to
        listOf(
          MeasuringUnit("mm2", "mm²", "Square Millimeter", MeasuringCategory.AREA, 1e-6),
          MeasuringUnit("cm2", "cm²", "Square Centimeter", MeasuringCategory.AREA, 1e-4),
          MeasuringUnit("m2", "m²", "Square Meter", MeasuringCategory.AREA, 1.0),
          MeasuringUnit("km2", "km²", "Square Kilometer", MeasuringCategory.AREA, 1_000_000.0),
          MeasuringUnit("ha", "ha", "Hectare", MeasuringCategory.AREA, 10_000.0),
          MeasuringUnit("in2", "in²", "Square Inch", MeasuringCategory.AREA, 0.00064516),
          MeasuringUnit("ft2", "ft²", "Square Foot", MeasuringCategory.AREA, 0.09290304),
          MeasuringUnit("yd2", "yd²", "Square Yard", MeasuringCategory.AREA, 0.83612736),
          MeasuringUnit("ac", "ac", "Acre", MeasuringCategory.AREA, 4046.8564224),
          MeasuringUnit("mi2", "mi²", "Square Mile", MeasuringCategory.AREA, 2_589_988.110336),
        ),
      MeasuringCategory.SPEED to
        listOf(
          MeasuringUnit("mps", "m/s", "Meters / sec", MeasuringCategory.SPEED, 1.0),
          MeasuringUnit("kmh", "km/h", "Kilometers / hour", MeasuringCategory.SPEED, 1.0 / 3.6),
          MeasuringUnit("mph", "mph", "Miles / hour", MeasuringCategory.SPEED, 0.44704),
          MeasuringUnit("kn", "kn", "Knot", MeasuringCategory.SPEED, 1852.0 / 3600.0),
          MeasuringUnit("fps", "ft/s", "Feet / sec", MeasuringCategory.SPEED, 0.3048),
          MeasuringUnit("mach", "Ma", "Mach (sea level)", MeasuringCategory.SPEED, 340.29),
        ),
      MeasuringCategory.TIME to
        listOf(
          MeasuringUnit("ms", "ms", "Millisecond", MeasuringCategory.TIME, 0.001),
          MeasuringUnit("s", "s", "Second", MeasuringCategory.TIME, 1.0),
          MeasuringUnit("min", "min", "Minute", MeasuringCategory.TIME, 60.0),
          MeasuringUnit("hr", "hr", "Hour", MeasuringCategory.TIME, 3600.0),
          MeasuringUnit("day", "day", "Day", MeasuringCategory.TIME, 86400.0),
          MeasuringUnit("wk", "wk", "Week", MeasuringCategory.TIME, 604800.0),
          MeasuringUnit("mo", "mo", "Month (avg)", MeasuringCategory.TIME, 2629800.0),
          MeasuringUnit("yr", "yr", "Year (Julian)", MeasuringCategory.TIME, 31557600.0),
        ),
      MeasuringCategory.PRESSURE to
        listOf(
          MeasuringUnit("pa", "Pa", "Pascal", MeasuringCategory.PRESSURE, 1.0),
          MeasuringUnit("kpa", "kPa", "Kilopascal", MeasuringCategory.PRESSURE, 1000.0),
          MeasuringUnit("mpa", "MPa", "Megapascal", MeasuringCategory.PRESSURE, 1_000_000.0),
          MeasuringUnit("bar", "bar", "Bar", MeasuringCategory.PRESSURE, 100_000.0),
          MeasuringUnit("psi", "psi", "PSI", MeasuringCategory.PRESSURE, 6894.757293168),
          MeasuringUnit("atm", "atm", "Atmosphere", MeasuringCategory.PRESSURE, 101325.0),
          MeasuringUnit("mmhg", "mmHg", "Millimeter of Mercury", MeasuringCategory.PRESSURE, 133.322387415),
        ),
      MeasuringCategory.ENERGY to
        listOf(
          MeasuringUnit("j", "J", "Joule", MeasuringCategory.ENERGY, 1.0),
          MeasuringUnit("kj", "kJ", "Kilojoule", MeasuringCategory.ENERGY, 1000.0),
          MeasuringUnit("cal", "cal", "Calorie (th)", MeasuringCategory.ENERGY, 4.184),
          MeasuringUnit("kcal", "kcal", "Kilocalorie", MeasuringCategory.ENERGY, 4184.0),
          MeasuringUnit("wh", "Wh", "Watt-hour", MeasuringCategory.ENERGY, 3600.0),
          MeasuringUnit("kwh", "kWh", "Kilowatt-hour", MeasuringCategory.ENERGY, 3_600_000.0),
          MeasuringUnit("btu", "BTU", "British Thermal Unit", MeasuringCategory.ENERGY, 1055.05585262),
        ),
      MeasuringCategory.ANGLE to
        listOf(
          MeasuringUnit("deg", "°", "Degree", MeasuringCategory.ANGLE, 1.0),
          MeasuringUnit("rad", "rad", "Radian", MeasuringCategory.ANGLE, 180.0 / PI),
          MeasuringUnit("grad", "grad", "Gradian", MeasuringCategory.ANGLE, 0.9),
          MeasuringUnit("arcmin", "′", "Arcminute", MeasuringCategory.ANGLE, 1.0 / 60.0),
          MeasuringUnit("arcsec", "″", "Arcsecond", MeasuringCategory.ANGLE, 1.0 / 3600.0),
          MeasuringUnit("rev", "rev", "Revolution", MeasuringCategory.ANGLE, 360.0),
        ),
    )

  fun convert(value: Double, from: MeasuringUnit, to: MeasuringUnit): Double {
    if (from.id == to.id) return value
    if (from.category == MeasuringCategory.TEMPERATURE) {
      val celsius =
        when (from.id) {
          "c" -> value
          "f" -> (value - 32.0) * 5.0 / 9.0
          "k" -> value - 273.15
          else -> value
        }
      return when (to.id) {
        "c" -> celsius
        "f" -> celsius * 9.0 / 5.0 + 32.0
        "k" -> celsius + 273.15
        else -> celsius
      }
    }
    val inBase = value * from.toBaseFactor
    return inBase / to.toBaseFactor
  }

  fun formatValue(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    val cleaned = if (abs(value) < 1e-13) 0.0 else value
    val absVal = abs(cleaned)
    return if (absVal != 0.0 && (absVal >= 1e11 || absVal < 1e-6)) {
      BigDecimal.valueOf(cleaned)
        .round(MathContext(8, RoundingMode.HALF_UP))
        .stripTrailingZeros()
        .toString()
    } else {
      val plain =
        BigDecimal.valueOf(cleaned)
          .setScale(8, RoundingMode.HALF_UP)
          .stripTrailingZeros()
          .toPlainString()
      if (plain == "-0") "0" else plain
    }
  }
}
