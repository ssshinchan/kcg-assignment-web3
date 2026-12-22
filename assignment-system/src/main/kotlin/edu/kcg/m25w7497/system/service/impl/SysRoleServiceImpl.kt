package edu.kcg.m25w7497.system.service.impl

import edu.kcg.m25w7497.common.annotation.DataScope
import edu.kcg.m25w7497.common.constant.UserConstants
import edu.kcg.m25w7497.common.core.domain.entity.SysRole
import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import edu.kcg.m25w7497.common.utils.code.CommonBizCode
import edu.kcg.m25w7497.common.utils.spring.SpringUtils
import edu.kcg.m25w7497.system.dao.SysRoleDao
import edu.kcg.m25w7497.system.dao.SysRoleDeptDao
import edu.kcg.m25w7497.system.dao.SysRoleMenuDao
import edu.kcg.m25w7497.system.dao.SysUserRoleDao
import edu.kcg.m25w7497.system.domain.SysRoleDept
import edu.kcg.m25w7497.system.domain.SysRoleMenu
import edu.kcg.m25w7497.system.service.ISysRoleService
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.jdbc.core.BatchPreparedStatementSetter
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.sql.PreparedStatement
import java.sql.SQLException
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.function.Function
import java.util.function.Supplier
import javax.persistence.EntityManager

/**
 * Role service layer processing
 *
 * @since 1.0  2020-12-12
 */
@Transactional(readOnly = true)
@Service
class SysRoleServiceImpl : ISysRoleService {
    companion object {
        private val log = LoggerFactory.getLogger(SysRoleServiceImpl::class.java)
    }
    @Qualifier("microSvcExecutor")
    @Autowired
    private val executorService: ExecutorService? = null

    @Autowired
    private val roleDao: SysRoleDao? = null

    @Autowired
    private val roleMenuDao: SysRoleMenuDao? = null

    @Autowired
    private val userRoleDao: SysUserRoleDao? = null

    @Autowired
    private val roleDeptDao: SysRoleDeptDao? = null

    @Autowired
    private val entityManager: EntityManager? = null


    /**
     * Query role data by condition with pagination
     *
     * @param req Role information
     * @return Role data collection information
     */
    @DataScope(deptAlias = "d")
    override fun findPage(req: SysRole?): Page<SysRole?>? {
        val pageReq = buildPageRequest()
        val page = roleDao!!.findMixPage(req, PageRequest.of(pageReq.pageNum!! - 1, pageReq.pageSize!!))
        return page
    }

    override fun selectRoleList(role: SysRole?): MutableList<SysRole?>? {
        return roleDao!!.findAll()
    }


    /**
     * Query permissions by user ID
     *
     * @param userId User ID
     * @return Permission list
     */
    override fun selectRolePermissionByUserId(userId: Long?): MutableSet<String?>? {
        val perms: MutableList<SysRole?>? = roleDao!!.findRolePermissionByUserId(userId)
        val permsSet: MutableSet<String?> = HashSet<String?>()
        if (perms != null) {
            for (perm in perms) {
                if (isNotNull(perm)) {
                    permsSet.addAll(
                        Arrays.asList<String>(
                            *perm!!.roleKey!!.trim { it <= ' ' }.split(",".toRegex())
                        .dropLastWhile { it.isEmpty() }.toTypedArray()
                    )
                    )
                }
            }
        }
        return permsSet
    }

    /**
     * Query all roles
     *
     * @return Role list
     */
    override fun selectRoleAll(): MutableList<SysRole?>? {
        return SpringUtils.getAopProxy(this)!!.selectRoleList(SysRole())
    }

    /**
     * Get role selection list by user ID
     *
     * @param userId User ID
     * @return Selected role ID list
     */
    override fun selectRoleListByUserId(userId: Long?): MutableList<Long?>? {
        return roleDao!!.findRoleListByUserId(userId)?.map { it }?.toMutableList()
    }

    /**
     * Query role by role ID
     *
     * @param roleId Role ID
     * @return Role object information
     */
    override fun selectRoleById(roleId: Long?): SysRole? {
        return roleDao!!.findById(roleId).orElse(SysRole())
    }

