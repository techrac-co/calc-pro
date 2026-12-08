package com.example.domain.units

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class DataUnit(
  val symbol: String,
  val label: String,
  val bitsFactor: BigDecimal,
  val isBinary: Boolean = false,
) {
  BIT("b", "Bit", BigDecimal("1")),
  BYTE("B", "Byte", BigDecimal("8")),
  KILOBIT("Kb", "Kilobit (SI)", BigDecimal("1000")),
  KILOBYTE("KB", "Kilobyte (SI)", BigDecimal("8000")),
  KIBIBYTE("KiB", "Kibibyte (Binary)", BigDecimal("8192"), isBinary = true),
  MEGABIT("Mb", "Megabit (SI)", BigDecimal("1000000")),
  MEGABYTE("MB", "Megabyte (SI)", BigDecimal("8000000")),
  MEBIBYTE("MiB", "Mebibyte (Binary)", BigDecimal("8388608"), isBinary = true),
  GIGABIT("Gb", "Gigabit (SI)", BigDecimal("1000000000")),
  GIGABYTE("GB", "Gigabyte (SI)", BigDecimal("8000000000")),
  GIBIBYTE("GiB", "Gibibyte (Binary)", BigDecimal("8589934592"), isBinary = true),
  TERABIT("Tb", "Terabit (SI)", BigDecimal("1000000000000")),
  TERABYTE("TB", "Terabyte (SI)", BigDecimal("8000000000000")),
  TEBIBYTE("TiB", "Tebibyte (Binary)", BigDecimal("8796093022208"), isBinary = true),
  PETABYTE("PB", "Petabyte (SI)", BigDecimal("8000000000000000")),
  PEBIBYTE("PiB", "Pebibyte (Binary)", BigDecimal("9007199254740992"), isBinary = true),
}

enum class SpeedRateUnit(
  val symbol: String,
  val label: String,
  val bitsPerSecond: BigDecimal,
) {
  BPS("bps", "Bits / sec", BigDecimal("1")),
  KBPS("Kbps", "Kilobits / sec", BigDecimal("1000")),
  MBPS("Mbps", "Megabits / sec", BigDecimal("1000000")),
  GBPS("Gbps", "Gigabits / sec", BigDecimal("1000000000")),
  KBYTES_PS("KB/s", "Kilobytes / sec", BigDecimal("8000")),
  MBYTES_PS("MB/s", "Megabytes / sec", BigDecimal("8000000")),
  GBYTES_PS("GB/s", "Gigabytes / sec", BigDecimal("8000000000")),
  MIBYTES_PS("MiB/s", "Mebibytes / sec", BigDecimal("8388608")),
}

data class TransferEstimate(
  val totalSeconds: Double,
  val formattedDuration: String,
  val megabytesPerSecond: String,
  val megabitsPerSecond: String,
)

object DataConverter {
  private val MC = MathContext(18, RoundingMode.HALF_UP)

  fun convert(value: BigDecimal, from: DataUnit, to: DataUnit): BigDecimal {
    if (from == to) return value
    val totalBits = value.multiply(from.bitsFactor, MC)
    return totalBits.divide(to.bitsFactor, MC)
  }

  fun formatDataValue(value: BigDecimal): String {
    if (value.compareTo(BigDecimal.ZERO) == 0) return "0"
    val absVal = value.abs()
    return if (absVal >= BigDecimal("1e12") || (absVal > BigDecimal.ZERO && absVal < BigDecimal("1e-6"))) {
      value.round(MathContext(8, RoundingMode.HALF_UP)).stripTrailingZeros().toString()
    } else {
      val rounded = value.setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
      rounded.toPlainString()
    }
  }

  fun estimateTransfer(
    sizeValue: BigDecimal,
    sizeUnit: DataUnit,
    speedValue: BigDecimal,
    speedUnit: SpeedRateUnit,
  ): TransferEstimate? {
    if (speedValue <= BigDecimal.ZERO || sizeValue < BigDecimal.ZERO) return null
    val totalBits = sizeValue.multiply(sizeUnit.bitsFactor, MC)
    val bitsPerSec = speedValue.multiply(speedUnit.bitsPerSecond, MC)
    if (bitsPerSec.compareTo(BigDecimal.ZERO) == 0) return null

    val secondsBd = totalBits.divide(bitsPerSec, MC)
    val seconds = secondsBd.toDouble()
    val mbps = bitsPerSec.divide(BigDecimal("1000000"), MC)
    val mbPerSec = bitsPerSec.divide(BigDecimal("8000000"), MC)

    return TransferEstimate(
      totalSeconds = seconds,
      formattedDuration = formatDuration(seconds),
      megabytesPerSecond = "${formatDataValue(mbPerSec)} MB/s",
      megabitsPerSecond = "${formatDataValue(mbps)} Mbps",
    )
  }

  fun formatDuration(seconds: Double): String {
    if (seconds == 0.0) return "0 s"
    if (seconds < 0.001) return String.format("%.2f μs", seconds * 1_000_000.0)
    if (seconds < 1.0) return String.format("%.1f ms", seconds * 1_000.0)
    if (seconds < 60.0) return String.format("%.2f s", seconds)

    val totalSec = seconds.toLong()
    val days = totalSec / 86400
    val hours = (totalSec % 86400) / 3600
    val mins = (totalSec % 3600) / 60
    val secs = totalSec % 60

    return buildString {
      if (days > 0) append("${days}d ")
      if (hours > 0 || days > 0) append("${hours}h ")
      if (mins > 0 || hours > 0 || days > 0) append("${mins}m ")
      append("${secs}s")
    }.trim()
  }
}
