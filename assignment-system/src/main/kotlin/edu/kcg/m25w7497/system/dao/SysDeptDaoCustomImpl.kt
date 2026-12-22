package edu.kcg.m25w7497.system.dao

import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.core.dto.SysDeptDto
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.bean.BeanUtils
import org.hibernate.query.internal.NativeQueryImpl
import org.hibernate.transform.Transformers
import java.util.stream.Collectors
import javax.persistence.EntityManager
import javax.persistence.PersistenceContext

/**
 * Department management complex queries
 *
 * @since 1.0  2020-12-11
 */
class SysDeptDaoCustomImpl : SysDeptDaoCustom {
    @PersistenceContext
    private val entityManager: EntityManager? = null

    override fun findDeptListByRoleId(roleId: Long?, deptCheckStrictly: Boolean): MutableList<Long?>? {
        val params: MutableMap<Int?, Any?> = HashMap<Int?, Any?>(16)
        var paramIdx = 0
        val hql = StringBuilder()
        hql.append(" select  d.deptId from SysDept d ")
        hql.append(" left join SysRoleDept rd on d.deptId = rd.deptId ")
        hql.append(" where rd.roleId = ?").append(++paramIdx)
        params.put(paramIdx, roleId)
        if (deptCheckStrictly) {
            hql.append(" and d.deptId not in (select d.parentId from SysDept d inner join SysRoleDept rd on d.deptId = rd.deptId and rd.roleId = ?")
                .append(++paramIdx).append(" )")
            params.put(paramIdx, roleId)
        }
        hql.append(" order by d.parentId desc, d.orderNum desc ")

        val contentQuery = entityManager!!.createQuery(hql.toString())
        params.forEach { (p: Int?, v: Any?) -> contentQuery.setParameter(p!!, v) }

        @Suppress("UNCHECKED_CAST")
        val dataList: MutableList<Long?>? = contentQuery.resultList as? MutableList<Long?>?
        return dataList
    }

    override fun findDeptList(req: SysDept?): MutableList<SysDept?>? {
        val params: MutableList<Any?> = ArrayList<Any?>()
        val sql = StringBuilder()
        sql.append(" select ")
        sql.append(" dept_id deptId, ")
        sql.append(" parent_id parentId, ")
        sql.append(" ancestors ancestors, ")
        sql.append(" dept_name deptName, ")
        sql.append(" order_num orderNum, ")
        sql.append(" leader leader, ")
        sql.append(" Phone phone, ")
        sql.append(" Email email, ")
        sql.append(" status status, ")
        sql.append(" del_flag delFlag, ")
        sql.append(" create_by createBy, ")
        sql.append(" create_time createTime, ")
        sql.append(" update_by updateBy, ")
        sql.append(" update_time updateTime ")
        sql.append(" from sys_dept d")
        sql.append(" where 1=1 ")
        if (req != null && StringUtils.isNotBlank(req.deptName)) {
            sql.append(" and dept_name like ? ")
            params.add("%" + req.deptName + "%")
        }
        if (req != null && req.parentId != null) {
            sql.append(" and parent_id = ? ")
            params.add(req.parentId)
        }
        if (req != null && StringUtils.isNoneBlank(req.status)) {
            sql.append(" and status = ? ")
            params.add(req.status)
        }
        if (req?.params != null) {
            sql.append(req.params!!.getOrDefault("dataScope", ""))
        }

        val contentQuery = entityManager!!.createNativeQuery(sql.toString())
        for (i in params.indices) {
            contentQuery.setParameter(i + 1, params.get(i))
        }
        contentQuery.unwrap<NativeQueryImpl<*>?>(NativeQueryImpl::class.java)
            .setResultTransformer(Transformers.aliasToBean(SysDeptDto::class.java))
        @Suppress("UNCHECKED_CAST")
        val results: MutableList<SysDeptDto?> = contentQuery.resultList as? MutableList<SysDeptDto?> ?: mutableListOf()
        val collect = results.stream().map<SysDept?> { s: SysDeptDto? ->
            val sysDept = SysDept()
            BeanUtils.copyProperties(s, sysDept)
            sysDept.deptId = s!!.deptId!!.toLong()
            sysDept.parentId = s.parentId!!.toLong()
            sysDept.status = s.status.toString()
            sysDept.delFlag = s.delFlag.toString()
            sysDept
        }.collect(Collectors.toList())
        return collect
    }
}
