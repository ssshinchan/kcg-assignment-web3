package edu.kcg.m25w7497.common.filter

import edu.kcg.m25w7497.common.utils.http.HttpHelper
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStreamReader
import javax.servlet.ReadListener
import javax.servlet.ServletInputStream
import javax.servlet.ServletResponse
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletRequestWrapper

/**
 * Build repeatable read inputStream request
 *
 */
class RepeatedlyRequestWrapper(request: HttpServletRequest, response: ServletResponse) :
    HttpServletRequestWrapper(request) {
    private val body: ByteArray

    init {
        request.setCharacterEncoding("UTF-8")
        response.setCharacterEncoding("UTF-8")

        body = HttpHelper.getBodyString(request).toByteArray(charset("UTF-8"))
    }

    @Throws(IOException::class)
    override fun getReader(): BufferedReader {
        return BufferedReader(InputStreamReader(getInputStream()))
    }

    @Throws(IOException::class)
    override fun getInputStream(): ServletInputStream {
        val bais = ByteArrayInputStream(body)

        return object : ServletInputStream() {
            @Throws(IOException::class)
            override fun read(): Int {
                return bais.read()
            }

            override fun isFinished(): Boolean {
                return false
            }

            override fun isReady(): Boolean {
                return false
            }

            override fun setReadListener(readListener: ReadListener?) {
            }
        }
    }
}
