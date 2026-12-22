package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysMenu
import edu.kcg.m25w7497.common.core.domain.entity.SysRole
import edu.kcg.m25w7497.common.core.dto.SysMenuDto
import edu.kcg.m25w7497.common.core.dto.SysRoleDto
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.bean.BeanUtils
import org.hibernate.query.internal.NativeQueryImpl
import org.hibernate.transform.Transformers
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import java.math.BigInteger
import java.util.stream.Collectors
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext


/**
 * Menu table complex queries
 *
 * @since 1.0  2020-12-11
 */
class SysMenuDaoCustomImpl : SysMenuDaoCustom {
    @PersistenceContext
    private val entityManager: EntityManager? = null

    override fun findMenuListByUserId(menu: SysMenu?): MutableList<SysMenu?>? {
        val sql = StringBuffer()
        val params: MutableList<Any?> = ArrayList<Any?>()
        sql.append(" SELECT  ")
        sql.append("         distinct m.menu_id menuId, m.parent_id parentId, m.menu_name menuName, m.path path, m.component component, m.visible visible, m.status status ")
        sql.append("       , ifnull(m.perms,'') as perms, m.is_frame isFrame, m.is_cache isCache, m.menu_type menuType, m.icon icon, m.order_num orderNum")
        sql.append("       , m.create_by createBy,m.create_time createTime ,m.update_by updateBy,m.update_time updateTime,m.remark remark ")
        sql.append(" FROM sys_menu m ")
        sql.append(" LEFT join sys_role_menu rm on m.menu_id = rm.menu_id ")
        sql.append(" LEFT join sys_user_role ur on rm.role_id = ur.role_id ")
        sql.append(" LEFT join sys_role ro on ur.role_id = ro.role_id ")
        sql.append(" WHERE ur.user_id = ?  ")
        params.add(menu!!.params!!["userId"])
        if (StringUtils.isNotBlank(menu.menuName)) {
            sql.append(" AND menu_name like ? ")
            params.add("%${menu.menuName}%")
        }
        if (StringUtils.isNotBlank(menu.visible)) {
            sql.append(" AND visible = ? ")
            params.add(menu.visible)
        }
        if (StringUtils.isNotBlank(menu.status)) {
            sql.append(" AND status = ? ")
            params.add(menu.status)
        }
        sql.append(" order by m.parent_id, m.order_num ")
        val contentQuery = entityManager!!.createNativeQuery(sql.toString())
        for (i in params.indices) {
            contentQuery.setParameter(i + 1, params[i])
        }
        contentQuery.unwrap<NativeQueryImpl<*>?>(NativeQueryImpl::class.java)
            .setResultTransformer(Transformers.aliasToBean(SysMenuDto::class.java))
        @Suppress("UNCHECKED_CAST")
        val results: MutableList<SysMenuDto?> = contentQuery.resultList as? MutableList<SysMenuDto?> ?: mutableListOf()
        val collect = results.stream().map<SysMenu?> { m: SysMenuDto? -> newMenu(m!!) }.collect(Collectors.toList())
        return collect
    }

    private fun newMenu(m: SysMenuDto): SysMenu {
        val sysMenu = SysMenu()
        BeanUtils.copyProperties(m, sysMenu)
        sysMenu.menuId = m.menuId!!.toLong()
        sysMenu.parentId = m.parentId!!.toLong()
        sysMenu.visible = m.visible.toString()
        sysMenu.status = m.status.toString()
        sysMenu.menuType = m.menuType.toString()
        return sysMenu
    }

    override fun findMenuPermsByUserId(userId: Long?): MutableList<String?>? {
        val sql = StringBuffer()
        val params: MutableList<Any?> = ArrayList<Any?>()
        sql.append(" select distinct m.perms as perms ")
        sql.append(" from sys_menu m ")
        sql.append(" left join sys_role_menu rm on m.menu_id = rm.menu_id ")
        sql.append(" left join sys_user_role ur on rm.role_id = ur.role_id ")
        sql.append(" left join sys_role r on r.role_id = ur.role_id ")
        sql.append(" where m.status = '0' and r.status = '0' and ur.user_id = ?  ")
        params.add(userId)
        val contentQuery = entityManager!!.createNativeQuery(sql.toString())
        for (i in params.indices) {
            contentQuery.setParameter(i + 1, params[i])
        }
        @Suppress("UNCHECKED_CAST")
        val results: MutableList<String?>? = contentQuery.resultList as? MutableList<String?>?
        return results
    }

