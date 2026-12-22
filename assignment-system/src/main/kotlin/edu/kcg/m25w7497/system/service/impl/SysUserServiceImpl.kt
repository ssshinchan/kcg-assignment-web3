package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.annotation.DataScope
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.utils.SecurityUtils.encryptPassword
import edu.kcg.m25w7497.common.utils.SecurityUtils.username
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.code.CommonBizCode
import edu.kcg.m25w7497.system.dao.*
import edu.kcg.m25w7497.system.domain.SysUserPost
import edu.kcg.m25w7497.system.domain.SysUserRole
import edu.kcg.m25w7497.system.service.ISysConfigService
import edu.kcg.m25w7497.system.service.ISysUserService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import java.util.stream.Collectors

/**
 * User service layer processing
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysUserServiceImpl : ISysUserService {
    @Autowired
    private val userDao: SysUserDao? = null

    @Autowired
    private val roleDao: SysRoleDao? = null

    @Autowired
    private val postDao: SysPostDao? = null

    @Autowired
    private val userRoleDao: SysUserRoleDao? = null

    @Autowired
    private val userPostDao: SysUserPostDao? = null

    @Autowired
    private val deptDao: SysDeptDao? = null

    @Autowired
    private val configService: ISysConfigService? = null

    companion object {
        private val log = LoggerFactory.getLogger(SysUserServiceImpl::class.java)
    }

    /**
     * Query user list by condition with pagination
     *
     * @param user User information
     * @return User information collection information
     */
    @DataScope(deptAlias = "d", userAlias = "u")
    override fun selectUserList(user: SysUser?): Page<SysUser?>? {
        val pageReq = buildPageRequest()
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return null
        }
        val pageNum = pageReq.pageNum
        val pageSize = pageReq.pageSize
        if (pageNum == null || pageSize == null) {
            log.error("Page request parameters are null")
            return null
        }
        val mixPage = userDao.findMixPage(user, PageRequest.of(pageNum - 1, pageSize))
        return mixPage
    }

    /**
     * Query user by user name
     *
     * @param userName User name
     * @return User object information
     */
    override fun selectUserByUserName(userName: String?): SysUser? {
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return null
        }
        val userOptional = userDao.findByUserName(userName)
        if (!userOptional.isPresent) {
            return null
        }
        val sysUser = formatUser(userOptional.get())
        return sysUser
    }

    private fun formatUser(sysUser: SysUser): SysUser {
        if (userRoleDao == null || roleDao == null || deptDao == null || userPostDao == null) {
            log.error("One or more DAOs are not properly injected")
            return sysUser
        }

        val userRoles = userRoleDao.findByUserId(sysUser.userId)
        if (!userRoles.isNullOrEmpty()) {
            val roleIds = userRoles.stream().map<Long?> { r: SysUserRole? -> r?.roleId }.filter { it != null }.collect(Collectors.toList())
            val sysRoles = roleDao.findByRoleIdIn(roleIds)
            sysUser.roleIds = roleIds.toTypedArray()
            sysUser.roles = sysRoles?.filterNotNull()?.toMutableList() ?: mutableListOf()
        }
        // Only query dept if deptId is not null
        if (sysUser.deptId != null) {
            val deptOptional: Optional<SysDept?> = deptDao.findById(sysUser.deptId)
            sysUser.dept = deptOptional.orElse(null)
        } else {
            sysUser.dept = null
        }
        val sysUserPosts = userPostDao.findByUserId(sysUser.userId)
        if (!sysUserPosts.isNullOrEmpty()) {
            val postIds = sysUserPosts.stream().map<Long> { p: SysUserPost? -> p?.postId ?: 0L }
                .filter { it != 0L }.collect(Collectors.toList()).toTypedArray()
            sysUser.postIds = postIds
        }
        return sysUser
    }

    /**
     * Query user by user ID
     *
     * @param userId User ID
     * @return User object information
     */
    override fun selectUserById(userId: Long?): SysUser? {
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return null
        }
        val userOptional: Optional<SysUser?> = userDao.findById(userId)
        if (!userOptional.isPresent) {
            return null
        }
        val sysUser = formatUser(userOptional.get()!!)
        return sysUser
    }

    /**
     * Query user role group
     *
     * @param userName User name
     * @return Result
     */
    override fun selectUserRoleGroup(userName: String?): String? {
        if (roleDao == null) {
            log.error("RoleDao is not properly injected")
            return null
        }
        val list = roleDao.findRolesByUserName(userName)
        val idsStr = StringBuffer()
        for (role in list) {
            idsStr.append(role.roleName).append(",")
        }
        if (isNotEmpty(idsStr.toString())) {
            return idsStr.substring(0, idsStr.length - 1)
        }
        return idsStr.toString()
    }

    /**
     * Query user post group
     *
     * @param userName User name
     * @return Result
     */
    override fun selectUserPostGroup(userName: String?): String? {
        if (postDao == null) {
            log.error("PostDao is not properly injected")
            return null
        }
        val list = postDao.findPostsByUserName(userName)
        val idsStr = StringBuffer()
        for (post in list) {
            idsStr.append(post.postName).append(",")
        }
        if (isNotEmpty(idsStr.toString())) {
            return idsStr.substring(0, idsStr.length - 1)
        }
        return idsStr.toString()
    }

    /**
     * Verify if user name is unique
     *
     * @param userName User name
     * @return Result
     */
    override fun checkUserNameUnique(userName: String?): String? {
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return UserConstants.NOT_UNIQUE
        }
        val optionalSysUser = userDao.findByUserName(userName)
        if (optionalSysUser.isPresent) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Verify if user name is unique
     *
     * @param user User information
     * @return
     */
    override fun checkPhoneUnique(user: SysUser?): String? {
        if (user == null) return UserConstants.UNIQUE
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return UserConstants.NOT_UNIQUE
        }
        val userId = if (isNull(user.userId)) -1L else user.userId
        val userOptional = userDao.findByPhonenumber(user.phonenumber)
        if (userOptional.isPresent && userOptional.get()?.userId != userId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Verify if email is unique
     *
     * @param user User information
     * @return
     */
    override fun checkEmailUnique(user: SysUser?): String? {
        if (user == null) return UserConstants.UNIQUE
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return UserConstants.NOT_UNIQUE
        }
        val userId = if (isNull(user.userId)) -1L else user.userId
        val userOptional = userDao.findByEmail(user.email)
        if (userOptional.isPresent && userOptional.get()?.userId != userId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Verify if user is allowed to operate
     *
     * @param user User information
     */
    override fun checkUserAllowed(user: SysUser?) {
        if (user != null && isNotNull(user.userId) && user.isAdmin) {
            throw CustomException("Operation on super administrator user is not allowed")
        }
    }

    /**
     * Add and save user information
     *
     * @param user User information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertUser(user: SysUser?): Int {
        if (user == null) return BusinessBizCode.OPTION_SUCCESS.code
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        // Add user information
        user.delFlag = CommonBizCode.DelFlag.NO.getCode()
        user.createTime = Date()
        user.createBy = username
        userDao.save<SysUser?>(user)
        // Add user-post association
        insertUserPost(user)
        // Add user and role association
        insertUserRole(user)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update and save user information
     *
     * @param user User information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateUser(user: SysUser?): Int {
        if (user == null) return BusinessBizCode.OPTION_SUCCESS.code
        if (userDao == null || userRoleDao == null || userPostDao == null) {
            log.error("One or more DAOs are not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        val userId = user.userId
        // Delete user-role association
        userRoleDao.deleteByUserId(userId)
        // Add user and role association
        insertUserRole(user)
        // Delete user-post association
        userPostDao.deleteByUserId(userId)
        // Add user-post association management
        insertUserPost(user)
        val userOptional: Optional<SysUser?> = userDao.findById(user.userId)
        if (userOptional.isPresent && StringUtils.isBlank(user.password)) {
            user.password = userOptional.get()?.password
        }
        userDao.save<SysUser?>(user)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update user status
     *
     * @param user User information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateUserStatus(user: SysUser?): Int {
        if (user == null) return BusinessBizCode.OPTION_SUCCESS.code
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        val sysUser = userDao.findById(user.userId).orElse(null)
        if (sysUser != null) {
            sysUser.status = user.status
            sysUser.updateBy = user.updateBy
            sysUser.updateTime = user.updateTime
            userDao.save<SysUser?>(sysUser)
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update user basic information
     *
     * @param user User information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateUserProfile(user: SysUser?): Int {
        if (user == null || userDao == null) {
            log.error("User is null or UserDao is not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        userDao.save<SysUser?>(user)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update user avatar
     *
     * @param userName User name
     * @param avatar   Avatar address
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateUserAvatar(userName: String?, avatar: String?): Boolean {
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return false
        }
        return userDao.updateUserAvatar(userName, avatar) ?: 0 > 0
    }

    /**
     * Reset user password
     *
     * @param user User information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun resetPwd(user: SysUser?): Int {
        if (user == null) return BusinessBizCode.OPTION_SUCCESS.code
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        val sysUser = userDao.findById(user.userId).orElse(null)
        if (sysUser != null) {
            sysUser.password = user.password
            sysUser.updateBy = user.updateBy
            sysUser.updateTime = Date()
            userDao.save<SysUser?>(sysUser)
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Reset user password
     *
     * @param userName User name
     * @param password Password
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun resetUserPwd(userName: String?, password: String?): Int {
        if (userDao == null) {
            log.error("UserDao is not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        val sysUser = userDao.findByUserName(userName).orElse(null) ?: return BusinessBizCode.OPTION_SUCCESS.code
        sysUser.password = password
        userDao.save<SysUser?>(sysUser)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Add user role information
     *
     * @param user User object
     */
    @Transactional(rollbackFor = [Exception::class])
    fun insertUserRole(user: SysUser) {
        if (userRoleDao == null) {
            log.error("UserRoleDao is not properly injected")
            return
        }
        val roles = user.roleIds
        if (isNotNull(roles)) {
            // Add user and role association
            val list: MutableList<SysUserRole?> = ArrayList<SysUserRole?>()
            for (roleId in roles!!) {
                val ur = SysUserRole()
                ur.userId = user.userId
                ur.roleId = roleId
                list.add(ur)
            }
            if (list.isNotEmpty()) {
                userRoleDao.saveAll<SysUserRole?>(list)
            }
        }
    }

    /**
     * Add user post information
     *
     * @param user User object
     */
    @Transactional(rollbackFor = [Exception::class])
    fun insertUserPost(user: SysUser) {
        if (userPostDao == null) {
            log.error("UserPostDao is not properly injected")
            return
        }
        val posts = user.postIds
        if (isNotNull(posts)) {
            // Add user-post association management
            val list: MutableList<SysUserPost?> = ArrayList<SysUserPost?>()
            for (postId in posts!!) {
                val up = SysUserPost()
                up.userId = user.userId
                up.postId = postId
                list.add(up)
            }
            if (list.isNotEmpty()) {
                userPostDao.saveAll<SysUserPost?>(list)
            }
        }
    }

    /**
     * Delete user by user ID
     *
     * @param userId User ID
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteUserById(userId: Long?): Int {
        if (userDao == null || userRoleDao == null || userPostDao == null) {
            log.error("One or more DAOs are not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        // Delete user-role association
        userRoleDao.deleteByUserId(userId)
        // Delete user-post table
        userPostDao.deleteByUserId(userId)
        userDao.deleteById(userId)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Batch delete user information
     *
     * @param userIds User IDs to delete
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteUserByIds(userIds: Array<Long?>?): Int {
        if (userIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        if (userDao == null || userRoleDao == null || userPostDao == null) {
            log.error("One or more DAOs are not properly injected")
            return BusinessBizCode.OPTION_SUCCESS.code
        }
        for (userId in userIds) {
            checkUserAllowed(SysUser(userId))
        }
        val userIdList = userIds.toMutableList()
        // Delete user-role association
        userRoleDao.deleteByUserIdIn(userIdList)
        // Delete user-post association
        userPostDao.deleteByUserIdIn(userIdList)
        userDao.deleteByUserIdIn(userIdList)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Import user data
     *
     * @param userList        User data list
     * @param isUpdateSupport Whether to support update, if exists, update data
     * @param operName        Operation user
     * @return Result
     */
    override fun importUser(userList: MutableList<SysUser?>?, isUpdateSupport: Boolean?, operName: String?): String? {
        if (isNull(userList) || userList!!.isEmpty()) {
            throw CustomException("Import user data cannot be empty!")
        }
        if (userDao == null || configService == null) {
            log.error("UserDao or ConfigService is not properly injected")
            throw CustomException("System configuration error!")
        }
        var successNum = 0
        var failureNum = 0
        val successMsg = StringBuilder()
        val failureMsg = StringBuilder()
        val password = configService.selectConfigByKey("sys.user.initPassword")
        for (user in userList) {
            if (user == null) continue
            try {
                // Verify if this user exists
                val userOptional = userDao.findByUserName(user.userName)
                if (!userOptional.isPresent) {
                    user.password = encryptPassword(password)
                    user.createBy = operName
                    this.insertUser(user)
                    successNum++
                    successMsg.append("<br/>$successNum. Account ${user.userName}  imported successfully")
                } else if (isUpdateSupport == true) {
                    user.updateBy = operName
                    this.updateUser(user)
                    successNum++
                    successMsg.append("<br/>$successNum. Account ${user.userName}  updated successfully")
                } else {
                    failureNum++
                    failureMsg.append("<br/>$failureNum. Account ${user.userName}  already exists")
                }
            } catch (e: Exception) {
                failureNum++
                val msg = "<br/>$failureNum. Account ${user.userName}  import failed: "
                failureMsg.append(msg + e.message)
                log.error(msg, e)
            }
        }
        if (failureNum > 0) {
            failureMsg.insert(0, "Sorry, import failed! Total $failureNum  records have incorrect data format, errors as follows:")
            throw CustomException(failureMsg.toString())
        } else {
            successMsg.insert(0, "Congratulations, all data imported successfully! Total $successNum  records, data as follows:")
        }
        return successMsg.toString()
    }
}
