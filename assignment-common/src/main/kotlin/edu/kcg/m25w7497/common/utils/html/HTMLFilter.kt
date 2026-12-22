package edu.kcg.m25w7497.common.utils.html

import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import java.util.regex.Matcher
import java.util.regex.Pattern

/**
 * HTML filter, used to remove XSS vulnerability risks.
 *
 */
class HTMLFilter {
    /**
     * set of allowed html elements, along with allowed attributes for each element
     */
    private val vAllowed: MutableMap<String?, MutableList<String?>?>

    /**
     * counts of open tags for each (allowable) html element
     */
    private val vTagCounts: MutableMap<String?, Int?> = HashMap<String?, Int?>()

    /**
     * html elements which must always be self-closing (e.g. "<img></img>")
     */
    private val vSelfClosingTags: Array<String?>

    /**
     * html elements which must always have separate opening and closing tags (e.g. "****")
     */
    private val vNeedClosingTags: Array<String?>

    /**
     * set of disallowed html elements
     */
    private val vDisallowed: Array<String?>

    /**
     * attributes which should be checked for valid protocols
     */
    private val vProtocolAtts: Array<String?>

    /**
     * allowed protocols
     */
    private val vAllowedProtocols: Array<String?>

    /**
     * tags which should be removed if they contain no content (e.g. "****" or "****")
     */
    private val vRemoveBlanks: Array<String>

    /**
     * entities allowed within html markup
     */
    private val vAllowedEntities: Array<String?>

    /**
     * flag determining whether comments are allowed in input String.
     */
    val isStripComments: Boolean
    private val encodeQuotes: Boolean

    /**
     * flag determining whether to try to make tags when presented with "unbalanced" angle brackets (e.g. "**** "
     * becomes "** text **"). If set to false, unbalanced angle brackets will be html escaped.
     */
    val isAlwaysMakeTags: Boolean

    /**
     * Default constructor.
     */
    constructor() {
        vAllowed = HashMap<String?, MutableList<String?>?>()

        val a_atts = ArrayList<String?>()
        a_atts.add("href")
        a_atts.add("target")
        vAllowed.put("a", a_atts)

        val img_atts = ArrayList<String?>()
        img_atts.add("src")
        img_atts.add("width")
        img_atts.add("height")
        img_atts.add("alt")
        vAllowed.put("img", img_atts)

        val no_atts = ArrayList<String?>()
        vAllowed.put("b", no_atts)
        vAllowed.put("strong", no_atts)
        vAllowed.put("i", no_atts)
        vAllowed.put("em", no_atts)

        vSelfClosingTags = arrayOf<String?>("img")
        vNeedClosingTags = arrayOf<String?>("a", "b", "strong", "i", "em")
        vDisallowed = arrayOf<String?>()
        vAllowedProtocols = arrayOf<String?>("http", "mailto", "https") // no ftp.
        vProtocolAtts = arrayOf<String?>("src", "href")
        vRemoveBlanks = arrayOf<String>("a", "b", "strong", "i", "em")
        vAllowedEntities = arrayOf<String?>("amp", "gt", "lt", "quot")
        this.isStripComments = true
        encodeQuotes = true
        this.isAlwaysMakeTags = false
    }

    /**
     * Map-parameter configurable constructor.
     *
     * @param conf map containing configuration. keys match field names.
     */
    constructor(conf: MutableMap<String?, Any?>) {
        assert(conf.containsKey("vAllowed")) { "configuration requires vAllowed" }
        assert(conf.containsKey("vSelfClosingTags")) { "configuration requires vSelfClosingTags" }
        assert(conf.containsKey("vNeedClosingTags")) { "configuration requires vNeedClosingTags" }
        assert(conf.containsKey("vDisallowed")) { "configuration requires vDisallowed" }
        assert(conf.containsKey("vAllowedProtocols")) { "configuration requires vAllowedProtocols" }
        assert(conf.containsKey("vProtocolAtts")) { "configuration requires vProtocolAtts" }
        assert(conf.containsKey("vRemoveBlanks")) { "configuration requires vRemoveBlanks" }
        assert(conf.containsKey("vAllowedEntities")) { "configuration requires vAllowedEntities" }

        vAllowed =
            Collections.unmodifiableMap<String?, MutableList<String?>?>(conf.get("vAllowed") as HashMap<String?, MutableList<String?>?>?)
        vSelfClosingTags = conf.get("vSelfClosingTags") as Array<String?>
        vNeedClosingTags = conf.get("vNeedClosingTags") as Array<String?>
        vDisallowed = conf.get("vDisallowed") as Array<String?>
        vAllowedProtocols = conf.get("vAllowedProtocols") as Array<String?>
        vProtocolAtts = conf.get("vProtocolAtts") as Array<String?>
        vRemoveBlanks = conf.get("vRemoveBlanks") as Array<String>
        vAllowedEntities = conf.get("vAllowedEntities") as Array<String?>
        this.isStripComments = (if (conf.containsKey("stripComment")) conf.get("stripComment") as Boolean? else true)!!
        encodeQuotes = (if (conf.containsKey("encodeQuotes")) conf.get("encodeQuotes") as Boolean? else true)!!
        this.isAlwaysMakeTags =
            (if (conf.containsKey("alwaysMakeTags")) conf.get("alwaysMakeTags") as Boolean? else true)!!
    }

