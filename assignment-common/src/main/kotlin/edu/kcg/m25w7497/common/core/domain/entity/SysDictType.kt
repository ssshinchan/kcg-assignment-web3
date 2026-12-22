package edu.kcg.m25w7497.common.core.domain.entity

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

/**
 * Dictionary type table sys_dict_type
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_dict_type")
class SysDictType : BaseEntity() {
    /**
     * Dictionary primary key
     */
    @Excel(name = "Dictionary ID", cellType = ColumnType.NUMERIC)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dict_id")
    var dictId: Long? = null

    /**
     * Dictionary name
     */
    @Excel(name = "Dictionary Name")
    @NotBlank(message = "Dictionary name cannot be empty")
    @Size(min = 0, max = 100, message = "Dictionary type name length cannot exceed 100 characters")
    @Column(name = "dict_name")
    var dictName: String? = null

    /**
     * Dictionary type
     */
    @Excel(name = "Dictionary Type")
    @NotBlank(message = "Dictionary type cannot be empty")
    @Size(min = 0, max = 100, message = "Dictionary type length cannot exceed 100 characters")
    @Column(name = "dict_type")
    var dictType: String? = null

    /**
     * Status (0 normal, 1 disabled)
     */
    @Excel(name = "Status", readConverterExp = "0=Normal,1=Disabled")
    @Column(name = "status")
    var status: String? = null

    /**
     * Created by
     */
    @Column(name = "create_by")
    var createBy: String? = null

    /**
     * Created time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time")
    var createTime: Date? = null

    /**
     * Updated by
     */
    @Column(name = "update_by")
    var updateBy: String? = null

    /**
     * Updated time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "update_time")
    var updateTime: Date? = null

    /**
     * Remark
     */
    @Column(name = "remark")
    var remark: String? = null

    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysDictType) return false
        if (!super.equals(other)) return false

        return dictId == other.dictId
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (dictId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysDictType(dictId=$dictId, dictName=$dictName, dictType=$dictType, status=$status)"
    }
}
