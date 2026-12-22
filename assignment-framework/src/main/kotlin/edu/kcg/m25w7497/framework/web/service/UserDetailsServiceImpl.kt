package edu.kcg.m25w7497.framework.web.service

import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.common.core.domain.model.LoginUser
import edu.kcg.m25w7497.common.enums.UserStatus
import edu.kcg.m25w7497.common.exception.BaseException
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.system.service.ISysUserService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

/**
 * User validation handling
 *
 */
@Service
class UserDetailsServiceImpl : UserDetailsService {
    @Autowired
    private val userService: ISysUserService? = null

    @Autowired
    private val permissionService: SysPermissionService? = null

    @Throws(UsernameNotFoundException::class)
    override fun loadUserByUsername(username: String?): UserDetails {
        val user = userService!!.selectUserByUserName(username)
        if (isNull(user)) {
            log.info("Login user: {} does not exist.", username)
            throw UsernameNotFoundException("Login user: $username does not exist")
        } else if (UserStatus.DELETED.code == user!!.delFlag) {
            log.info("Login user: {} has been deleted.", username)
            throw BaseException("Sorry, your account: $username has been deleted")
        } else if (UserStatus.DISABLE.code == user.status) {
            log.info("Login user: {} has been disabled.", username)
            throw BaseException("Sorry, your account: $username has been disabled")
        }

        return createLoginUser(user)
    }

    fun createLoginUser(user: SysUser): UserDetails {
        return LoginUser(user, permissionService!!.getMenuPermission(user))
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(UserDetailsServiceImpl::class.java)
    }
}
