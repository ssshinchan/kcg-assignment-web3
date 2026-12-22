package edu.kcg.m25w7497.web.controller.common

import com.google.code.kaptcha.Producer
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.error
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.redis.RedisCache
import edu.kcg.m25w7497.common.utils.sign.Base64.encode
import edu.kcg.m25w7497.common.utils.uuid.IdUtils.simpleUUID
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.util.FastByteArrayOutputStream
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.awt.image.BufferedImage
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.annotation.Resource
import javax.imageio.ImageIO

/**
 * Captcha operation handler
 *
 */
@RestController
class CaptchaController {
    @Resource(name = "captchaProducer")
    private val captchaProducer: Producer? = null

    @Resource(name = "captchaProducerMath")
    private val captchaProducerMath: Producer? = null

    @Autowired
    private val redisCache: RedisCache? = null

    // Captcha enabled switch
    @Value("\${assignment.captchaEnabled:true}")
    private val captchaEnabled = false

    // Captcha type
    @Value("\${assignment.captchaType}")
    private val captchaType: String? = null

    @get:GetMapping("/captchaImage")
    val code: AjaxResult
        /**
         * Generate captcha
         */
        get() {
            val ajax = success()
            ajax.put("captchaEnabled", captchaEnabled)

            // If captcha is not enabled, return directly
            if (!captchaEnabled) {
                return ajax
            }

            // Save captcha information
            val uuid = simpleUUID()
            val verifyKey = Constants.CAPTCHA_CODE_KEY + uuid

            val capStr: String?
            var code: String? = null
            var image: BufferedImage? = null

            // Generate captcha
            if ("math" == captchaType) {
                val capText = captchaProducerMath!!.createText()
                capStr = capText.substring(0, capText.lastIndexOf("@"))
                code = capText.substring(capText.lastIndexOf("@") + 1)
                image = captchaProducerMath.createImage(capStr)
            } else if ("char" == captchaType) {
                code = captchaProducer!!.createText()
                capStr = code
                image = captchaProducer.createImage(capStr)
            }

            redisCache!!.setCacheObject(verifyKey, code!!, Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES)
            // Convert stream and write out
            val os = FastByteArrayOutputStream()
            try {
                ImageIO.write(image, "jpg", os)
            } catch (e: IOException) {
                return error(e.message)
            }

            ajax.put("uuid", uuid)
            ajax.put("img", encode(os.toByteArray()))
            return ajax
        }
}
