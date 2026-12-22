package edu.kcg.m25w7497.business.domain

import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.core.domain.TreeEntity
import javax.persistence.*

/**
 * test_tree object test_tree
 *
 * @since 1.0 2025-01-09
 */
@Entity
@Table(name = "test_tree")
class TestTree : TreeEntity() {
    /** ID  */
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    /** Parent ID  */
    @Excel(name = "Parent ID")
    @Column(name = "pid")
    var pid: Long? = null

    /** Name  */
    @Excel(name = "Name")
    @Column(name = "name")
    var name: String? = null


    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TestTree) return false
        if (!super.equals(other)) return false

        return id == other.id
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (id?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "TestTree(id=$id, pid=$pid, name=$name, ${super.toString()})"
    }
}