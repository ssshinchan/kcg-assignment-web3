package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.core.domain.entity.SysUser
import edu.kcg.m25w7497.common.core.dto.SysUserDto
import edu.kcg.m25w7497.common.utils.bean.BeanUtils
import org.apache.commons.lang3.StringUtils
import org.hibernate.query.internal.NativeQueryImpl
import org.hibernate.transform.Transformers
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import java.math.BigInteger
import java.util.*
import java.util.stream.Collectors
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext

/**
 * User table data layer complex queries
 *
 * @since 1.0  2020-12-11
 */
class SysUserDaoCustomImpl : SysUserDaoCustom {
    @PersistenceContext
    private val entityManager: EntityManager? = null

    override fun findMixPage(req: SysUser?, pageable: Pageable?): Page<SysUser?>? {
        val params = ArrayList<Any?>()
        val sql = StringBuilder()
        buildFrom(sql)
        buildWhere(sql, req, params)
        val totalQuery = entityManager!!.createNativeQuery("select count(*) " + sql.toString())
        val size = params.size
        for (i in 0..<size) {
            totalQuery.setParameter(i + 1, params.get(i))
        }

        val resultList = totalQuery.getResultList()
        if (resultList.isEmpty()) {
            return Page.empty<SysUser?>()
        }
        val total = resultList.get(0) as BigInteger

        val contentQuery = entityManager.createNativeQuery(buildSelect() + sql.toString() + buildOrder())
        for (i in 0..<size) {
            contentQuery.setParameter(i + 1, params.get(i))
        }
        contentQuery.unwrap<NativeQueryImpl<*>?>(NativeQueryImpl::class.java)
            .setResultTransformer(Transformers.aliasToBean(SysUserDto::class.java))
        contentQuery.setFirstResult(pageable!!.getPageNumber() * pageable.getPageSize())
        contentQuery.setMaxResults(pageable.getPageSize())
        @Suppress("UNCHECKED_CAST")
        val result: MutableList<SysUserDto?> = contentQuery.resultList as? MutableList<SysUserDto?> ?: mutableListOf()
        val collect = result.stream().map<SysUser?> { s: SysUserDto? ->
            val sysUser = SysUser()
            BeanUtils.copyProperties(s, sysUser)
            sysUser.userId = if (s!!.userId != null) s.userId!!.toLong() else null
            sysUser.deptId = if (s.deptId != null) s.deptId!!.toLong() else null
            sysUser.sex = Optional.ofNullable<Char?>(s.sex).orElse(' ').toString()
            sysUser.delFlag = if (s.delFlag != null) s.delFlag.toString() else "0"
            sysUser.status = if (s.status != null) s.status.toString() else "0"
            val sysDept = SysDept()
            sysDept.deptId = if (s.deptId != null) s.deptId!!.toLong() else null
            sysDept.deptName = s.deptName
            sysDept.leader = s.leader
            sysUser.dept = sysDept
            sysUser
        }.collect(Collectors.toList())
        return PageImpl<SysUser?>(collect, pageable, total.toInt().toLong())
    }


    private fun buildSelect(): String {
        val select = StringBuffer()
        select.append(" select u.user_id userId, ")
        select.append(" u.dept_id deptId, ")
        select.append(" u.nick_name nickName, ")
        select.append(" u.user_name userName, ")
        select.append(" u.email email, ")
        select.append(" u.avatar avatar, ")
        select.append(" u.phonenumber phonenumber, ")
        select.append(" u.password password, ")
        select.append(" u.sex sex, ")
        select.append(" u.status status, ")
        select.append(" u.del_flag delFlag, ")
        select.append(" u.login_ip loginIp, ")
        select.append(" u.login_date loginDate, ")
        select.append(" u.create_by createBy, ")
        select.append(" u.create_time createTime, ")
        select.append(" u.update_time updateTime, ")
        select.append(" u.update_by updateBy, ")
        select.append(" u.remark remark, ")
        select.append(" d.dept_name deptName, ")
        select.append(" d.leader leader ")
        return select.toString()
    }

    private fun buildFrom(sql: StringBuilder) {
        sql.append(" from sys_user u  ")
        sql.append(" left join sys_dept d on u.dept_id = d.dept_id  ")
    }

    private fun buildWhere(sql: StringBuilder, req: SysUser?, params: MutableList<Any?>) {
        sql.append("  where u.del_flag = '0'  ")
        if (StringUtils.isNotBlank(req!!.userName)) {
            sql.append("   AND u.user_name like ? ")
            params.add("%" + req.userName + "%")
        }
        if (StringUtils.isNotBlank(req.status)) {
            sql.append("   AND u.status = ? ")
            params.add(req.status)
        }
        if (StringUtils.isNotBlank(req.phonenumber)) {
            sql.append("   AND u.phonenumber like ? ")
            params.add("%" + req.phonenumber + "%")
        }
        if (null != req.deptId) {
            sql.append("   AND (u.dept_id = ? OR u.dept_id IN ( SELECT t.dept_id FROM sys_dept t WHERE find_in_set(?, ancestors) )) ")
            params.add(req.deptId)
            params.add(req.deptId)
        }
        if (null != req.params!!.get("beginTime")) {
            sql.append("   AND date_format(u.create_time,'%y%m%d') >= date_format(?,'%y%m%d') ")
            params.add(req.params!!.get("beginTime"))
        }
        if (null != req.params!!.get("endTime")) {
            sql.append("   AND date_format(u.create_time,'%y%m%d') <= date_format(?,'%y%m%d') ")
            params.add(req.params!!.get("endTime"))
        }
        sql.append(req.params!!.getOrDefault("dataScope", ""))
    }

    private fun buildOrder(): String {
        return "  "
    }
}
