package edu.kcg.m25w7497.common.utils.uuid

import edu.kcg.m25w7497.common.exception.UtilException
import java.io.Serializable
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.util.*
import java.util.concurrent.ThreadLocalRandom

/**
 * Provides universally unique identifier (UUID) implementation
 *
 */
class UUID : Serializable, Comparable<UUID> {
    /**
     * Singleton for SecureRandom
     *
     */
    private object Holder {
        val numberGenerator: SecureRandom = secureRandom
    }

    /**
     * Returns the most significant 64 bits of this UUID's 128 bit value.
     *
     * @return The most significant 64 bits of this UUID's 128 bit value.
     */
    /** Most significant 64 bits of this UUID  */
    val mostSignificantBits: Long

    /**
     * Returns the least significant 64 bits of this UUID's 128 bit value.
     *
     * @return The least significant 64 bits of this UUID's 128 bit value.
     */
    /** Least significant 64 bits of this UUID  */
    val leastSignificantBits: Long

    /**
     * Private constructor
     *
     * @param data Data
     */
    private constructor(data: ByteArray) {
        var msb: Long = 0
        var lsb: Long = 0
        assert(data.size == 16) { "data must be 16 bytes in length" }
        for (i in 0..7) {
            msb = (msb shl 8) or (data[i].toInt() and 0xff).toLong()
        }
        for (i in 8..15) {
            lsb = (lsb shl 8) or (data[i].toInt() and 0xff).toLong()
        }
        this.mostSignificantBits = msb
        this.leastSignificantBits = lsb
    }

    /**
     * Constructs a new UUID using the specified data.
     *
     * @param mostSigBits The most significant 64 bits for the `UUID`
     * @param leastSigBits The least significant 64 bits for the `UUID`
     */
    constructor(mostSigBits: Long, leastSigBits: Long) {
        this.mostSignificantBits = mostSigBits
        this.leastSignificantBits = leastSigBits
    }

    /**
     * The version number associated with this `UUID`. The version number describes how this `UUID` was generated.
     *
     *
     * Version numbers have the following meanings:
     *
     *  * 1 Time-based UUID
     *  * 2 DCE security UUID
     *  * 3 Name-based UUID
     *  * 4 Randomly generated UUID
     *
     *
     * @return The version number of this `UUID`
     */
    fun version(): Int {
        // Version is bits masked by 0x000000000000F000 in MS long
        return ((this.mostSignificantBits shr 12) and 0x0fL).toInt()
    }

    /**
     * The variant number associated with this `UUID`. The variant number describes the layout of the `UUID`.
     *
     *
     * Variant numbers have the following meanings:
     *
     *  * 0 Reserved for NCS backward compatibility
     *  * 2 [IETF&nbsp;RFC&nbsp;4122](http://www.ietf.org/rfc/rfc4122.txt)(Leach-Salz), used for this class
     *  * 6 Reserved, Microsoft backward compatibility
     *  * 7 Reserved for future definition
     *
     *
     * @return The variant number associated with this `UUID`
     */
    fun variant(): Int {
        // This field is composed of a varying number of bits.
        // 0 - - Reserved for NCS backward compatibility
        // 1 0 - The IETF aka Leach-Salz variant (used by this class)
        // 1 1 0 Reserved, Microsoft backward compatibility
        // 1 1 1 Reserved for future definition.
        return ((this.leastSignificantBits ushr (64 - (this.leastSignificantBits ushr 62)).toInt()) and (this.leastSignificantBits shr 63)).toInt()
    }

    /**
     * The timestamp value associated with this UUID.
     *
     *
     *
     * The 60 bit timestamp value is constructed from the time_low, time_mid, and time_hi fields of this `UUID`.<br></br>
     * The resulting timestamp is expressed in 100 nanosecond units since UTC (Coordinated Universal Time) October 15, 1582 at 00:00:00.
     *
     *
     *
     * The timestamp value is only meaningful in time-based UUIDs (version type 1).<br></br>
     * If this `UUID` is not a time-based UUID, this method throws UnsupportedOperationException.
     *
     * @throws UnsupportedOperationException If this `UUID` is not a version 1 UUID.
     */
    @Throws(UnsupportedOperationException::class)
    fun timestamp(): Long {
        checkTimeBase()
        return ((this.mostSignificantBits and 0x0FFFL) shl 48 //
                or (((this.mostSignificantBits shr 16) and 0x0FFFFL) shl 32 //
                ) or (this.mostSignificantBits ushr 32))
    }

    /**
     * The clock sequence value associated with this UUID.
     *
     *
     *
     * The 14 bit clock sequence value is constructed from the clock_seq field of this UUID. The clock_seq field is used to guarantee temporal uniqueness in time-based UUIDs.
     *
     *
     * `clockSequence` value is only meaningful in time-based UUIDs (version type 1). If this `UUID` is not a time-based UUID, this method throws
     * UnsupportedOperationException.
     *
     * @return The clock sequence of this `UUID`
     *
     * @throws UnsupportedOperationException If this UUID's version is not 1
     */
    @Throws(UnsupportedOperationException::class)
    fun clockSequence(): Int {
        checkTimeBase()
        return ((this.leastSignificantBits and 0x3FFF000000000000L) ushr 48).toInt()
    }