    private fun reset() {
        vTagCounts.clear()
    }

    // ---------------------------------------------------------------
    /**
     * given a user submitted input String, filter out any invalid or restricted html.
     *
     * @param input text (i.e. submitted by a user) than may contain html
     * @return "clean" version of input, with only valid, whitelisted html elements allowed
     */
    fun filter(input: String?): String? {
        if (input == null) {
            return null
        }
        reset()
        var s = input

        s = escapeComments(s)

        s = balanceHTML(s)

        s = checkTags(s)

        s = processRemoveBlanks(s)

        // s = validateEntities(s);
        return s
    }

    private fun escapeComments(s: String): String {
        val m: Matcher = P_COMMENTS.matcher(s)
        val buf = StringBuffer()
        if (m.find()) {
            val match = m.group(1) // (.*?)
            m.appendReplacement(buf, Matcher.quoteReplacement("<!--" + htmlSpecialChars(match) + "-->"))
        }
        m.appendTail(buf)

        return buf.toString()
    }

    private fun balanceHTML(s: String): String {
        var s = s
        if (this.isAlwaysMakeTags) {
            //
            // try and form html
            //
            s = regexReplace(P_END_ARROW, "", s)
            // Do not append closing tags
            s = regexReplace(P_BODY_TO_END, "<$1>", s)
            s = regexReplace(P_XML_CONTENT, "$1<$2", s)
        } else {
            //
            // escape stray brackets
            //
            s = regexReplace(P_STRAY_LEFT_ARROW, "&lt;$1", s)
            s = regexReplace(P_STRAY_RIGHT_ARROW, "$1$2&gt;<", s)

            //
            // the last regexp causes '<>' entities to appear
            // (we need to do a lookahead assertion so that the last bracket can
            // be used in the next pass of the regexp)
            //
            s = regexReplace(P_BOTH_ARROWS, "", s)
        }

        return s
    }

    private fun checkTags(s: String): String {
        var s = s
        val m: Matcher = P_TAGS.matcher(s)

        val buf = StringBuffer()
        while (m.find()) {
            var replaceStr = m.group(1)
            replaceStr = processTag(replaceStr)
            m.appendReplacement(buf, Matcher.quoteReplacement(replaceStr))
        }
        m.appendTail(buf)

        // these get tallied in processTag
        // (remember to reset before subsequent calls to filter method)
        val sBuilder = StringBuilder(buf.toString())
        for (key in vTagCounts.keys) {
            for (ii in 0..<vTagCounts.get(key)!!) {
                sBuilder.append("</").append(key).append(">")
            }
        }
        s = sBuilder.toString()

        return s
    }

    private fun processRemoveBlanks(s: String): String {
        var result = s
        for (tag in vRemoveBlanks) {
            if (!P_REMOVE_PAIR_BLANKS.containsKey(tag)) {
                P_REMOVE_PAIR_BLANKS.putIfAbsent(tag, Pattern.compile("<" + tag + "(\\s[^>]*)?></" + tag + ">"))
            }
            result = Companion.regexReplace(P_REMOVE_PAIR_BLANKS.get(tag)!!, "", result)
            if (!P_REMOVE_SELF_BLANKS.containsKey(tag)) {
                P_REMOVE_SELF_BLANKS.putIfAbsent(tag, Pattern.compile("<" + tag + "(\\s[^>]*)?/>"))
            }
            result = Companion.regexReplace(P_REMOVE_SELF_BLANKS.get(tag)!!, "", result)
        }

        return result
    }

