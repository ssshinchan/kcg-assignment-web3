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
 * Dictionary data table sys_dict_data
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_dict_data")
class SysDictData : BaseEntity() {
    /**
     * Dictionary code
     */
    @Excel(name = "Dictionary Code", cellType = ColumnType.NUMERIC)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dict_code")
    var dictCode: Long? = null

    /**
     * Dictionary sort
     */
    @Excel(name = "Dictionary Sort", cellType = ColumnType.NUMERIC)
    @Column(name = "dict_sort")
    var dictSort: Long? = null

    /**
     * Dictionary label
     */
    @NotBlank(message = "Dictionary label cannot be empty")
    @Size(min = 0, max = 100, message = "Dictionary label length cannot exceed 100 characters")
    @Excel(name = "Dictionary Label")
    @Column(name = "dict_label")
    var dictLabel: String? = null

    /**
     * Dictionary value
     */
    @Excel(name = "Dictionary Value")
    @NotBlank(message = "Dictionary value cannot be empty")
    @Size(min = 0, max = 100, message = "Dictionary value length cannot exceed 100 characters")
    @Column(name = "dict_value")
    var dictValue: String? = null

    /**
     * Dictionary type
     */
    @Excel(name = "Dictionary Type")
    @NotBlank(message = "Dictionary type cannot be empty")
    @Size(min = 0, max = 100, message = "Dictionary type length cannot exceed 100 characters")
    @Column(name = "dict_type")
    var dictType: String? = null

    /**
     * Style attribute (other style extensions)
     */
    @Size(min = 0, max = 100, message = "Style attribute length cannot exceed 100 characters")
    @Column(name = "css_class")
    var cssClass: String? = null

    /**
     * Table dictionary style
     */
    @Column(name = "list_class")
    var listClass: String? = null

    /**
     * Is default (Y yes, N no)
     */
    @Excel(name = "Is Default", readConverterExp = "Y=Yes,N=No")
    @Column(name = "is_default")
    var isDefault: String? = null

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
        if (other !is SysDictData) return false
        if (!super.equals(other)) return false

        return dictCode == other.dictCode
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (dictCode?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysDictData(dictCode=$dictCode, dictSort=$dictSort, dictLabel=$dictLabel, dictValue=$dictValue, dictType=$dictType)"
    }
}