    /**
     * The node value associated with this UUID.
     *
     *
     *
     * The 48 bit node value is constructed from the node field of this UUID. This field is intended to hold the IEEE 802 address of the machine that generated this UUID to guarantee spatial uniqueness.
     *
     *
     * Node value is only meaningful in time-based UUIDs (version type 1).<br></br>
     * If this `UUID` is not a time-based UUID, this method throws UnsupportedOperationException.
     *
     * @return The node value of this `UUID`
     *
     * @throws UnsupportedOperationException If this UUID's version is not 1
     */
    @Throws(UnsupportedOperationException::class)
    fun node(): Long {
        checkTimeBase()
        return this.leastSignificantBits and 0x0000FFFFFFFFFFFFL
    }

    /**
     * Returns the string representation of this `UUID`.
     *
     *
     *
     * The string representation of a UUID is described by this BNF:
     *
     * <pre>
     * `UUID                   = <time_low>-<time_mid>-<time_high_and_version>-<variant_and_sequence>-<node> time_low               = 4*<hexOctet> time_mid               = 2*<hexOctet> time_high_and_version  = 2*<hexOctet> variant_and_sequence   = 2*<hexOctet> node                   = 6*<hexOctet> hexOctet               = <hexDigit><hexDigit> hexDigit               = [0-9a-fA-F] `
    </pre> *
     *
     *
     *
     * @return The string representation of this `UUID`
     * @see .toString
     */
    override fun toString(): String {
        return toString(false)
    }

    /**
     * Returns the string representation of this `UUID`.
     *
     *
     *
     * The string representation of a UUID is described by this BNF:
     *
     * <pre>
     * `UUID                   = <time_low>-<time_mid>-<time_high_and_version>-<variant_and_sequence>-<node> time_low               = 4*<hexOctet> time_mid               = 2*<hexOctet> time_high_and_version  = 2*<hexOctet> variant_and_sequence   = 2*<hexOctet> node                   = 6*<hexOctet> hexOctet               = <hexDigit><hexDigit> hexDigit               = [0-9a-fA-F] `
    </pre> *
     *
     *
     *
     * @param isSimple Whether to use simple mode, simple mode is UUID string without '-'
     * @return The string representation of this `UUID`
     */
    fun toString(isSimple: Boolean): String {
        val builder = StringBuilder(if (isSimple) 32 else 36)
        // time_low
        builder.append(digits(this.mostSignificantBits shr 32, 8))
        if (false == isSimple) {
            builder.append('-')
        }
        // time_mid
        builder.append(digits(this.mostSignificantBits shr 16, 4))
        if (false == isSimple) {
            builder.append('-')
        }
        // time_high_and_version
        builder.append(digits(this.mostSignificantBits, 4))
        if (false == isSimple) {
            builder.append('-')
        }
        // variant_and_sequence
        builder.append(digits(this.leastSignificantBits shr 48, 4))
        if (false == isSimple) {
            builder.append('-')
        }
        // node
        builder.append(digits(this.leastSignificantBits, 12))

        return builder.toString()
    }

    /**
     * Returns the hash code of this UUID.
     *
     * @return The hash code value of this UUID.
     */
    override fun hashCode(): Int {
        val hilo = this.mostSignificantBits xor this.leastSignificantBits
        return ((hilo shr 32).toInt()) xor hilo.toInt()
    }

    /**
     * Compares this object with the specified object.
     *
     *
     * The result is `true` if and only if the argument is not `null`, is a UUID object, has the same variant as this UUID, and contains the same values (bit for bit identical).
     *
     * @param obj The object to compare with
     *
     * @return `true` if the objects are the same, `false` otherwise
     */
    override fun equals(obj: Any?): Boolean {
        if ((null == obj) || (obj.javaClass != UUID::class.java)) {
            return false
        }
        val id = obj as UUID
        return (this.mostSignificantBits == id.mostSignificantBits && this.leastSignificantBits == id.leastSignificantBits)
    }

    // Comparison Operations
    /**
     * Compares this UUID with the specified UUID.
     *
     *
     *
     * If two UUIDs are different, and the first UUID's most significant field is greater than the second UUID's corresponding field, then the first UUID is greater than the second UUID.
     *
     * @param `val` UUID to compare with this UUID
     *
     * @return -1, 0, or 1 if this UUID is less than, equal to, or greater than val respectively.
     */
    override fun compareTo(`val`: UUID): Int {
        // The ordering is intentionally set up so that the UUIDs
        // can simply be numerically compared as two numbers
        return (if (this.mostSignificantBits < `val`.mostSignificantBits) -1 else  //
            (if (this.mostSignificantBits > `val`.mostSignificantBits) 1 else  //
                (if (this.leastSignificantBits < `val`.leastSignificantBits) -1 else  //
                    (if (this.leastSignificantBits > `val`.leastSignificantBits) 1 else  //
                        0))))
    }