    private fun processTag(s: String): String {
        // ending tags
        var m: Matcher = P_END_TAG.matcher(s)
        if (m.find()) {
            val name = m.group(1).lowercase(Locale.getDefault())
            if (allowed(name)) {
                if (false == inArray(name, vSelfClosingTags)) {
                    if (vTagCounts.containsKey(name)) {
                        vTagCounts.put(name, vTagCounts.get(name)!! - 1)
                        return "</" + name + ">"
                    }
                }
            }
        }

        // starting tags
        m = P_START_TAG.matcher(s)
        if (m.find()) {
            val name = m.group(1).lowercase(Locale.getDefault())
            val body = m.group(2)
            var ending = m.group(3)

            // debug( "in a starting tag, name='" + name + "'; body='" + body + "'; ending='" + ending + "'" );
            if (allowed(name)) {
                val params = StringBuilder()

                val m2: Matcher = P_QUOTED_ATTRIBUTES.matcher(body)
                val m3: Matcher = P_UNQUOTED_ATTRIBUTES.matcher(body)
                val paramNames: MutableList<String?> = ArrayList<String?>()
                val paramValues: MutableList<String> = ArrayList<String>()
                while (m2.find()) {
                    paramNames.add(m2.group(1)) // ([a-z0-9]+)
                    paramValues.add(m2.group(3)) // (.*?)
                }
                while (m3.find()) {
                    paramNames.add(m3.group(1)) // ([a-z0-9]+)
                    paramValues.add(m3.group(3)) // ([^"\s']+)
                }

                var paramName: String
                var paramValue: String
                for (ii in paramNames.indices) {
                    paramName = paramNames.get(ii)!!.lowercase(Locale.getDefault())
                    paramValue = paramValues.get(ii)

                    // debug( "paramName='" + paramName + "'" );
                    // debug( "paramValue='" + paramValue + "'" );
                    // debug( "allowed? " + vAllowed.get( name ).contains( paramName ) );
                    if (allowedAttribute(name, paramName)) {
                        if (inArray(paramName, vProtocolAtts)) {
                            paramValue = processParamProtocol(paramValue)
                        }
                        params.append(' ').append(paramName).append("=\"").append(paramValue).append("\"")
                    }
                }

                if (inArray(name, vSelfClosingTags)) {
                    ending = " /"
                }

                if (inArray(name, vNeedClosingTags)) {
                    ending = ""
                }

                if (ending == null || ending.length < 1) {
                    if (vTagCounts.containsKey(name)) {
                        vTagCounts.put(name, vTagCounts.get(name)!! + 1)
                    } else {
                        vTagCounts.put(name, 1)
                    }
                } else {
                    ending = " /"
                }
                return "<" + name + params + ending + ">"
            } else {
                return ""
            }
        }

        // comments
        m = P_COMMENT.matcher(s)
        if (!this.isStripComments && m.find()) {
            return "<" + m.group() + ">"
        }

        return ""
    }

    private fun processParamProtocol(s: String): String {
        var s = s
        s = decodeEntities(s)
        val m: Matcher = P_PROTOCOL.matcher(s)
        if (m.find()) {
            val protocol = m.group(1)
            if (!inArray(protocol, vAllowedProtocols)) {
                // bad protocol, turn into local anchor link instead
                s = "#" + s.substring(protocol.length + 1)
                if (s.startsWith("#//")) {
                    s = "#" + s.substring(3)
                }
            }
        }

        return s
    }

    private fun decodeEntities(s: String): String {
        var s = s
        var buf = StringBuffer()

        var m: Matcher = P_ENTITY.matcher(s)
        while (m.find()) {
            val match = m.group(1)
            val decimal = Integer.decode(match)
            m.appendReplacement(buf, Matcher.quoteReplacement(chr(decimal)))
        }
        m.appendTail(buf)
        s = buf.toString()

        buf = StringBuffer()
        m = P_ENTITY_UNICODE.matcher(s)
        while (m.find()) {
            val match = m.group(1)
            val decimal = match.toInt(16)
            m.appendReplacement(buf, Matcher.quoteReplacement(chr(decimal)))
        }
        m.appendTail(buf)
        s = buf.toString()

        buf = StringBuffer()
        m = P_ENCODE.matcher(s)
        while (m.find()) {
            val match = m.group(1)
            val decimal = match.toInt(16)
            m.appendReplacement(buf, Matcher.quoteReplacement(chr(decimal)))
        }
        m.appendTail(buf)
        s = buf.toString()

        s = validateEntities(s)
        return s
    }

    private fun validateEntities(s: String): String {
        val buf = StringBuffer()

        // validate entities throughout the string
        val m: Matcher = P_VALID_ENTITIES.matcher(s)
        while (m.find()) {
            val one = m.group(1) // ([^&;]*)
            val two = m.group(2) // (?=(;|&|$))
            m.appendReplacement(buf, Matcher.quoteReplacement(checkEntity(one, two)))
        }
        m.appendTail(buf)

        return encodeQuotes(buf.toString())
    }

    private fun encodeQuotes(s: String): String {
        if (encodeQuotes) {
            val buf = StringBuffer()
            val m: Matcher = P_VALID_QUOTES.matcher(s)
            while (m.find()) {
                val one = m.group(1) // (>|^)
                val two = m.group(2) // ([^<]+?)
                val three = m.group(3) // (<|$)
                // Do not replace double quotes with &quot; to prevent invalid json format regexReplace(P_QUOTE, "&quot;", two)
                m.appendReplacement(buf, Matcher.quoteReplacement(one + two + three))
            }
            m.appendTail(buf)
            return buf.toString()
        } else {
            return s
        }
    }

