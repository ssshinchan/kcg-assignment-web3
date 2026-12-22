package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.system.dto.SysUserOnline
import edu.kcg.m25w7497.system.service.ISysUserOnlineService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Online user service layer processing
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysUserOnlineServiceImpl : ISysUserOnlineService {
    /**
     * Query information by login address
     *
     * @param ipaddr Login address
     * @param user   User information
     * @return Online user information
     */
    override fun selectOnlineByIpaddr(ipaddr: String?, user: LoginUser?): SysUserOnline? {
        if (user != null && ipaddr == user.ipaddr) {
            return loginUserToUserOnline(user)
        }
        return null
    }

    /**
     * Query information by user name
     *
     * @param userName User name
     * @param user     User information
     * @return Online user information
     */
    override fun selectOnlineByUserName(userName: String?, user: LoginUser?): SysUserOnline? {
        if (user != null && userName == user.getUsername()) {
            return loginUserToUserOnline(user)
        }
        return null
    }

    /**
     * Query information by login address/user name
     *
     * @param ipaddr   Login address
     * @param userName User name
     * @param user     User information
     * @return Online user information
     */
    override fun selectOnlineByInfo(ipaddr: String?, userName: String?, user: LoginUser?): SysUserOnline? {
        if (user != null && ipaddr == user.ipaddr && userName == user.getUsername()) {
            return loginUserToUserOnline(user)
        }
        return null
    }

    /**
     * Set online user information
     *
     * @param user User information
     * @return Online user
     */
    override fun loginUserToUserOnline(user: LoginUser?): SysUserOnline? {
        if (isNull(user) || isNull(user!!.user)) {
            return null
        }
        val sysUserOnline = SysUserOnline()
        sysUserOnline.tokenId = user.token
        sysUserOnline.userName = user.getUsername()
        sysUserOnline.ipaddr = user.ipaddr
        sysUserOnline.loginLocation = user.loginLocation
        sysUserOnline.browser = user.browser
        sysUserOnline.os = user.os
        sysUserOnline.loginTime = user.loginTime
        if (isNotNull(user.user!!.dept)) {
            sysUserOnline.deptName = user.user!!.dept!!.deptName
        }
        return sysUserOnline
    }
}
