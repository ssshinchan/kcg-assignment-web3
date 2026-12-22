package edu.kcg.m25w7497.framework.config

import com.google.code.kaptcha.Constants
import com.google.code.kaptcha.impl.DefaultKaptcha
import com.google.code.kaptcha.util.Config
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.util.*

/**
 * Captcha configuration
 *
 */
@Configuration
class CaptchaConfig {
    @get:Bean(name = ["captchaProducer"])
    val kaptchaBean: DefaultKaptcha
        get() {
            val defaultKaptcha = DefaultKaptcha()
            val properties = Properties()
            // Whether has border, default is true, we can set yes or no
            properties.setProperty(Constants.KAPTCHA_BORDER, "yes")
            // Captcha text character color, default is Color.BLACK
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_COLOR, "black")
            // Captcha image width, default is 200
            properties.setProperty(Constants.KAPTCHA_IMAGE_WIDTH, "160")
            // Captcha image height, default is 50
            properties.setProperty(Constants.KAPTCHA_IMAGE_HEIGHT, "60")
            // Captcha text character size, default is 40
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_SIZE, "38")
            // KAPTCHA_SESSION_KEY
            properties.setProperty(Constants.KAPTCHA_SESSION_CONFIG_KEY, "kaptchaCode")
            // Captcha text character length, default is 5
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "4")
            // Captcha text font style, default is new Font("Arial", 1, fontSize), new Font("Courier", 1, fontSize)
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_NAMES, "Arial,Courier")
            // Image style: water ripple com.google.code.kaptcha.impl.WaterRipple, fish eye com.google.code.kaptcha.impl.FishEyeGimpy, shadow com.google.code.kaptcha.impl.ShadowGimpy
            properties.setProperty(Constants.KAPTCHA_OBSCURIFICATOR_IMPL, "com.google.code.kaptcha.impl.ShadowGimpy")
            val config = Config(properties)
            defaultKaptcha.setConfig(config)
            return defaultKaptcha
        }

    @get:Bean(name = ["captchaProducerMath"])
    val kaptchaBeanMath: DefaultKaptcha
        get() {
            val defaultKaptcha = DefaultKaptcha()
            val properties = Properties()
            // Whether has border, default is true, we can set yes or no
            properties.setProperty(Constants.KAPTCHA_BORDER, "yes")
            // Border color, default is Color.BLACK
            properties.setProperty(Constants.KAPTCHA_BORDER_COLOR, "105,179,90")
            // Captcha text character color, default is Color.BLACK
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_COLOR, "blue")
            // Captcha image width, default is 200
            properties.setProperty(Constants.KAPTCHA_IMAGE_WIDTH, "160")
            // Captcha image height, default is 50
            properties.setProperty(Constants.KAPTCHA_IMAGE_HEIGHT, "60")
            // Captcha text character size, default is 40
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_SIZE, "35")
            // KAPTCHA_SESSION_KEY
            properties.setProperty(Constants.KAPTCHA_SESSION_CONFIG_KEY, "kaptchaCodeMath")
            // Captcha text generator
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_IMPL, "edu.kcg.m25w7497.framework.config.KaptchaTextCreator")
            // Captcha text character spacing, default is 2
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_CHAR_SPACE, "3")
            // Captcha text character length, default is 5
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "6")
            // Captcha text font style, default is new Font("Arial", 1, fontSize), new Font("Courier", 1, fontSize)
            properties.setProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_NAMES, "Arial,Courier")
            // Captcha noise color, default is Color.BLACK
            properties.setProperty(Constants.KAPTCHA_NOISE_COLOR, "white")
            // Interference implementation class
            properties.setProperty(Constants.KAPTCHA_NOISE_IMPL, "com.google.code.kaptcha.impl.NoNoise")
            // Image style: water ripple com.google.code.kaptcha.impl.WaterRipple, fish eye com.google.code.kaptcha.impl.FishEyeGimpy, shadow com.google.code.kaptcha.impl.ShadowGimpy
            properties.setProperty(Constants.KAPTCHA_OBSCURIFICATOR_IMPL, "com.google.code.kaptcha.impl.ShadowGimpy")
            val config = Config(properties)
            defaultKaptcha.setConfig(config)
            return defaultKaptcha
        }
}
