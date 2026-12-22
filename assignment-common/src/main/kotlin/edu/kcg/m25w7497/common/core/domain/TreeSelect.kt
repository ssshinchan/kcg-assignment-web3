package edu.kcg.m25w7497.common.core.domain

import com.fasterxml.jackson.annotation.JsonInclude
import edu.kcg.m25w7497.common.core.domain.entity.SysDept
import edu.kcg.m25w7497.common.core.domain.entity.SysMenu
import java.io.Serializable

/**
 * Treeselect tree structure entity class
 *
 */
class TreeSelect : Serializable {
    /**
     * Node ID
     */
    var id: Long? = null

    /**
     * Node name
     */
    var label: String? = null

    /**
     * Child nodes
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    var children: MutableList<TreeSelect?>? = null

    constructor()

    constructor(dept: SysDept) {
        this.id = dept.deptId
        this.label = dept.deptName
        this.children = dept.children?.map { d -> TreeSelect(d) }?.toMutableList()
    }

    constructor(menu: SysMenu) {
        this.id = menu.menuId
        this.label = menu.menuName
        this.children = menu.children?.map { m -> TreeSelect(m) }?.toMutableList()
    }


    companion object {
        private const val serialVersionUID = 1L
    }
}