    private fun checkEntity(preamble: String?, term: String?): String {
        return if (";" == term && isValidEntity(preamble)) '&'.toString() + preamble else "&amp;" + preamble
    }

    private fun isValidEntity(entity: String?): Boolean {
        return inArray(entity, vAllowedEntities)
    }

    private fun allowed(name: String): Boolean {
        return (vAllowed.isEmpty() || vAllowed.containsKey(name)) && !inArray(name, vDisallowed)
    }

    private fun allowedAttribute(name: String, paramName: String): Boolean {
        return allowed(name) && (vAllowed.isEmpty() || vAllowed.get(name)!!.contains(paramName))
    }

    companion object {
        /**
         * regex flag union representing /si modifiers in php
         */
        private val REGEX_FLAGS_SI = Pattern.CASE_INSENSITIVE or Pattern.DOTALL
        private val P_COMMENTS: Pattern = Pattern.compile("<!--(.*?)-->", Pattern.DOTALL)
        private val P_COMMENT: Pattern = Pattern.compile("^!--(.*)--$", REGEX_FLAGS_SI)
        private val P_TAGS: Pattern = Pattern.compile("<(.*?)>", Pattern.DOTALL)
        private val P_END_TAG: Pattern = Pattern.compile("^/([a-z0-9]+)", REGEX_FLAGS_SI)
        private val P_START_TAG: Pattern = Pattern.compile("^([a-z0-9]+)(.*?)(/?)$", REGEX_FLAGS_SI)
        private val P_QUOTED_ATTRIBUTES: Pattern = Pattern.compile("([a-z0-9]+)=([\"'])(.*?)\\2", REGEX_FLAGS_SI)
        private val P_UNQUOTED_ATTRIBUTES: Pattern = Pattern.compile("([a-z0-9]+)(=)([^\"\\s']+)", REGEX_FLAGS_SI)
        private val P_PROTOCOL: Pattern = Pattern.compile("^([^:]+):", REGEX_FLAGS_SI)
        private val P_ENTITY: Pattern = Pattern.compile("&#(\\d+);?")
        private val P_ENTITY_UNICODE: Pattern = Pattern.compile("&#x([0-9a-f]+);?")
        private val P_ENCODE: Pattern = Pattern.compile("%([0-9a-f]{2});?")
        private val P_VALID_ENTITIES: Pattern = Pattern.compile("&([^&;]*)(?=(;|&|$))")
        private val P_VALID_QUOTES: Pattern = Pattern.compile("(>|^)([^<]+?)(<|$)", Pattern.DOTALL)
        private val P_END_ARROW: Pattern = Pattern.compile("^>")
        private val P_BODY_TO_END: Pattern = Pattern.compile("<([^>]*?)(?=<|$)")
        private val P_XML_CONTENT: Pattern = Pattern.compile("(^|>)([^<]*?)(?=>)")
        private val P_STRAY_LEFT_ARROW: Pattern = Pattern.compile("<([^>]*?)(?=<|$)")
        private val P_STRAY_RIGHT_ARROW: Pattern = Pattern.compile("(^|>)([^<]*?)(?=>)")
        private val P_AMP: Pattern = Pattern.compile("&")
        private val P_QUOTE: Pattern = Pattern.compile("\"")
        private val P_LEFT_ARROW: Pattern = Pattern.compile("<")
        private val P_RIGHT_ARROW: Pattern = Pattern.compile(">")
        private val P_BOTH_ARROWS: Pattern = Pattern.compile("<>")

        // @xxx could grow large... maybe use sesat's ReferenceMap
        private val P_REMOVE_PAIR_BLANKS: ConcurrentMap<String?, Pattern?> = ConcurrentHashMap<String?, Pattern?>()
        private val P_REMOVE_SELF_BLANKS: ConcurrentMap<String?, Pattern?> = ConcurrentHashMap<String?, Pattern?>()

        // ---------------------------------------------------------------
        // my versions of some PHP library functions
        fun chr(decimal: Int): String {
            return decimal.toChar().toString()
        }

        fun htmlSpecialChars(s: String): String? {
            var result = s
            result = regexReplace(P_AMP, "&amp;", result)
            result = regexReplace(P_QUOTE, "&quot;", result)
            result = regexReplace(P_LEFT_ARROW, "&lt;", result)
            result = regexReplace(P_RIGHT_ARROW, "&gt;", result)
            return result
        }

        private fun regexReplace(regex_pattern: Pattern, replacement: String, s: String): String {
            val m = regex_pattern.matcher(s)
            return m.replaceAll(replacement)
        }

        private fun inArray(s: String?, array: Array<String?>): Boolean {
            for (item in array) {
                if (item != null && item == s) {
                    return true
                }
            }
            return false
        }
    }
}