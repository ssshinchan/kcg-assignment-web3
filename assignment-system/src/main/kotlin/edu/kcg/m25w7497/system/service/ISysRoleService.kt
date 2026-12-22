package edu.kcg.m25w7497.system.service

import edu.kcg.m25w7497.common.core.domain.entity.SysRole
import org.springframework.data.domain.Page

/**
 * Role service layer
 *
 */
interface ISysRoleService {
    /**
     * Query role data by condition with pagination
     *
     * @param role Role information
     * @return Role data collection information
     */
    fun findPage(role: SysRole?): Page<SysRole?>?

    fun selectRoleList(role: SysRole?): MutableList<SysRole?>?

    /**
     * Query role by user ID
     *
     * @param userId User ID
     * @return Permission list
     */
    fun selectRolePermissionByUserId(userId: Long?): MutableSet<String?>?

    /**
     * Query all roles
     *
     * @return Role list
     */
    fun selectRoleAll(): MutableList<SysRole?>?

    /**
     * Get role selection list by user ID
     *
     * @param userId User ID
     * @return Selected role ID list
     */
    fun selectRoleListByUserId(userId: Long?): MutableList<Long?>?

    /**
     * Query role by role ID
     *
     * @param roleId Role ID
     * @return Role object information
     */
    fun selectRoleById(roleId: Long?): SysRole?

    /**
     * Verify if role name is unique
     *
     * @param role Role information
     * @return Result
     */
    fun checkRoleNameUnique(role: SysRole?): String?

    /**
     * Verify if role permission is unique
     *
     * @param role Role information
     * @return Result
     */
    fun checkRoleKeyUnique(role: SysRole?): String?

    /**
     * Verify if role is allowed to operate
     *
     * @param role Role information
     */
    fun checkRoleAllowed(role: SysRole?)

    /**
     * Query role usage count by role ID
     *
     * @param roleId Role ID
     * @return Result
     */
    fun countUserRoleByRoleId(roleId: Long?): Int

    /**
     * Add and save role information
     *
     * @param role Role information
     * @return Result
     */
    fun insertRole(role: SysRole?): Int

    /**
     * Update and save role information
     *
     * @param role Role information
     * @return Result
     */
    fun updateRole(role: SysRole?): Int

    /**
     * Update role status
     *
     * @param role Role information
     * @return Result
     */
    fun updateRoleStatus(role: SysRole?): Int

    /**
     * Update data permission information
     *
     * @param role Role information
     * @return Result
     */
    fun authDataScope(role: SysRole?): Int

    /**
     * Delete role by role ID
     *
     * @param roleId Role ID
     * @return Result
     */
    fun deleteRoleById(roleId: Long?): Int

    /**
     * Batch delete role information
     *
     * @param roleIds Role IDs to delete
     * @return Result
     */
    fun deleteRoleByIds(roleIds: Array<Long?>?): Int
}