    override fun findMenuListByRoleId(roleId: Long?, menuCheckStrictly: Boolean): MutableList<Long?>? {
        val params: MutableMap<Int?, Any?> = HashMap<Int?, Any?>(16)
        var paramIdx = 0
        val hql = StringBuilder()
        hql.append(" select m.menuId ")
        hql.append(" from SysMenu m ")
        hql.append(" left join SysRoleMenu rm on m.menuId = rm.menuId ")
        hql.append(" where rm.roleId = ?").append(++paramIdx)
        params[paramIdx] = roleId
        if (menuCheckStrictly) {
            hql.append(" and m.menuId not in (select m.parentId from SysMenu m inner join SysRoleMenu rm on m.menuId = rm.menuId and rm.roleId = ?")
                .append(++paramIdx).append(") ")
            params[paramIdx] = roleId
        }
        hql.append(" order by m.parentId, m.orderNum ")
        val contentQuery = entityManager!!.createQuery(hql.toString())
        params.forEach { (p: Int?, v: Any?) -> contentQuery.setParameter(p!!, v) }
        @Suppress("UNCHECKED_CAST")
        val content: MutableList<Long?>? = contentQuery.resultList as? MutableList<Long?>?
        return content
    }


    override fun findMixPage(req: SysRole?, pageable: Pageable?): Page<SysRole?>? {
        val params = ArrayList<Any?>()
        val sql = StringBuilder()
        buildFrom(sql)
        buildWhere(sql, req, params)
        val totalQuery = entityManager!!.createNativeQuery("select count(*) $sql")
        val size = params.size
        for (i in 0..<size) {
            totalQuery.setParameter(i + 1, params[i])
        }

        val resultList = totalQuery.resultList
        if (resultList.isEmpty()) {
            return Page.empty<SysRole?>()
        }
        val total = resultList[0] as BigInteger
        val contentQuery = entityManager.createNativeQuery(buildSelect() + sql.toString() + buildOrder())
        for (i in 0..<size) {
            contentQuery.setParameter(i + 1, params[i])
        }
        contentQuery.unwrap<NativeQueryImpl<*>?>(NativeQueryImpl::class.java)
            .setResultTransformer(Transformers.aliasToBean(SysRoleDto::class.java))
        contentQuery.firstResult = pageable!!.pageNumber * pageable.pageSize
        contentQuery.maxResults = pageable.pageSize
        @Suppress("UNCHECKED_CAST")
        val resultListContent: MutableList<SysRoleDto?> = contentQuery.resultList as? MutableList<SysRoleDto?> ?: mutableListOf()
        return PageImpl(format(resultListContent), pageable, total.toLong())
    }

    override fun findRolePermissionByUserId(userId: Long?): MutableList<SysRole?>? {
        val params: MutableList<Any?> = ArrayList<Any?>()
        val sql = StringBuilder()
        sql.append(" select ")
        sql.append(" distinct r.role_id roleId, r.role_name roleName, r.role_key roleKey, r.role_sort roleSort, ")
        sql.append(" r.data_scope dataScope, r.menu_check_strictly menuCheckStrictly, r.dept_check_strictly deptCheckStrictly, ")
        sql.append(" r.status status, r.del_flag delFlag, r.create_time createTime, r.remark remark,r.create_by createBy,r.update_by updateBy,r.update_time updateTime ")
        sql.append(" from sys_role r ")
        sql.append(" left join sys_user_role ur on ur.role_id = r.role_id ")
        sql.append(" left join sys_user u on u.user_id = ur.user_id ")
        sql.append(" left join sys_dept d on u.dept_id = d.dept_id ")
        sql.append(" WHERE r.del_flag = '0' and ur.user_id = ? ")
        params.add(userId)
        val contentQuery = entityManager!!.createNativeQuery(sql.toString())
        for (i in params.indices) {
            contentQuery.setParameter(i + 1, params[i])
        }
        contentQuery.unwrap<NativeQueryImpl<*>?>(NativeQueryImpl::class.java)
            .setResultTransformer(Transformers.aliasToBean(SysRoleDto::class.java))
        @Suppress("UNCHECKED_CAST")
        val results: MutableList<SysRoleDto?> = contentQuery.resultList as? MutableList<SysRoleDto?> ?: mutableListOf()
        return format(results)
    }

    private fun format(results: MutableList<SysRoleDto?>): MutableList<SysRole?> {
        val collect = results.stream().map<SysRole?> { r: SysRoleDto? ->
            val sysRole = SysRole()
            BeanUtils.copyProperties(r, sysRole)
            sysRole.roleId = r!!.roleId!!.toLong()
            sysRole.roleSort = r.roleSort.toString()
            sysRole.status = r.status.toString()
            sysRole.delFlag = r.delFlag.toString()
            sysRole
        }.collect(Collectors.toList())
        return collect
    }

