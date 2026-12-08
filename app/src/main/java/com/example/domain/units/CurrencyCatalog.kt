package com.example.domain.units

data class CurrencyInfo(
  val code: String,
  val name: String,
  val symbol: String,
  val flag: String,
  val defaultUsdRate: Double,
)

object CurrencyCatalog {
  val popularCodes = listOf("USD", "EUR", "GBP", "JPY", "CAD", "AUD", "NGN", "INR")

  val currencies: List<CurrencyInfo> =
    listOf(
      CurrencyInfo("USD", "US Dollar", "$", "🇺🇸", 1.0),
      CurrencyInfo("EUR", "Euro", "€", "🇪🇺", 0.92),
      CurrencyInfo("GBP", "British Pound", "£", "🇬🇧", 0.79),
      CurrencyInfo("JPY", "Japanese Yen", "¥", "🇯🇵", 151.5),
      CurrencyInfo("CAD", "Canadian Dollar", "C$", "🇨🇦", 1.38),
      CurrencyInfo("AUD", "Australian Dollar", "A$", "🇦🇺", 1.52),
      CurrencyInfo("CHF", "Swiss Franc", "CHF", "🇨🇭", 0.88),
      CurrencyInfo("CNY", "Chinese Yuan", "¥", "🇨🇳", 7.24),
      CurrencyInfo("INR", "Indian Rupee", "₹", "🇮🇳", 84.4),
      CurrencyInfo("NGN", "Nigerian Naira", "₦", "🇳🇬", 1650.0),
      CurrencyInfo("ZAR", "South African Rand", "R", "🇿🇦", 17.9),
      CurrencyInfo("KES", "Kenyan Shilling", "KSh", "🇰🇪", 129.0),
      CurrencyInfo("GHS", "Ghanaian Cedi", "GH₵", "🇬🇭", 15.8),
      CurrencyInfo("EGP", "Egyptian Pound", "E£", "🇪🇬", 49.3),
      CurrencyInfo("AED", "UAE Dirham", "د.إ", "🇦🇪", 3.6725),
      CurrencyInfo("SAR", "Saudi Riyal", "﷼", "🇸🇦", 3.75),
      CurrencyInfo("BRL", "Brazilian Real", "R$", "🇧🇷", 5.78),
      CurrencyInfo("MXN", "Mexican Peso", "MX$", "🇲🇽", 20.1),
      CurrencyInfo("KRW", "South Korean Won", "₩", "🇰🇷", 1395.0),
      CurrencyInfo("SGD", "Singapore Dollar", "S$", "🇸🇬", 1.34),
      CurrencyInfo("HKD", "Hong Kong Dollar", "HK$", "🇭🇰", 7.78),
      CurrencyInfo("NZD", "New Zealand Dollar", "NZ$", "🇳🇿", 1.67),
      CurrencyInfo("SEK", "Swedish Krona", "kr", "🇸🇪", 10.85),
      CurrencyInfo("NOK", "Norwegian Krone", "kr", "🇳🇴", 11.05),
      CurrencyInfo("DKK", "Danish Krone", "kr", "🇩🇰", 6.86),
      CurrencyInfo("PLN", "Polish Zloty", "zł", "🇵🇱", 4.04),
      CurrencyInfo("TRY", "Turkish Lira", "₺", "🇹🇷", 34.5),
      CurrencyInfo("THB", "Thai Baht", "฿", "🇹🇭", 34.4),
      CurrencyInfo("IDR", "Indonesian Rupiah", "Rp", "🇮🇩", 15850.0),
      CurrencyInfo("MYR", "Malaysian Ringgit", "RM", "🇲🇾", 4.44),
      CurrencyInfo("PHP", "Philippine Peso", "₱", "🇵🇭", 58.6),
      CurrencyInfo("VND", "Vietnamese Dong", "₫", "🇻🇳", 25350.0),
      CurrencyInfo("PKR", "Pakistani Rupee", "₨", "🇵🇰", 278.0),
      CurrencyInfo("BDT", "Bangladeshi Taka", "৳", "🇧🇩", 119.5),
      CurrencyInfo("ARS", "Argentine Peso", "$", "🇦🇷", 998.0),
      CurrencyInfo("CLP", "Chilean Peso", "$", "🇨🇱", 972.0),
    )

  private val byCode = currencies.associateBy { it.code }

  fun findByCode(code: String): CurrencyInfo =
    byCode[code] ?: CurrencyInfo(code, code, code, "🏳️", 1.0)
}
