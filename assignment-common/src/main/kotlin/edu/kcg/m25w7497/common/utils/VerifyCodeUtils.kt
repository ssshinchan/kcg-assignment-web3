package edu.kcg.m25w7497.common.utils

import java.awt.Color
import java.awt.Font
import java.awt.Graphics
import java.awt.RenderingHints
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import java.io.IOException
import java.io.OutputStream
import java.security.SecureRandom
import java.util.*
import javax.imageio.ImageIO
import kotlin.math.sin

/**
 * Verification code utility class
 *
 */
object VerifyCodeUtils {
    // Uses Algerian font, if not available on the system, the font needs to be installed. Font only displays uppercase, removed 1,0,i,o characters that are easy to confuse
    const val VERIFY_CODES: String = "123456789ABCDEFGHJKLMNPQRSTUVWXYZ"

    private val random: Random = SecureRandom()

    /**
     * Generate verification code using specified source
     *
     * @param verifySize Verification code length
     * @param sources Verification code character source
     * @return
     */
    /**
     * Generate verification code using system default character source
     *
     * @param verifySize Verification code length
     * @return
     */
    @JvmOverloads
    fun generateVerifyCode(verifySize: Int, sources: String? = VERIFY_CODES): String {
        var sources = sources
        if (sources == null || sources.length == 0) {
            sources = VERIFY_CODES
        }
        val codesLen = sources.length
        val rand = Random(System.currentTimeMillis())
        val verifyCode = StringBuilder(verifySize)
        for (i in 0..<verifySize) {
            verifyCode.append(sources.get(rand.nextInt(codesLen - 1)))
        }
        return verifyCode.toString()
    }

    /**
     * Output specified verification code image stream
     *
     * @param w
     * @param h
     * @param os
     * @param code
     * @throws IOException
     */
    @Throws(IOException::class)
    fun outputImage(w: Int, h: Int, os: OutputStream, code: String) {
        val verifySize = code.length
        val image = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB)
        val rand = Random()
        val g2 = image.createGraphics()
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val colors = arrayOfNulls<Color>(5)
        val colorSpaces = arrayOf<Color?>(
            Color.WHITE, Color.CYAN, Color.GRAY, Color.LIGHT_GRAY, Color.MAGENTA,
            Color.ORANGE, Color.PINK, Color.YELLOW
        )
        val fractions = FloatArray(colors.size)
        for (i in colors.indices) {
            colors[i] = colorSpaces[rand.nextInt(colorSpaces.size)]
            fractions[i] = rand.nextFloat()
        }
        Arrays.sort(fractions)

        g2.setColor(Color.GRAY) // Set border color
        g2.fillRect(0, 0, w, h)

        val c = getRandColor(200, 250)
        g2.setColor(c) // Set background color
        g2.fillRect(0, 2, w, h - 4)

        // Draw interference lines
        val random = Random()
        g2.setColor(getRandColor(160, 200)) // Set line color
        for (i in 0..19) {
            val x = random.nextInt(w - 1)
            val y = random.nextInt(h - 1)
            val xl = random.nextInt(6) + 1
            val yl = random.nextInt(12) + 1
            g2.drawLine(x, y, x + xl + 40, y + yl + 20)
        }

        // Add noise
        val yawpRate = 0.05f // Noise rate
        val area = (yawpRate * w * h).toInt()
        for (i in 0..<area) {
            val x = random.nextInt(w)
            val y = random.nextInt(h)
            val rgb: Int = randomIntColor
            image.setRGB(x, y, rgb)
        }

        shear(g2, w, h, c) // Distort image

        g2.setColor(getRandColor(100, 160))
        val fontSize = h - 4
        val font = Font("Algerian", Font.ITALIC, fontSize)
        g2.setFont(font)
        val chars = code.toCharArray()
        for (i in 0..<verifySize) {
            val affine = AffineTransform()
            affine.setToRotation(
                Math.PI / 4 * rand.nextDouble() * (if (rand.nextBoolean()) 1 else -1),
                ((w / verifySize) * i + fontSize / 2).toDouble(), (h / 2).toDouble()
            )
            g2.setTransform(affine)
            g2.drawChars(chars, i, 1, ((w - 10) / verifySize) * i + 5, h / 2 + fontSize / 2 - 10)
        }

        g2.dispose()
        ImageIO.write(image, "jpg", os)
    }

    private fun getRandColor(fc: Int, bc: Int): Color {
        var fc = fc
        var bc = bc
        if (fc > 255) {
            fc = 255
        }
        if (bc > 255) {
            bc = 255
        }
        val r = fc + random.nextInt(bc - fc)
        val g = fc + random.nextInt(bc - fc)
        val b = fc + random.nextInt(bc - fc)
        return Color(r, g, b)
    }

    private val randomIntColor: Int
        get() {
            val rgb = randomRgb
            var color = 0
            for (c in rgb) {
                color = color shl 8
                color = color or c
            }
            return color
        }

    private val randomRgb: IntArray
        get() {
            val rgb = IntArray(3)
            for (i in 0..2) {
                rgb[i] = random.nextInt(255)
            }
            return rgb
        }

    private fun shear(g: Graphics, w1: Int, h1: Int, color: Color) {
        shearX(g, w1, h1, color)
        shearY(g, w1, h1, color)
    }

    private fun shearX(g: Graphics, w1: Int, h1: Int, color: Color) {
        val period = random.nextInt(2)

        val borderGap = true
        val frames = 1
        val phase = random.nextInt(2)

        for (i in 0..<h1) {
            val d =
                (period shr 1).toDouble() * sin(i.toDouble() / period.toDouble() + (6.2831853071795862 * phase.toDouble()) / frames.toDouble())
            g.copyArea(0, i, w1, 1, d.toInt(), 0)
            if (borderGap) {
                g.setColor(color)
                g.drawLine(d.toInt(), i, 0, i)
                g.drawLine(d.toInt() + w1, i, w1, i)
            }
        }
    }

    private fun shearY(g: Graphics, w1: Int, h1: Int, color: Color) {
        val period = random.nextInt(40) + 10 // 50;

        val borderGap = true
        val frames = 20
        val phase = 7
        for (i in 0..<w1) {
            val d =
                (period shr 1).toDouble() * sin(i.toDouble() / period.toDouble() + (6.2831853071795862 * phase.toDouble()) / frames.toDouble())
            g.copyArea(i, 0, 1, h1, 0, d.toInt())
            if (borderGap) {
                g.setColor(color)
                g.drawLine(i, d.toInt(), i, 0)
                g.drawLine(i, d.toInt() + h1, i, h1)
            }
        }
    }
}
