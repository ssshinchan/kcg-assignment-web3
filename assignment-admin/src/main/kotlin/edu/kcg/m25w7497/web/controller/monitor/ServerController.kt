package edu.kcg.m25w7497.web.controller.monitor

import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.framework.web.domain.Server
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Server monitoring
 *
 */
@RestController
@RequestMapping("/monitor/server")
class ServerController {
    @get:Throws(Exception::class)
    @get:GetMapping
    @get:PreAuthorize("@ss.hasPermi('monitor:server:list')")
    val info: AjaxResult
        get() {
            val server = Server()
            server.copyTo()
            return success(server)
        }
}
