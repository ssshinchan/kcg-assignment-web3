package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import org.springframework.data.domain.Page

/**
 * User service layer
 *
 */
interface ISysUserService {
    /**
     * Query user list by condition with pagination
     *
     * @param user User information
     * @return User information collection information
     */
    fun selectUserList(user: SysUser?): Page<SysUser?>?

    /**
     * Query user by user name
     *
     * @param userName User name
     * @return User object information
     */
    fun selectUserByUserName(userName: String?): SysUser?

    /**
     * Query user by user ID
     *
     * @param userId User ID
     * @return User object information
     */
    fun selectUserById(userId: Long?): SysUser?

    /**
     * Query user's role group by user ID
     *
     * @param userName User name
     * @return Result
     */
    fun selectUserRoleGroup(userName: String?): String?

    /**
     * Query user's post group by user ID
     *
     * @param userName User name
     * @return Result
     */
    fun selectUserPostGroup(userName: String?): String?

    /**
     * Verify if user name is unique
     *
     * @param userName User name
     * @return Result
     */
    fun checkUserNameUnique(userName: String?): String?

    /**
     * Verify if phone number is unique
     *
     * @param user User information
     * @return Result
     */
    fun checkPhoneUnique(user: SysUser?): String?

    /**
     * Verify if email is unique
     *
     * @param user User information
     * @return Result
     */
    fun checkEmailUnique(user: SysUser?): String?

    /**
     * Verify if user is allowed to operate
     *
     * @param user User information
     */
    fun checkUserAllowed(user: SysUser?)

    /**
     * Add user information
     *
     * @param user User information
     * @return Result
     */
    fun insertUser(user: SysUser?): Int

    /**
     * Update user information
     *
     * @param user User information
     * @return Result
     */
    fun updateUser(user: SysUser?): Int

    /**
     * Update user status
     *
     * @param user User information
     * @return Result
     */
    fun updateUserStatus(user: SysUser?): Int

    /**
     * Update user basic information
     *
     * @param user User information
     * @return Result
     */
    fun updateUserProfile(user: SysUser?): Int

    /**
     * Update user avatar
     *
     * @param userName User name
     * @param avatar   Avatar address
     * @return Result
     */
    fun updateUserAvatar(userName: String?, avatar: String?): Boolean

    /**
     * Reset user password
     *
     * @param user User information
     * @return Result
     */
    fun resetPwd(user: SysUser?): Int

    /**
     * Reset user password
     *
     * @param userName User name
     * @param password Password
     * @return Result
     */
    fun resetUserPwd(userName: String?, password: String?): Int

    /**
     * Delete user by user ID
     *
     * @param userId User ID
     * @return Result
     */
    fun deleteUserById(userId: Long?): Int

    /**
     * Batch delete user information
     *
     * @param userIds User IDs to delete
     * @return Result
     */
    fun deleteUserByIds(userIds: Array<Long?>?): Int

    /**
     * Import user data
     *
     * @param userList        User data list
     * @param isUpdateSupport Whether to support update, if exists, update data
     * @param operName        Operation user
     * @return Result
     */
    fun importUser(userList: MutableList<SysUser?>?, isUpdateSupport: Boolean?, operName: String?): String?
}
