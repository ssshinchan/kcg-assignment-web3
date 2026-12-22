package edu.kcg.m25w7497.common.core.controller

import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.page.TableDataInfo
import edu.kcg.m25w7497.common.utils.DateUtils
import edu.kcg.m25w7497.common.utils.SecurityUtils
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.web.bind.WebDataBinder
import org.springframework.web.bind.annotation.InitBinder
import java.beans.PropertyEditorSupport
import java.util.*

/**
 * Web layer common data processing
 *
 */
open class BaseController {
    protected val logger: Logger? = LoggerFactory.getLogger(BaseController::class.java)

    /**
     * Get current user ID
     */
    protected fun getUserId(): Long {
        return SecurityUtils.getLoginUser()?.user?.userId ?: throw RuntimeException("User not logged in")
    }

    /**
     * Automatically convert date format strings passed from frontend to Date type
     */
    @InitBinder
    fun initBinder(binder: WebDataBinder) {
        // Date type conversion
        binder.registerCustomEditor(Date::class.java, object : PropertyEditorSupport() {
            override fun setAsText(text: String?) {
                setValue(DateUtils.parseDate(text))
            }
        })
    }


    /**
     * Response request pagination data
     */
    protected fun getDataTable(page: Page<*>): TableDataInfo {
        val rspData = TableDataInfo()
        rspData.code = HttpStatus.SUCCESS
        rspData.msg = "Query successful"
        rspData.rows = page.content
        rspData.total = page.getTotalElements()
        return rspData
    }

    /**
     * Response return result
     *
     * @param rows Affected rows
     * @return Operation result
     */
    protected fun toAjax(rows: Int): AjaxResult {
        return if (rows == BusinessBizCode.OPTION_SUCCESS.code) AjaxResult.success() else AjaxResult.error()
    }

    /**
     * Page redirect
     */
    fun redirect(url: String?): String? {
        return StringUtils.format("redirect:{}", url)
    }
}
