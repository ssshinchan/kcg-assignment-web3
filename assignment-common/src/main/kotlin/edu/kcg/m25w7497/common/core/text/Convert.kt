package edu.kcg.m25w7497.common.core.text

import edu.kcg.m25w7497.common.utils.StringUtils
import java.lang.Enum
import java.math.BigDecimal
import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.text.NumberFormat
import java.util.*
import kotlin.Any
import kotlin.Array
import kotlin.Boolean
import kotlin.Byte
import kotlin.ByteArray
import kotlin.Char
import kotlin.CharArray
import kotlin.Double
import kotlin.Exception
import kotlin.Float
import kotlin.Int
import kotlin.Long
import kotlin.Number
import kotlin.Short
import kotlin.String
import kotlin.arrayOf
import kotlin.arrayOfNulls
import kotlin.code
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.plus

/**
 * Type converter
 *
 */
object Convert {
    /**
     * Convert to String<br></br>
     * If the given value is null, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to String<br></br>
     * If the given value is `null`, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmStatic
    @JvmOverloads
    fun toStr(value: Any?, defaultValue: String? = null): String? {
        if (null == value) {
            return defaultValue
        }
        if (value is String) {
            return value
        }
        return value.toString()
    }

    /**
     * Convert to Character<br></br>
     * If the given value is null, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to Character<br></br>
     * If the given value is `null`, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toChar(value: Any?, defaultValue: Char? = null): Char? {
        if (null == value) {
            return defaultValue
        }
        if (value is Char) {
            return value
        }

        val valueStr = toStr(value, null)
        return if (StringUtils.isEmpty(valueStr)) defaultValue else valueStr!!.get(0)
    }

    /**
     * Convert to byte<br></br>
     * If the given value is `null`, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to byte<br></br>
     * If the given value is `null`, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toByte(value: Any?, defaultValue: Byte? = null): Byte? {
        if (value == null) {
            return defaultValue
        }
        if (value is Byte) {
            return value
        }
        if (value is Number) {
            return value.toByte()
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return valueStr!!.toByte()
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to Short<br></br>
     * If the given value is `null`, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to Short<br></br>
     * If the given value is `null`, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toShort(value: Any?, defaultValue: Short? = null): Short? {
        if (value == null) {
            return defaultValue
        }
        if (value is Short) {
            return value
        }
        if (value is Number) {
            return value.toShort()
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return valueStr!!.trim { it <= ' ' }.toShort()
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to Number<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to Number<br></br>
     * If the given value is empty, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toNumber(value: Any?, defaultValue: Number? = null): Number? {
        if (value == null) {
            return defaultValue
        }
        if (value is Number) {
            return value
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return NumberFormat.getInstance().parse(valueStr)
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to int<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to int<br></br>
     * If the given value is `null`, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmStatic
    @JvmOverloads
    fun toInt(value: Any?, defaultValue: Int? = null): Int? {
        if (value == null) {
            return defaultValue
        }
        if (value is Int) {
            return value
        }
        if (value is Number) {
            return value.toInt()
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return valueStr!!.trim { it <= ' ' }.toInt()
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to Integer array<br></br>
     *
     * @param str Value to convert
     * @return Result
     */
    fun toIntArray(str: String): Array<Int?> {
        return toIntArray(",", str)
    }

    /**
     * Convert to Long array<br></br>
     *
     * @param str Value to convert
     * @return Result
     */
    fun toLongArray(str: String): Array<Long?> {
        return toLongArray(",", str)
    }