    /**
     * Verify if role name is unique
     *
     * @param role Role information
     * @return Result
     */
    override fun checkRoleNameUnique(role: SysRole?): String? {
        if (role == null) return UserConstants.UNIQUE
        val roleId = if (isNull(role.roleId)) -1L else role.roleId
        val roles = roleDao!!.findByRoleName(role.roleName)

        if (!roles!!.isEmpty() && roles[0]!!.roleId != roleId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Verify if role permission is unique
     *
     * @param role Role information
     * @return Result
     */
    override fun checkRoleKeyUnique(role: SysRole?): String? {
        if (role == null) return UserConstants.UNIQUE
        val roleId = if (isNull(role.roleId)) -1L else role.roleId
        val roles = roleDao!!.findByRoleKey(role.roleKey)
        if (!roles!!.isEmpty() && roles[0]!!.roleId != roleId) {
            return UserConstants.NOT_UNIQUE
        }
        return UserConstants.UNIQUE
    }

    /**
     * Verify if role is allowed to operate
     *
     * @param role Role information
     */
    override fun checkRoleAllowed(role: SysRole?) {
        if (role != null && isNotNull(role.roleId) && role.isAdmin) {
            throw CustomException("Operation on super administrator role is not allowed")
        }
    }

    /**
     * Query role usage count by role ID
     *
     * @param roleId Role ID
     * @return Result
     */
    override fun countUserRoleByRoleId(roleId: Long?): Int {
        return userRoleDao!!.countUserRoleByRoleId(roleId)!!
    }

    /**
     * Add and save role information
     *
     * @param role Role information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun insertRole(role: SysRole?): Int {
        if (role == null) return BusinessBizCode.OPTION_SUCCESS.code
        // Add role information
        role.createTime = Date()
        role.delFlag = CommonBizCode.DelFlag.NO.getCode()
        roleDao!!.save<SysRole?>(role)
        return insertRoleMenu(role)
    }

    /**
     * Update and save role information
     *
     * @param role Role information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateRole(role: SysRole?): Int {
        // Update role information
        roleDao!!.save<SysRole?>(role)
        // Delete role-menu association
        val byRoleId = roleMenuDao!!.findByRoleId(role!!.roleId)
        if (!byRoleId!!.isEmpty()) {
            roleMenuDao.deleteInBatch(byRoleId)
        }
        return insertRoleMenu(role)
    }

    /**
     * Update role status
     *
     * @param role Role information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun updateRoleStatus(role: SysRole?): Int {
        if (role == null) return BusinessBizCode.OPTION_SUCCESS.code
        val sysRole = roleDao!!.findById(role.roleId).get()
        sysRole.status = role.status
        sysRole.updateBy = role.updateBy
        sysRole.updateTime = Date()
        roleDao.save<SysRole?>(sysRole)
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Update data permission information
     *
     * @param role Role information
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun authDataScope(role: SysRole?): Int {
        // Update role information
        roleDao!!.save<SysRole?>(role)
        // Delete role-department association
        val existRoleDept = roleDeptDao!!.findByRoleId(role!!.roleId)
        if (!existRoleDept!!.isEmpty()) {
            roleDeptDao.deleteInBatch(existRoleDept)
        }
        // Add role and department information (data permission)
        return insertRoleDept(role)
    }

    /**
     * Add role menu information
     *
     * @param role Role object
     */
    @Transactional(rollbackFor = [Exception::class])
    fun insertRoleMenu(role: SysRole): Int {
        // Add user and role association
        val list: MutableList<SysRoleMenu?> = ArrayList<SysRoleMenu?>()
        for (menuId in role.menuIds!!) {
            val rm = SysRoleMenu()
            rm.roleId = role.roleId
            rm.menuId = menuId
            list.add(rm)
        }
        if (list.size > 0) {
            roleMenuDao!!.saveAll<SysRoleMenu?>(list)
            //TODO Batch save slow SQL, needs processing
//            Function<Object, Object> saveFunction = bean -> roleMenuDao.save((SysRoleMenu) bean);
//            batchSave(list, saveFunction, executorService);
//            batchSave2(list);
//            batchInsertIk(list);
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    @Autowired
    var jdbcTemplate: JdbcTemplate? = null

    fun batchInsertIk(ikList: MutableList<SysRoleMenu?>): Int {
        val sql = "insert into sys_role_dept(role_id, dept_id) values(?,?)"
        jdbcTemplate!!.batchUpdate(sql, object : BatchPreparedStatementSetter {
            @Throws(SQLException::class)
            override fun setValues(ps: PreparedStatement, i: Int) {
                val roleId = ikList.get(i)!!.roleId
                val menuId = ikList.get(i)!!.menuId
                ps.setLong(1, roleId!!)
                ps.setLong(2, menuId!!)
            }

            override fun getBatchSize(): Int {
                return ikList.size
            }
        })
        return 0
    }

    private fun batchSave(
        rows: MutableList<SysRoleMenu?>,
        rowFunction: Function<Any?, Any?>,
        excelExecutor: ExecutorService?
    ) {
        val rowFutureFunction: Function<Any?, CompletableFuture<*>?> = Function { row: Any? ->
            CompletableFuture.supplyAsync<Any?>(
                Supplier { rowFunction.apply(row) },
                excelExecutor
            )
        }
        val futures = rows.stream().map<CompletableFuture<*>?> { t: SysRoleMenu? -> rowFutureFunction.apply(t) }
            .toArray<CompletableFuture<*>?> { size: Int -> arrayOfNulls<CompletableFuture<*>>(size) }
        CompletableFuture.allOf(*futures).join()
    }

    fun batchSave2(list: MutableList<SysRoleMenu?>) {
        var j = 0
        for (entity in list) {
            //TODO Validate data legitimacy
            entityManager!!.persist(entity)
            j++
            if (j % 50 == 0 || j == list.size) {
                try {
                    entityManager.flush()
                } catch (e: Exception) {
                    log.error("fail", e)
                } finally {
                    entityManager.clear()
                }
            }
        }
    }


    /**
     * Add role department information (data permission)
     *
     * @param role Role object
     */
    @Transactional(rollbackFor = [Exception::class])
    fun insertRoleDept(role: SysRole): Int {
        // Add role and department (data permission) association
        val list: MutableList<SysRoleDept?> = ArrayList<SysRoleDept?>()
        for (deptId in role.deptIds!!) {
            val rd = SysRoleDept()
            rd.roleId = role.roleId
            rd.deptId = deptId
            list.add(rd)
        }
        if (list.size > 0) {
            roleDeptDao!!.saveAll<SysRoleDept?>(list)
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Delete role by role ID
     *
     * @param roleId Role ID
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteRoleById(roleId: Long?): Int {
        // Delete role-menu association
        val byRoleId = roleMenuDao!!.findByRoleId(roleId)
        if (!byRoleId!!.isEmpty()) {
            roleMenuDao.deleteInBatch(byRoleId)
        }
        // Delete role-department association
        val existsRoleDept = roleDeptDao!!.findByRoleId(roleId)
        if (!existsRoleDept!!.isEmpty()) {
            roleDeptDao.deleteInBatch(existsRoleDept)
        }
        if (roleDao!!.existsById(roleId)) {
            roleDao.deleteByRoleId(roleId)
        }
        return BusinessBizCode.OPTION_SUCCESS.code
    }

    /**
     * Batch delete role information
     *
     * @param roleIds Role IDs to delete
     * @return Result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteRoleByIds(roleIds: Array<Long?>?): Int {
        if (roleIds == null) return BusinessBizCode.OPTION_SUCCESS.code
        for (roleId in roleIds) {
            checkRoleAllowed(SysRole(roleId))
            val role = selectRoleById(roleId)
            if (countUserRoleByRoleId(roleId) > 0) {
                throw CustomException(String.format("%1\$s has been assigned, cannot be deleted", role?.roleName))
            }
        }
        // Delete role-menu association
        roleMenuDao!!.deleteByRoleIdIn(Arrays.asList<Long?>(*roleIds))
        // Delete role-department association
        roleDeptDao!!.deleteByRoleIdIn(Arrays.asList<Long?>(*roleIds))
        roleDao!!.deleteByRoleIdIn(Arrays.asList<Long?>(*roleIds))
        return BusinessBizCode.OPTION_SUCCESS.code
    }
}
