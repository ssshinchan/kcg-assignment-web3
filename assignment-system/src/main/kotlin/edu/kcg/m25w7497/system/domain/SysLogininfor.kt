package edu.kcg.m25w7497.system.domain

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*

/**
 * System access record table sys_logininfor
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_logininfor")
class SysLogininfor : BaseEntity() {
    /**
     * ID
     */
    @Excel(name = "Serial Number", cellType = ColumnType.NUMERIC)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "info_id")
    var infoId: Long? = null

    /**
     * User account
     */
    @Excel(name = "User Account")
    @Column(name = "user_name")
    var userName: String? = null

    /**
     * Login status 0 Success 1 Failed
     */
    @Excel(name = "Login Status", readConverterExp = "0=Success,1=Failed")
    @Column(name = "status")
    var status: String? = null

    /**
     * Login IP address
     */
    @Excel(name = "Login Address")
    @Column(name = "ipaddr")
    var ipaddr: String? = null

    /**
     * Login location
     */
    @Excel(name = "Login Location")
    @Column(name = "login_location")
    var loginLocation: String? = null

    /**
     * Browser type
     */
    @Excel(name = "Browser")
    @Column(name = "browser")
    var browser: String? = null

    /**
     * Operating system
     */
    @Excel(name = "Operating System")
    @Column(name = "os")
    var os: String? = null

    /**
     * Prompt message
     */
    @Excel(name = "Prompt Message")
    @Column(name = "msg")
    var msg: String? = null

    /**
     * Access time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "Access Time", width = 30.0, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "login_time")
    var loginTime: Date? = null


    companion object {
        private const val serialVersionUID = 1L
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SysLogininfor) return false
        if (!super.equals(other)) return false

        return infoId == other.infoId
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + (infoId?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return "SysLogininfor(infoId=$infoId, userName=$userName, status=$status, ipaddr=$ipaddr)"
    }
}