    /**
     * Convert to Integer array<br></br>
     *
     * @param split Separator
     * @param split Value to convert
     * @return Result
     */
    fun toIntArray(split: String, str: String): Array<Int?> {
        if (StringUtils.isEmpty(str)) {
            return arrayOf<Int?>()
        }
        val arr: Array<String?> = str.split(split.toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val ints = arrayOfNulls<Int>(arr.size)
        for (i in arr.indices) {
            val v = toInt(arr[i], 0)
            ints[i] = v
        }
        return ints
    }

    /**
     * Convert to Long array<br></br>
     *
     * @param split Separator
     * @param str Value to convert
     * @return Result
     */
    fun toLongArray(split: String, str: String): Array<Long?> {
        if (StringUtils.isEmpty(str)) {
            return arrayOf<Long?>()
        }
        val arr: Array<String?> = str.split(split.toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        val longs = arrayOfNulls<Long>(arr.size)
        for (i in arr.indices) {
            val v = toLong(arr[i], null)
            longs[i] = v
        }
        return longs
    }

    /**
     * Convert to String array<br></br>
     *
     * @param str Value to convert
     * @return Result
     */
    fun toStrArray(str: String): Array<String?> {
        return toStrArray(",", str)
    }

    /**
     * Convert to String array<br></br>
     *
     * @param split Separator
     * @param split Value to convert
     * @return Result
     */
    fun toStrArray(split: String, str: String): Array<String?> {
        return str.split(split.toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
    }

    /**
     * Convert to long<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to long<br></br>
     * If the given value is `null`, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toLong(value: Any?, defaultValue: Long? = null): Long? {
        if (value == null) {
            return defaultValue
        }
        if (value is Long) {
            return value
        }
        if (value is Number) {
            return value.toLong()
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            // Support scientific notation
            return BigDecimal(valueStr!!.trim { it <= ' ' }).toLong()
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to double<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to double<br></br>
     * If the given value is empty, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toDouble(value: Any?, defaultValue: Double? = null): Double? {
        if (value == null) {
            return defaultValue
        }
        if (value is Double) {
            return value
        }
        if (value is Number) {
            return value.toDouble()
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            // Support scientific notation
            return BigDecimal(valueStr!!.trim { it <= ' ' }).toDouble()
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to Float<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to Float<br></br>
     * If the given value is empty, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toFloat(value: Any?, defaultValue: Float? = null): Float? {
        if (value == null) {
            return defaultValue
        }
        if (value is Float) {
            return value
        }
        if (value is Number) {
            return value.toFloat()
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return valueStr!!.trim { it <= ' ' }.toFloat()
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to boolean<br></br>
     * String supported values: true, false, yes, ok, no, 1, 0. If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to boolean<br></br>
     * If the given value is empty, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmStatic
    @JvmOverloads
    fun toBool(value: Any?, defaultValue: Boolean? = null): Boolean? {
        if (value == null) {
            return defaultValue
        }
        if (value is Boolean) {
            return value
        }
        var valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        valueStr = valueStr!!.trim { it <= ' ' }.lowercase(Locale.getDefault())
        when (valueStr) {
            "true" -> return true
            "false" -> return false
            "yes" -> return true
            "ok" -> return true
            "no" -> return false
            "1" -> return true
            "0" -> return false
            else -> return defaultValue
        }
    }

    /**
     * Convert to Enum object<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     *
     * @param clazz Enum's Class
     * @param value Value
     * @param defaultValue Default value
     * @return Enum
     */
    fun <E : kotlin.Enum<E?>?> toEnum(clazz: Class<E?>, value: Any?, defaultValue: E?): E? {
        if (value == null) {
            return defaultValue
        }
        if (clazz.isAssignableFrom(value.javaClass)) {
            val myE = value as E?
            return myE
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return Enum.valueOf<E?>(clazz, valueStr)
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to Enum object<br></br>
     * If the given value is empty, or conversion fails, return default value `null`<br></br>
     *
     * @param clazz Enum's Class
     * @param value Value
     * @return Enum
     */
    fun <E : kotlin.Enum<E?>?> toEnum(clazz: Class<E?>, value: Any?): E? {
        return toEnum<E?>(clazz, value, null)
    }

    /**
     * Convert to BigInteger<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to BigInteger<br></br>
     * If the given value is empty, or conversion fails, return default value `null`<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toBigInteger(value: Any?, defaultValue: BigInteger? = null): BigInteger? {
        if (value == null) {
            return defaultValue
        }
        if (value is BigInteger) {
            return value
        }
        if (value is Long) {
            return BigInteger.valueOf(value)
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return BigInteger(valueStr)
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert to BigDecimal<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @param defaultValue Default value when conversion error
     * @return Result
     */
    /**
     * Convert to BigDecimal<br></br>
     * If the given value is empty, or conversion fails, return default value<br></br>
     * Conversion failure will not throw error
     *
     * @param value Value to convert
     * @return Result
     */
    @JvmOverloads
    fun toBigDecimal(value: Any?, defaultValue: BigDecimal? = null): BigDecimal? {
        if (value == null) {
            return defaultValue
        }
        if (value is BigDecimal) {
            return value
        }
        if (value is Long) {
            return BigDecimal(value)
        }
        if (value is Double) {
            return BigDecimal(value)
        }
        if (value is Int) {
            return BigDecimal(value)
        }
        val valueStr = toStr(value, null)
        if (StringUtils.isEmpty(valueStr)) {
            return defaultValue
        }
        try {
            return BigDecimal(valueStr)
        } catch (e: Exception) {
            return defaultValue
        }
    }

    /**
     * Convert object to String<br></br>
     * 1. Byte array and ByteBuffer will be converted to corresponding string array 2. Object array will call Arrays.toString method
     *
     * @param obj Object
     * @return String
     */
    fun utf8Str(obj: Any?): String? {
        return str(obj, CharsetKit.CHARSET_UTF_8)
    }

    /**
     * Convert object to String<br></br>
     * 1. Byte array and ByteBuffer will be converted to corresponding string array 2. Object array will call Arrays.toString method
     *
     * @param obj Object
     * @param charsetName Character set
     * @return String
     */
    fun str(obj: Any?, charsetName: String): String? {
        return str(obj, Charset.forName(charsetName))
    }

    /**
     * Convert object to String<br></br>
     * 1. Byte array and ByteBuffer will be converted to corresponding string array 2. Object array will call Arrays.toString method
     *
     * @param obj Object
     * @param charset Character set
     * @return String
     */
    fun str(obj: Any?, charset: Charset?): String? {
        if (null == obj) {
            return null
        }

        if (obj is String) {
            return obj
        } else if (obj is ByteArray) {
            return str(obj as ByteArray, charset)
        } else if (obj is ByteBuffer) {
            return Convert.str(obj, charset)
        }
        return obj.toString()
    }

    /**
     * Convert byte array to String
     *
     * @param bytes Byte array
     * @param charset Character set
     * @return String
     */
    fun str(bytes: ByteArray?, charset: String): String? {
        return Convert.str(
            bytes,
            if (StringUtils.isEmpty(charset)) Charset.defaultCharset() else Charset.forName(charset)
        )
    }

    /**
     * Decode byte code
     *
     * @param data String
     * @param charset Character set, if this field is empty, the decoding result depends on the platform
     * @return Decoded string
     */
    fun str(data: ByteArray?, charset: Charset?): String? {
        if (data == null) {
            return null
        }

        if (null == charset) {
            return String(data)
        }
        return String(data, charset)
    }

    /**
     * Convert encoded byteBuffer data to String
     *
     * @param data Data
     * @param charset Character set, if empty use current system character set
     * @return String
     */
    fun str(data: ByteBuffer?, charset: String): String? {
        if (data == null) {
            return null
        }

        return Convert.str(data, Charset.forName(charset))
    }

    /**
     * Convert encoded byteBuffer data to String
     *
     * @param data Data
     * @param charset Character set, if empty use current system character set
     * @return String
     */
    fun str(data: ByteBuffer, charset: Charset?): String {
        var charset = charset
        if (null == charset) {
            charset = Charset.defaultCharset()
        }
        return charset.decode(data).toString()
    }

    /**
     * Half-width to full-width
     *
     * @param input String
     * @param notConvertSet Set of characters not to replace
     * @return Full-width string.
     */
    // ----------------------------------------------------------------------- Full-width half-width conversion
    /**
     * Half-width to full-width
     *
     * @param input String.
     * @return Full-width string.
     */
    @JvmOverloads
    fun toSBC(input: String, notConvertSet: MutableSet<Char?>? = null): String {
        val c: CharArray? = input.toCharArray()
        for (i in c!!.indices) {
            if (null != notConvertSet && notConvertSet.contains(c[i])) {
                // Skip characters not to replace
                continue
            }

            if (c[i] == ' ') {
                c[i] = '　'
            } else if (c[i] < '\u007f') {
                c[i] = (c[i].code + 65248).toChar()
            }
        }
        return kotlin.text.String(c)
    }

    /**
     * Full-width to half-width
     *
     * @param input String.
     * @return Half-width string
     */
    fun toDBC(input: String): String {
        return toDBC(input, null)
    }

    /**
     * Replace full-width with half-width
     *
     * @param text Text
     * @param notConvertSet Set of characters not to replace
     * @return Replaced characters
     */
    fun toDBC(text: String, notConvertSet: MutableSet<Char?>?): String {
        val c: CharArray? = text.toCharArray()
        for (i in c!!.indices) {
            if (null != notConvertSet && notConvertSet.contains(c[i])) {
                // Skip characters not to replace
                continue
            }

            if (c[i] == '　') {
                c[i] = ' '
            } else if (c[i] > '＀' && c[i] < '｟') {
                c[i] = (c[i].code - 65248).toChar()
            }
        }
        val returnString = kotlin.text.String(c)

        return returnString
    }

    /**
     * Digital amount uppercase conversion First write a complete one then replace like zero ten with zero
     *
     * @param n Number
     * @return Chinese uppercase number
     */
    fun digitUppercase(n: Double): String {
        var n = n
        val fraction = arrayOf<String?>("Jiao", "Fen")
        val digit = arrayOf<String?>("Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine")
        val unit = arrayOf<Array<String>?>(arrayOf<String>("Yuan", "Wan", "Yi"), arrayOf<String>("", "Shi", "Bai", "Qian"))

        val head = if (n < 0) "Fu" else ""
        n = abs(n)

        var s = ""
        for (i in fraction.indices) {
            s += (digit[(floor(n * 10 * 10.0.pow(i.toDouble())) % 10).toInt()] + fraction[i]).replace(
                "(Zero.)+".toRegex(),
                ""
            )
        }
        if (s.length < 1) {
            s = "Zheng"
        }
        var integerPart = floor(n).toInt()

        var i = 0
        while (i < unit[0]!!.size && integerPart > 0) {
            var p = ""
            var j = 0
            while (j < unit[1]!!.size && n > 0) {
                p = digit[integerPart % 10] + unit[1]!![j] + p
                integerPart = integerPart / 10
                j++
            }
            s = p.replace("(Zero.)*Zero$".toRegex(), "").replace("^$".toRegex(), "Zero") + unit[0]!![i] + s
            i++
        }
        return head + s.replace("(Zero.)*ZeroYuan".toRegex(), "Yuan").replaceFirst("(Zero.)+".toRegex(), "")
            .replace("(Zero.)+".toRegex(), "Zero").replace("^Zheng$".toRegex(), "ZeroYuanZheng")
    }
}
