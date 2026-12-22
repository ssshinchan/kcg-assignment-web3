package edu.kcg.m25w7497.common.utils.http

import edu.kcg.m25w7497.common.constant.Constants
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.URL
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.*

/**
 * General HTTP sending methods
 *
 */
object HttpUtils {
    private val log: Logger = LoggerFactory.getLogger(HttpUtils::class.java)

    /**
     * Send GET request to specified URL
     *
     * @param url URL to send request
     * @param param Request parameters, should be in name1=value1&name2=value2 format.
     * @param contentType Encoding type
     * @return Response result representing remote resource
     */
    /**
     * Send GET request to specified URL
     *
     * @param url URL to send request
     * @param param Request parameters, should be in name1=value1&name2=value2 format.
     * @return Response result representing remote resource
     */
    @JvmStatic
    @JvmOverloads
    fun sendGet(url: String?, param: String?, contentType: String = Constants.UTF8): String {
        val result = StringBuilder()
        var `in`: BufferedReader? = null
        try {
            val urlNameString = url + "?" + param
            log.info("sendGet - {}", urlNameString)
            val realUrl = URL(urlNameString)
            val connection = realUrl.openConnection()
            connection.setRequestProperty("accept", "*/*")
            connection.setRequestProperty("connection", "Keep-Alive")
            connection.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)")
            connection.connect()
            `in` = BufferedReader(InputStreamReader(connection.getInputStream(), contentType))
            var line: String?
            while ((`in`.readLine().also { line = it }) != null) {
                result.append(line)
            }
            log.info("recv - {}", result)
        } catch (e: ConnectException) {
            log.error("Call HttpUtils.sendGet ConnectException, url=" + url + ",param=" + param, e)
        } catch (e: SocketTimeoutException) {
            log.error("Call HttpUtils.sendGet SocketTimeoutException, url=" + url + ",param=" + param, e)
        } catch (e: IOException) {
            log.error("Call HttpUtils.sendGet IOException, url=" + url + ",param=" + param, e)
        } catch (e: Exception) {
            log.error("Call HttpsUtil.sendGet Exception, url=" + url + ",param=" + param, e)
        } finally {
            try {
                if (`in` != null) {
                    `in`.close()
                }
            } catch (ex: Exception) {
                log.error("Call in.close Exception, url=" + url + ",param=" + param, ex)
            }
        }
        return result.toString()
    }

    /**
     * Send POST request to specified URL
     *
     * @param url URL to send request
     * @param param Request parameters, should be in name1=value1&name2=value2 format.
     * @return Response result representing remote resource
     */
    fun sendPost(url: String, param: String?): String {
        var out: PrintWriter? = null
        var `in`: BufferedReader? = null
        val result = StringBuilder()
        try {
            val urlNameString = url
            log.info("sendPost - {}", urlNameString)
            val realUrl = URL(urlNameString)
            val conn = realUrl.openConnection()
            conn.setRequestProperty("accept", "*/*")
            conn.setRequestProperty("connection", "Keep-Alive")
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)")
            conn.setRequestProperty("Accept-Charset", "utf-8")
            conn.setRequestProperty("contentType", "utf-8")
            conn.setDoOutput(true)
            conn.setDoInput(true)
            out = PrintWriter(conn.getOutputStream())
            out.print(param)
            out.flush()
            `in` = BufferedReader(InputStreamReader(conn.getInputStream(), "utf-8"))
            var line: String?
            while ((`in`.readLine().also { line = it }) != null) {
                result.append(line)
            }
            log.info("recv - {}", result)
        } catch (e: ConnectException) {
            log.error("Call HttpUtils.sendPost ConnectException, url=" + url + ",param=" + param, e)
        } catch (e: SocketTimeoutException) {
            log.error("Call HttpUtils.sendPost SocketTimeoutException, url=" + url + ",param=" + param, e)
        } catch (e: IOException) {
            log.error("Call HttpUtils.sendPost IOException, url=" + url + ",param=" + param, e)
        } catch (e: Exception) {
            log.error("Call HttpsUtil.sendPost Exception, url=" + url + ",param=" + param, e)
        } finally {
            try {
                if (out != null) {
                    out.close()
                }
                if (`in` != null) {
                    `in`.close()
                }
            } catch (ex: IOException) {
                log.error("Call in.close Exception, url=" + url + ",param=" + param, ex)
            }
        }
        return result.toString()
    }

    fun sendSSLPost(url: String?, param: String?): String {
        val result = StringBuilder()
        val urlNameString = url + "?" + param
        try {
            log.info("sendSSLPost - {}", urlNameString)
            val sc = SSLContext.getInstance("SSL")
            sc.init(null, arrayOf<TrustManager>(TrustAnyTrustManager()), SecureRandom())
            val console = URL(urlNameString)
            val conn = console.openConnection() as HttpsURLConnection
            conn.setRequestProperty("accept", "*/*")
            conn.setRequestProperty("connection", "Keep-Alive")
            conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)")
            conn.setRequestProperty("Accept-Charset", "utf-8")
            conn.setRequestProperty("contentType", "utf-8")
            conn.setDoOutput(true)
            conn.setDoInput(true)

            conn.setSSLSocketFactory(sc.getSocketFactory())
            conn.setHostnameVerifier(TrustAnyHostnameVerifier())
            conn.connect()
            val `is` = conn.getInputStream()
            val br = BufferedReader(InputStreamReader(`is`))
            var ret: String? = ""
            while ((br.readLine().also { ret = it }) != null) {
                if (ret != null && "" != ret.trim { it <= ' ' }) {
                    result.append(String(ret.toByteArray(charset("ISO-8859-1")), charset("utf-8")))
                }
            }
            log.info("recv - {}", result)
            conn.disconnect()
            br.close()
        } catch (e: ConnectException) {
            log.error("Call HttpUtils.sendSSLPost ConnectException, url=" + url + ",param=" + param, e)
        } catch (e: SocketTimeoutException) {
            log.error("Call HttpUtils.sendSSLPost SocketTimeoutException, url=" + url + ",param=" + param, e)
        } catch (e: IOException) {
            log.error("Call HttpUtils.sendSSLPost IOException, url=" + url + ",param=" + param, e)
        } catch (e: Exception) {
            log.error("Call HttpsUtil.sendSSLPost Exception, url=" + url + ",param=" + param, e)
        }
        return result.toString()
    }

    private class TrustAnyTrustManager : X509TrustManager {
        override fun checkClientTrusted(chain: Array<X509Certificate?>?, authType: String?) {
        }

        override fun checkServerTrusted(chain: Array<X509Certificate?>?, authType: String?) {
        }

        override fun getAcceptedIssuers(): Array<X509Certificate?> {
            return arrayOf<X509Certificate?>()
        }
    }

    private class TrustAnyHostnameVerifier : HostnameVerifier {
        override fun verify(hostname: String?, session: SSLSession?): Boolean {
            return true
        }
    }
}