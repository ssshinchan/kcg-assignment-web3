package edu.kcg.m25w7497.system.domain

import com.fasterxml.jackson.annotation.JsonFormat
import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.core.domain.BaseEntity
import java.util.*
import javax.persistence.*

/**
 * Operation log record table
 *
 * @since 1.0  2020-12-11
 */
@Entity
@Table(name = "sys_oper_log")
class SysOperLog : BaseEntity() {
    /**
     * Log primary key
     */
    @Excel(name = "Operation Serial", cellType = ColumnType.NUMERIC)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oper_id")
    var operId: Long? = null

    /**
     * Operation module
     */
    @Excel(name = "Operation Module")
    @Column(name = "title")
    var title: String? = null

    /**
     * Business type (0 Other 1 New 2 Modify 3 Delete)
     */
    @Excel(
        name = "Business Type",
        readConverterExp = "0=Other,1=New,2=Modify,3=Delete,4=Grant,5=Export,6=Import,7=Force Logout,9=Clear Data"
    )
    @Column(name = "business_type")
    var businessType: Int? = null

    /**
     * Request method
     */
    @Column(name = "method")
    @Excel(name = "Request Method")
    var method: String? = null

    /**
     * Request mode
     */
    @Excel(name = "Request Mode")
    @Column(name = "request_method")
    var requestMethod: String? = null

    /**
     * Operation category (0 Other 1 Backend User 2 Mobile User)
     */
    @Excel(name = "Operation Category", readConverterExp = "0=Other,1=Backend User,2=Mobile User")
    @Column(name = "operator_type")
    var operatorType: Int? = null

    /**
     * Operator
     */
    @Excel(name = "Operator")
    @Column(name = "oper_name")
    var operName: String? = null

    /**
     * Department name
     */
    @Excel(name = "Department Name")
    @Column(name = "dept_name")
    var deptName: String? = null

    /**
     * Request URL
     */
    @Excel(name = "Request URL")
    @Column(name = "oper_url")
    var operUrl: String? = null

    /**
     * Operation address
     */
    @Excel(name = "Operation Address")
    @Column(name = "oper_ip")
    var operIp: String? = null

    /**
     * Operation location
     */
    @Excel(name = "Operation Location")
    @Column(name = "oper_location")
    var operLocation: String? = null

    /**
     * Request parameters
     */
    @Excel(name = "Request Parameters")
    @Column(name = "oper_param")
    var operParam: String? = null

    /**
     * Return parameters
     */
    @Excel(name = "Return Parameters")
    @Column(name = "json_result")
    var jsonResult: String? = null

    /**
     * Operation status (0 Normal 1 Abnormal)
     */
    @Excel(name = "Status", readConverterExp = "0=Normal,1=Abnormal")
    @Column(name = "status")
    var status: Int? = null

    /**
     * Error message
     */
    @Excel(name = "Error Message")
    @Column(name = "error_msg")
    var errorMsg: String? = null

    /**
     * Operation time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "Operation Time", width = 30.0, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "oper_time")
    var operTime: Date? = null

    /**
     * Business type array
     */
    @Transient
    var businessTypes: Array<Int?>? = null

    companion object {
        private const val serialVersionUID = 1L
    }
}