    override fun findMenuTreeAll(): MutableList<SysMenu?>? {
        val params: MutableList<Any?> = ArrayList<Any?>()
        val sql = StringBuilder()
        sql.append(" select ")
        sql.append(" distinct m.menu_id menuId, m.parent_id parentId, m.menu_name menuName, m.path path, m.component component, m.visible visible, m.status status ")
        sql.append(" , ifnull(m.perms,'') as perms, m.is_frame isFrame, m.is_cache isCache, m.menu_type menuType, m.icon icon, m.order_num orderNum ")
        sql.append(" , m.create_by createBy,m.create_time createTime ,m.update_by updateBy,m.update_time updateTime,m.remark remark ")
        sql.append(" from sys_menu m ")
        sql.append(" where m.menu_type in ('M', 'C') and m.status = 0 ")
        sql.append(" order by m.parent_id, m.order_num ")
        val contentQuery = entityManager!!.createNativeQuery(sql.toString())
        for (i in params.indices) {
            contentQuery.setParameter(i + 1, params[i])
        }
        contentQuery.unwrap<NativeQueryImpl<*>?>(NativeQueryImpl::class.java)
            .setResultTransformer(Transformers.aliasToBean(SysMenuDto::class.java))
        @Suppress("UNCHECKED_CAST")
        val results: MutableList<SysMenuDto?> = contentQuery.resultList as? MutableList<SysMenuDto?> ?: mutableListOf()
        val collect = results.stream().map<SysMenu?> { m: SysMenuDto? -> newMenu(m!!) }.collect(Collectors.toList())
        return collect
    }

    override fun findMenuTreeByUserId(userId: Long?): MutableList<SysMenu?>? {
        val params: MutableList<Any?> = ArrayList<Any?>()
        val sql = StringBuilder()
        sql.append(" select distinct m.menu_id menuId, m.parent_id parentId, m.menu_name menuName, m.path path, m.component component, m.visible visible, m.status status")
        sql.append(" , ifnull(m.perms,'') as perms, m.is_frame isFrame, m.is_cache isCache, m.menu_type menuType, m.icon icon, m.order_num orderNum ")
        sql.append(" , m.create_by createBy,m.create_time createTime ,m.update_by updateBy,m.update_time updateTime,m.remark remark ")
        sql.append(" from sys_menu m ")
        sql.append(" left join sys_role_menu rm on m.menu_id = rm.menu_id ")
        sql.append(" left join sys_user_role ur on rm.role_id = ur.role_id ")
        sql.append(" left join sys_role ro on ur.role_id = ro.role_id ")
        sql.append(" left join sys_user u on ur.user_id = u.user_id ")
        sql.append(" where u.user_id = ? and m.menu_type in ('M', 'C') and m.status = 0  AND ro.status = 0 ")
        sql.append(" order by m.parent_id, m.order_num ")
        params.add(userId)
        val contentQuery = entityManager!!.createNativeQuery(sql.toString())
        for (i in params.indices) {
            contentQuery.setParameter(i + 1, params[i])
        }
        contentQuery.unwrap<NativeQueryImpl<*>?>(NativeQueryImpl::class.java)
            .setResultTransformer(Transformers.aliasToBean(SysMenuDto::class.java))
        @Suppress("UNCHECKED_CAST")
        val results: MutableList<SysMenuDto?> = contentQuery.resultList as? MutableList<SysMenuDto?> ?: mutableListOf()
        val collect = results.stream().map<SysMenu?> { m: SysMenuDto? -> newMenu(m!!) }.collect(Collectors.toList())
        return collect
    }

    private fun buildSelect(): String {
        val sql = StringBuffer()
        sql.append(" select distinct r.role_id roleId, r.role_name roleName, r.role_key roleKey, r.role_sort roleSort, r.data_scope dataScope ")
        sql.append(" , r.menu_check_strictly menuCheckStrictly, r.dept_check_strictly deptCheckStrictly, r.status status, r.del_flag delFlag ")
        sql.append(" , r.create_by createBy,r.create_time createTime ,r.update_by updateBy,r.update_time updateTime,r.remark remark ")
        return sql.toString()
    }

    private fun buildFrom(sql: StringBuilder) {
        sql.append(" from sys_role r  ")
        sql.append(" left join sys_user_role ur on ur.role_id = r.role_id  ")
        sql.append(" left join sys_user u on u.user_id = ur.user_id  ")
        sql.append(" left join sys_dept d on u.dept_id = d.dept_id  ")
    }

    private fun buildWhere(sql: StringBuilder, req: SysRole?, params: MutableList<Any?>) {
        sql.append("  where r.del_flag = '0'  ")
        if (StringUtils.isNotBlank(req!!.roleName)) {
            sql.append("   AND r.role_name like ? ")
            params.add("%${req.roleName}%")
        }
        if (StringUtils.isNotBlank(req.status)) {
            sql.append("   AND r.status = ? ")
            params.add(req.status)
        }
        if (StringUtils.isNotBlank(req.roleKey)) {
            sql.append("   AND r.role_key like ? ")
            params.add("%${req.roleKey}%")
        }
        if (req.params!!["beginTime"] != null) {
            sql.append("   AND date_format(r.create_time,'%y%m%d') >= date_format(?,'%y%m%d') ")
            params.add(req.params!!["beginTime"])
        }
        if (req.params!!["endTime"] != null) {
            sql.append("   AND date_format(r.create_time,'%y%m%d') <= date_format(?,'%y%m%d') ")
            params.add(req.params!!["endTime"])
        }
        sql.append(req.params!!.getOrDefault("dataScope", ""))
    }

    private fun buildOrder(): String {
        return " order by r.role_sort "
    }
}