    /**
     * Check if this is a time-based version UUID
     */
    private fun checkTimeBase() {
        if (version() != 1) {
            throw UnsupportedOperationException("Not a time-based UUID")
        }
    }

    companion object {
        private val serialVersionUID = -1185015143654744140L

        /**
         * Static factory to get a type 4 (pseudo-randomly generated) UUID. Uses a cryptographically strong local thread pseudo-random number generator to generate this UUID.
         *
         * @return A randomly generated `UUID`
         */
        fun fastUUID(): UUID {
            return randomUUID(false)
        }

        /**
         * Static factory to get a type 4 (pseudo-randomly generated) UUID. Uses a cryptographically strong pseudo-random number generator to generate this UUID.
         *
         * @param isSecure Whether to use [SecureRandom] if true can get more secure random code, otherwise can get better performance
         * @return A randomly generated `UUID`
         */

        /**
         * Static factory to get a type 4 (pseudo-randomly generated) UUID. Uses a cryptographically strong pseudo-random number generator to generate this UUID.
         *
         * @return A randomly generated `UUID`
         */
        @JvmOverloads
        fun randomUUID(isSecure: Boolean = true): UUID {
            val ng: Random = if (isSecure) Holder.numberGenerator else random

            val randomBytes = ByteArray(16)
            ng.nextBytes(randomBytes)
            randomBytes[6] = (randomBytes[6].toInt() and 0x0f).toByte() /* clear version */
            randomBytes[6] = (randomBytes[6].toInt() or 0x40).toByte() /* set to version 4 */
            randomBytes[8] = (randomBytes[8].toInt() and 0x3f).toByte() /* clear variant */
            randomBytes[8] = (randomBytes[8].toInt() or 0x80).toByte() /* set to IETF variant */
            return UUID(randomBytes)
        }

        /**
         * Static factory to get a type 3 (name-based) UUID based on the specified byte array.
         *
         * @param name Byte array used to construct the UUID.
         *
         * @return A `UUID` generated from the specified array
         */
        fun nameUUIDFromBytes(name: ByteArray?): UUID {
            val md: MessageDigest
            try {
                md = MessageDigest.getInstance("MD5")
            } catch (nsae: NoSuchAlgorithmException) {
                throw InternalError("MD5 not supported")
            }
            val md5Bytes = md.digest(name)
            md5Bytes[6] = (md5Bytes[6].toInt() and 0x0f).toByte() /* clear version */
            md5Bytes[6] = (md5Bytes[6].toInt() or 0x30).toByte() /* set to version 3 */
            md5Bytes[8] = (md5Bytes[8].toInt() and 0x3f).toByte() /* clear variant */
            md5Bytes[8] = (md5Bytes[8].toInt() or 0x80).toByte() /* set to IETF variant */
            return UUID(md5Bytes)
        }

        /**
         * Creates a `UUID` from the string standard representation as described in the [.toString] method.
         *
         * @param name String that specifies a `UUID`
         * @return A `UUID` with the specified value
         * @throws IllegalArgumentException If name does not conform to the string representation as described in [.toString]
         */
        fun fromString(name: String): UUID {
            val components: Array<String?> = name.split("-".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            require(components.size == 5) { "Invalid UUID string: " + name }
            for (i in 0..4) {
                components[i] = "0x" + components[i]
            }

            var mostSigBits = java.lang.Long.decode(components[0])
            mostSigBits = mostSigBits shl 16
            mostSigBits = mostSigBits or java.lang.Long.decode(components[1])
            mostSigBits = mostSigBits shl 16
            mostSigBits = mostSigBits or java.lang.Long.decode(components[2])

            var leastSigBits = java.lang.Long.decode(components[3])
            leastSigBits = leastSigBits shl 48
            leastSigBits = leastSigBits or java.lang.Long.decode(components[4])

            return UUID(mostSigBits, leastSigBits)
        }

        // -------------------------------------------------------------------------------------------------------------------
        // Private method start
        /**
         * Returns the hex value for the specified number
         *
         * @param `val` Value
         * @param digits Bits
         * @return Value
         */
        private fun digits(`val`: Long, digits: Int): String {
            val hi = 1L shl (digits * 4)
            return java.lang.Long.toHexString(hi or (`val` and (hi - 1))).substring(1)
        }

        val secureRandom: SecureRandom
            /**
             * Get [SecureRandom], a class that provides a cryptographically strong random number generator (RNG)
             *
             * @return [SecureRandom]
             */
            get() {
                try {
                    return SecureRandom.getInstance("SHA1PRNG")
                } catch (e: NoSuchAlgorithmException) {
                    throw UtilException(e)
                }
            }

        val random: ThreadLocalRandom
            /**
             * Get random number generator object<br></br>
             * ThreadLocalRandom provides concurrent random number generation after JDK 7, which can solve competition contention among multiple threads.
             *
             * @return [ThreadLocalRandom]
             */
            get() = ThreadLocalRandom.current()
    }
}
