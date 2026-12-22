package edu.kcg.m25w7497.web.controller.monitor

import edu.kcg.m25w7497.common.annotation.Log
import edu.kcg.m25w7497.common.constant.Constants
import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.core.controller.BaseController
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.domain.AjaxResult.Companion.success
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.core.redis.RedisCache
import edu.kcg.m25w7497.common.enums.BusinessType
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.system.dto.SysUserOnline
import edu.kcg.m25w7497.system.service.ISysUserOnlineService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.util.*

/**
 * Online user monitoring
 *
 */
@RestController
@RequestMapping("/monitor/online")
class SysUserOnlineController : BaseController() {
    @Autowired
    private val userOnlineService: ISysUserOnlineService? = null

    @Autowired
    private val redisCache: RedisCache? = null

    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    @GetMapping("/list")
    fun list(ipaddr: String?, userName: String?): TableDataInfo {
        val keys = redisCache!!.keys(Constants.LOGIN_TOKEN_KEY + "*")
        val userOnlineList: MutableList<SysUserOnline?> = ArrayList<SysUserOnline?>()
        for (key in keys) {
            val user = redisCache.getCacheObject<LoginUser>(key)
            if (isNotEmpty(ipaddr) && isNotEmpty(userName)) {
                if (ipaddr == user!!.ipaddr && userName == user.getUsername()) {
                    userOnlineList.add(userOnlineService!!.selectOnlineByInfo(ipaddr, userName, user))
                }
            } else if (isNotEmpty(ipaddr)) {
                if (ipaddr == user!!.ipaddr) {
                    userOnlineList.add(userOnlineService!!.selectOnlineByIpaddr(ipaddr, user))
                }
            } else if (isNotEmpty(userName) && isNotNull(user!!.user)) {
                if (userName == user.getUsername()) {
                    userOnlineList.add(userOnlineService!!.selectOnlineByUserName(userName, user))
                }
            } else {
                userOnlineList.add(userOnlineService!!.loginUserToUserOnline(user))
            }
        }
        Collections.reverse(userOnlineList)
        userOnlineList.removeAll(mutableSetOf<Any?>(null))
        val rspData = TableDataInfo()
        rspData.code = HttpStatus.SUCCESS
        rspData.msg = "Query successful"
        rspData.rows = userOnlineList
        rspData.total = userOnlineList.size.toLong()
        return rspData
    }


    /**
     * Force logout user
     */
    @PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
    @Log(title = "Online Users", businessType = BusinessType.FORCE)
    @DeleteMapping("/{tokenId}")
    fun forceLogout(@PathVariable tokenId: String): AjaxResult {
        redisCache!!.deleteObject(Constants.LOGIN_TOKEN_KEY + tokenId)
        return success()
    }
}
