package edu.kcg.m25w7497.common.core.domain

import edu.kcg.m25w7497.common.constant.HttpStatus
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.code.BusinessBizCode

/**
 * Operation message reminder
 *
 */
class AjaxResult : HashMap<String?, Any?> {
    /**
     * Initialize a newly created AjaxResult object to represent an empty message
     */
    constructor()

    /**
     * Initialize a newly created AjaxResult object
     *
     * @param code Status code
     * @param msg  Return content
     */
    constructor(code: Int, msg: String?) {
        super.put(MsgCode.CODE_TAG.code, code)
        super.put(MsgCode.MSG_TAG.code, msg)
    }

    /**
     * Initialize a newly created AjaxResult object
     *
     * @param code Status code
     * @param msg  Return content
     * @param data Data object
     */
    constructor(code: Int, msg: String?, data: Any?) {
        super.put(MsgCode.CODE_TAG.code, code)
        super.put(MsgCode.MSG_TAG.code, msg)
        if (StringUtils.isNotNull(data)) {
            super.put(MsgCode.DATA_TAG.code, data)
        }
    }

    /**
     * Operation message reminder base code: code.status code, msg.return content, data.data object
     */
    enum class MsgCode(val code: String) {
        /**
         * Status code
         */
        CODE_TAG("code"),

        /**
         * Data object
         */
        DATA_TAG("data"),

        /**
         * Return content
         */
        MSG_TAG("msg")
    }

    companion object {
        private const val serialVersionUID = 1L

        /**
         * Return success message
         *
         * @return Success message
         */
        @JvmStatic
        fun success(): AjaxResult {
            return Companion.success(BusinessBizCode.OPTION_SUCCESS.msg)
        }

        /**
         * Return success data
         *
         * @return Success message
         */
        @JvmStatic
        fun success(data: Any?): AjaxResult {
            return success(BusinessBizCode.OPTION_SUCCESS.msg, data)
        }

        /**
         * Return success message
         *
         * @param msg Return content
         * @return Success message
         */
        @JvmStatic
        fun success(msg: String?): AjaxResult {
            return success(msg, null)
        }

        /**
         * Return success message
         *
         * @param msg  Return content
         * @param data Data object
         * @return Success message
         */
        fun success(msg: String?, data: Any?): AjaxResult {
            return AjaxResult(HttpStatus.SUCCESS, msg, data)
        }

        /**
         * Return error message
         *
         * @return
         */
        fun error(): AjaxResult {
            return error(BusinessBizCode.OPTION_ERROR.msg)
        }

        /**
         * Return error message
         *
         * @param msg Return content
         * @return Warning message
         */
        @JvmStatic
        fun error(msg: String?): AjaxResult {
            return error(msg, null)
        }

        /**
         * Return error message
         *
         * @param msg  Return content
         * @param data Data object
         * @return Warning message
         */
        fun error(msg: String?, data: Any?): AjaxResult {
            return AjaxResult(HttpStatus.ERROR, msg, data)
        }

        /**
         * Return error message
         *
         * @param code Status code
         * @param msg  Return content
         * @return Warning message
         */
        @JvmStatic
        fun error(code: Int, msg: String?): AjaxResult {
            return AjaxResult(code, msg, null)
        }
    }
}