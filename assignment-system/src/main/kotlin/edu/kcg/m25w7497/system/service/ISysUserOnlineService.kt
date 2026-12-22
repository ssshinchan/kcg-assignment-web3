package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.system.dto.SysUserOnline

/**
 * Online user service layer
 *
 */
interface ISysUserOnlineService {
    /**
     * Query information by login address
     *
     * @param ipaddr Login address
     * @param user   User information
     * @return Online user information
     */
    fun selectOnlineByIpaddr(ipaddr: String?, user: LoginUser?): SysUserOnline?

    /**
     * Query information by user name
     *
     * @param userName User name
     * @param user     User information
     * @return Online user information
     */
    fun selectOnlineByUserName(userName: String?, user: LoginUser?): SysUserOnline?

    /**
     * Query information by login address/user name
     *
     * @param ipaddr   Login address
     * @param userName User name
     * @param user     User information
     * @return Online user information
     */
    fun selectOnlineByInfo(ipaddr: String?, userName: String?, user: LoginUser?): SysUserOnline?

    /**
     * Set online user information
     *
     * @param user User information
     * @return Online user
     */
    fun loginUserToUserOnline(user: LoginUser?): SysUserOnline?
}
