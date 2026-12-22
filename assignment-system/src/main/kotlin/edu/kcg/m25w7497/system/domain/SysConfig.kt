package edu.kcg.m25w7497.system.domain

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size

/**
 * Parameter configuration table sys_config
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_config")
class SysConfig : BaseEntity() {
    /**
     * Parameter primary key
     */
    @Excel(name = "Parameter ID", cellType = ColumnType.NUMERIC)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "config_id")
    var configId: Long? = null

    /**
     * Parameter name
     */
    @Excel(name = "Parameter Name")
    @NotBlank(message = "Parameter name cannot be empty")
    @Size(min = 0, max = 100, message = "Parameter name cannot exceed 100 characters")
    @Column(name = "config_name")
    var configName: String? = null

    /**
     * Parameter key name
     */
    @Excel(name = "Parameter Key")
    @NotBlank(message = "Parameter key length cannot be empty")
    @Size(min = 0, max = 100, message = "Parameter key length cannot exceed 100 characters")
    @Column(name = "config_key")
    var configKey: String? = null

    /**
     * Parameter key value
     */
    @Excel(name = "Parameter Value")
    @NotBlank(message = "Parameter value cannot be empty")
    @Size(min = 0, max = 500, message = "Parameter value length cannot exceed 500 characters")
    @Column(name = "config_value")
    var configValue: String? = null

    /**
     * System built-in (Y Yes N No)
     */
    @Excel(name = "System Built-in", readConverterExp = "Y=Yes,N=No")
    @Column(name = "config_type")
    var configType: String? = null

    /**
     * Creator
     */
    @Column(name = "create_by")
    var createBy: String? = null

    /**
     * Create time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time")
    var createTime: Date? = null

    /**
     * Updater
     */
    @Column(name = "update_by")
    var updateBy: String? = null

    /**
     * Update time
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
        if (other !is SysConfig) return false
        if (!super.equals(other)) return false

        return configId == other.configId
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (configId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysConfig(configId=$configId, configName=$configName, configKey=$configKey, configValue=$configValue)"
    }
}
