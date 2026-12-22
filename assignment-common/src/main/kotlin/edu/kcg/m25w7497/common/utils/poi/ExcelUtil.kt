package edu.kcg.m25w7497.common.utils.poi

import edu.kcg.m25w7497.common.annotation.Excel
import edu.kcg.m25w7497.common.annotation.Excel.ColumnType
import edu.kcg.m25w7497.common.annotation.Excels
import edu.kcg.m25w7497.common.config.AssignmentConfig.Companion.downloadPath
import edu.kcg.m25w7497.common.core.domain.AjaxResult
import edu.kcg.m25w7497.common.core.text.Convert.toBigDecimal
import edu.kcg.m25w7497.common.core.text.Convert.toBool
import edu.kcg.m25w7497.common.core.text.Convert.toDouble
import edu.kcg.m25w7497.common.core.text.Convert.toFloat
import edu.kcg.m25w7497.common.core.text.Convert.toInt
import edu.kcg.m25w7497.common.core.text.Convert.toLong
import edu.kcg.m25w7497.common.core.text.Convert.toStr
import edu.kcg.m25w7497.common.exception.CustomException
import edu.kcg.m25w7497.common.utils.DateUtils.parseDate
import edu.kcg.m25w7497.common.utils.DateUtils.parseDateToStr
import edu.kcg.m25w7497.common.utils.DictUtils.getDictLabel
import edu.kcg.m25w7497.common.utils.DictUtils.getDictValue
import edu.kcg.m25w7497.common.utils.StringUtils
import edu.kcg.m25w7497.common.utils.StringUtils.isNotEmpty
import edu.kcg.m25w7497.common.utils.StringUtils.isNotNull
import edu.kcg.m25w7497.common.utils.StringUtils.isNull
import edu.kcg.m25w7497.common.utils.reflect.ReflectUtils
import org.apache.poi.ss.usermodel.*
import org.apache.poi.ss.util.CellRangeAddressList
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.apache.poi.xssf.usermodel.XSSFDataValidation
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.*
import java.lang.Double
import java.lang.Float
import java.lang.reflect.Field
import java.math.BigDecimal
import java.text.DecimalFormat
import java.util.*
import java.util.function.Function
import java.util.stream.Collectors
import kotlin.Any
import kotlin.Array
import kotlin.Boolean
import kotlin.Comparator
import kotlin.Exception
import kotlin.Int
import kotlin.Long
import kotlin.NumberFormatException
import kotlin.String
import kotlin.Throws
import kotlin.arrayOf
import kotlin.math.ceil
import kotlin.math.min
import kotlin.plus
import kotlin.toString

/**
 * Excel related processing
 *
 */
class ExcelUtil<T>
    (
    /**
     * Entity object
     */
    var clazz: Class<*>
) {
    /**
     * Sheet name
     */
    private var sheetName: String? = null

    /**
     * Export type (EXPORT: export data; IMPORT: import template)
     */
    private var type: Excel.Type? = null

    /**
     * Workbook object
     */
    private var wb: Workbook? = null

    /**
     * Sheet object
     */
    private var sheet: Sheet? = null

    /**
     * Style list
     */
    private var styles: MutableMap<String?, CellStyle?>? = null

    /**
     * Import export data list
     */
    private var list: MutableList<T?>? = null

    /**
     * Annotation list
     */
    private var fields: MutableList<Array<Any?>?>? = null

    /**
     * Statistics list
     */
    private val statistics: MutableMap<Int, kotlin.Double> = mutableMapOf()

    fun init(list: MutableList<T?>?, sheetName: String?, type: Excel.Type?) {
        var list = list
        if (list == null) {
            list = ArrayList<T?>()
        }
        this.list = list
        this.sheetName = sheetName
        this.type = type
        createExcelField()
        createWorkbook()
    }

    /**
     * Convert first default index name of excel form to list
     *
     * @param is Input stream
     * @return Converted collection
     */
    @Throws(Exception::class)
    fun importExcel(`is`: InputStream): MutableList<T?> {
        return importExcel(StringUtils.EMPTY, `is`)
    }

    /**
     * Convert specified table index name of excel form to list
     *
     * @param sheetName Table index name
     * @param is Input stream
     * @return Converted collection
     */
    @Throws(Exception::class)
    fun importExcel(sheetName: String?, `is`: InputStream): MutableList<T?> {
        this.type = Excel.Type.IMPORT
        this.wb = WorkbookFactory.create(`is`)
        val list: MutableList<T?> = ArrayList<T?>()
        var sheet: Sheet? = null
        if (isNotEmpty(sheetName)) {
            // If sheet name is specified, get content from that sheet.
            sheet = wb!!.getSheet(sheetName)
        } else {
            // If passed sheet name does not exist, default to first sheet.
            sheet = wb!!.getSheetAt(0)
        }

        if (sheet == null) {
            throw IOException("File sheet does not exist")
        }

        val rows = sheet.getPhysicalNumberOfRows()

        if (rows > 0) {
            // Define a map to store excel column index and field.
            val cellMap: MutableMap<String?, Int?> = HashMap<String?, Int?>()
            // Get header
            val heard = sheet.getRow(0)
            for (i in 0..<heard.getPhysicalNumberOfCells()) {
                val cell = heard.getCell(i)
                if (isNotNull(cell)) {
                    val value: String? = this.getCellValue(heard, i).toString()
                    cellMap.put(value, i)
                } else {
                    cellMap.put(null, i)
                }
            }
            // Process only when data exists, get all fields of class.
            val allFields = clazz.getDeclaredFields()
            // Define a map to store column index and field.
            val fieldsMap: MutableMap<Int?, Field> = HashMap<Int?, Field>()
            for (col in allFields.indices) {
                val field = allFields[col]
                val attr = field.getAnnotation<Excel?>(Excel::class.java)
                if (attr != null && (attr.type == Excel.Type.ALL || attr.type == type)) {
                    // Set class private field accessible.
                    field.setAccessible(true)
                    val column = cellMap.get(attr.name)
                    if (column != null) {
                        fieldsMap.put(column, field)
                    }
                }
            }
            for (i in 1..<rows) {
                // Get data from row 2, default first row is header.
                val row = sheet.getRow(i)
                var entity: T? = null
                for (entry in fieldsMap.entries) {
                    var `val` = this.getCellValue(row, entry.key!!)

                    // Create new instance if not exists.
                    @Suppress("UNCHECKED_CAST")
                    entity = (if (entity == null) clazz.newInstance() as T else entity)
                    // Get corresponding column field from map.
                    val field: Field = fieldsMap.get(entry.key)!!
                    // Get type and set value based on object type.
                    val fieldType = field.getType()
                    if (String::class.java == fieldType) {
                        val s = toStr(`val`)
                        if (StringUtils.endsWith(s, ".0")) {
                            `val` = StringUtils.substringBefore(s, ".0")
                        } else {
                            `val` = toStr(`val`)
                        }
                    } else if ((Integer.TYPE == fieldType || Int::class.java == fieldType) && StringUtils.isNumeric(
                            toStr(`val`)
                        )
                    ) {
                        `val` = toInt(`val`)
                    } else if (java.lang.Long.TYPE == fieldType || Long::class.java == fieldType) {
                        `val` = toLong(`val`)
                    } else if (Double.TYPE == fieldType || kotlin.Double::class.java == fieldType) {
                        `val` = toDouble(`val`)
                    } else if (Float.TYPE == fieldType || kotlin.Float::class.java == fieldType) {
                        `val` = toFloat(`val`)
                    } else if (BigDecimal::class.java == fieldType) {
                        `val` = toBigDecimal(`val`)
                    } else if (Date::class.java == fieldType) {
                        if (`val` is String) {
                            `val` = parseDate(`val`)
                        } else if (`val` is kotlin.Double) {
                            `val` = DateUtil.getJavaDate(`val`)
                        }
                    } else if (java.lang.Boolean.TYPE == fieldType || Boolean::class.java == fieldType) {
                        `val` = toBool(`val`, false)
                    }
                    if (isNotNull(fieldType)) {
                        val attr = field.getAnnotation<Excel>(Excel::class.java)
                        var propertyName = field.getName()
                        if (isNotEmpty(attr.targetAttr)) {
                            propertyName = field.getName() + "." + attr.targetAttr
                        } else if (isNotEmpty(attr.readConverterExp)) {
                            `val` = reverseByExp(toStr(`val`), attr.readConverterExp, attr.separator)
                        } else if (isNotEmpty(attr.dictType)) {
                            `val` = reverseDictByExp(toStr(`val`), attr.dictType, attr.separator)
                        }
                        ReflectUtils.invokeSetter<Any?>(entity, propertyName, `val`)
                    }
                }
                list.add(entity)
            }
        }
        return list
    }

    /**
     * Import list data source into excel form
     *
     * @param list Export data collection
     * @param sheetName Sheet name
     * @return Result
     */
    fun exportExcel(list: MutableList<T?>?, sheetName: String?): AjaxResult {
        this.init(list, sheetName, Excel.Type.EXPORT)
        return exportExcel()
    }

    /**
     * Import list data source into excel form
     *
     * @param sheetName Sheet name
     * @return Result
     */
    fun importTemplateExcel(sheetName: String?): AjaxResult {
        this.init(null, sheetName, Excel.Type.IMPORT)
        return exportExcel()
    }

    /**
     * Import list data source into excel form
     *
     * @return Result
     */
    fun exportExcel(): AjaxResult {
        var out: OutputStream? = null
        try {
            // Get total number of sheets.
            val sheetNo = ceil((list!!.size / sheetSize).toDouble())
            var index = 0
            while (index <= sheetNo) {
                createSheet(sheetNo, index)

                // Create a row
                val row = sheet!!.createRow(0)
                var column = 0
                // Write column header names for each field
                for (os in fields!!) {
                    val excel = os!![1] as Excel
                    this.createCell(excel, row, column++)
                }
                if (Excel.Type.EXPORT == type) {
                    fillExcelData(index, row)
                    addStatisticsRow()
                }
                index++
            }
            val filename = encodingFilename(sheetName)
            out = FileOutputStream(getAbsoluteFile(filename))
            wb!!.write(out)
            return AjaxResult.success(filename)
        } catch (e: Exception) {
            log.error("Export Excel exception{}", e.message)
            throw CustomException("Export Excel failed, please contact administrator!")
        } finally {
            if (wb != null) {
                try {
                    wb!!.close()
                } catch (e1: IOException) {
                    e1.printStackTrace()
                }
            }
            if (out != null) {
                try {
                    out.close()
                } catch (e1: IOException) {
                    e1.printStackTrace()
                }
            }
        }
    }

    /**
     * Fill excel data
     *
     * @param index Index
     * @param row Cell row
     */
    fun fillExcelData(index: Int, row: Row) {
        var row = row
        val startNo: Int = index * sheetSize
        val endNo = min(startNo + sheetSize, list!!.size)
        for (i in startNo..<endNo) {
            row = sheet!!.createRow(i + 1 - startNo)
            // Get export object.
            val vo = list!!.get(i)
            var column = 0
            for (os in fields!!) {
                val field = os!![0] as Field
                val excel = os[1] as Excel
                // Set entity class private property accessible
                field.setAccessible(true)
                this.addCell(excel, row, vo, field, column++)
            }
        }
    }

    /**
     * Create table style
     *
     * @param wb Workbook object
     * @return Style list
     */
    private fun createStyles(wb: Workbook?): MutableMap<String?, CellStyle?> {
        // Write each record, each record corresponds to a row in excel
        val styles: MutableMap<String?, CellStyle?> = HashMap<String?, CellStyle?>()
        var style = wb!!.createCellStyle()
        style.setAlignment(HorizontalAlignment.CENTER)
        style.setVerticalAlignment(VerticalAlignment.CENTER)
        style.setBorderRight(BorderStyle.THIN)
        style.setRightBorderColor(IndexedColors.GREY_50_PERCENT.getIndex())
        style.setBorderLeft(BorderStyle.THIN)
        style.setLeftBorderColor(IndexedColors.GREY_50_PERCENT.getIndex())
        style.setBorderTop(BorderStyle.THIN)
        style.setTopBorderColor(IndexedColors.GREY_50_PERCENT.getIndex())
        style.setBorderBottom(BorderStyle.THIN)
        style.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex())
        val dataFont = wb.createFont()
        dataFont.setFontName("Arial")
        dataFont.setFontHeightInPoints(10.toShort())
        style.setFont(dataFont)
        styles.put("data", style)

        style = wb.createCellStyle()
        style.cloneStyleFrom(styles.get("data"))
        style.setAlignment(HorizontalAlignment.CENTER)
        style.setVerticalAlignment(VerticalAlignment.CENTER)
        style.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex())
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND)
        val headerFont = wb.createFont()
        headerFont.setFontName("Arial")
        headerFont.setFontHeightInPoints(10.toShort())
        headerFont.setBold(true)
        headerFont.setColor(IndexedColors.WHITE.getIndex())
        style.setFont(headerFont)
        styles.put("header", style)

        style = wb.createCellStyle()
        style.setAlignment(HorizontalAlignment.CENTER)
        style.setVerticalAlignment(VerticalAlignment.CENTER)
        val totalFont = wb.createFont()
        totalFont.setFontName("Arial")
        totalFont.setFontHeightInPoints(10.toShort())
        style.setFont(totalFont)
        styles.put("total", style)

        style = wb.createCellStyle()
        style.cloneStyleFrom(styles.get("data"))
        style.setAlignment(HorizontalAlignment.LEFT)
        styles.put("data1", style)

        style = wb.createCellStyle()
        style.cloneStyleFrom(styles.get("data"))
        style.setAlignment(HorizontalAlignment.CENTER)
        styles.put("data2", style)

        style = wb.createCellStyle()
        style.cloneStyleFrom(styles.get("data"))
        style.setAlignment(HorizontalAlignment.RIGHT)
        styles.put("data3", style)

        return styles
    }

    /**
     * Create cell
     */
    fun createCell(attr: Excel, row: Row, column: Int): Cell {
        // Create column
        val cell = row.createCell(column)
        // Write column information
        cell.setCellValue(attr.name)
        setDataValidation(attr, row, column)
        cell.setCellStyle(styles!!.get("header"))
        return cell
    }

    /**
     * Set Cell information
     *
     * @param value Cell value
     * @param attr Annotation related
     * @param cell Cell information
     */
    fun setCellVo(value: Any?, attr: Excel, cell: Cell) {
        if (ColumnType.STRING == attr.cellType) {
            cell.setCellValue(if (isNull(value)) attr.defaultValue else value.toString() + attr.suffix)
        } else if (ColumnType.NUMERIC == attr.cellType) {
            val strValue = edu.kcg.m25w7497.common.core.text.Convert.toStr(value)
            val numValue = if (strValue != null && strValue.contains(".")) {
                edu.kcg.m25w7497.common.core.text.Convert.toDouble(value)
            } else {
                edu.kcg.m25w7497.common.core.text.Convert.toInt(value)?.toDouble()
            }
            if (numValue != null) {
                cell.setCellValue(numValue)
            }
        }
    }

    /**
     * Create table style
     */
    fun setDataValidation(attr: Excel, row: Row, column: Int) {
        if (attr.name.indexOf("Note:") >= 0) {
            sheet!!.setColumnWidth(column, 6000)
        } else {
            // Set column width
            sheet!!.setColumnWidth(column, ((attr.width + 0.72) * 256).toInt())
            row.setHeight((attr.height * 20).toInt().toShort())
        }
        // If prompt message is set, show on mouse hover.
        if (isNotEmpty(attr.prompt)) {
            // Default prompt set for columns 2-101.
            setXSSFPrompt(sheet, "", attr.prompt, 1, 100, column, column)
        }
        // If combo attribute is set, this column can only select, not input
        if (attr.combo.isNotEmpty()) {
            // Default set columns 2-101 can only select, not input.
            setXSSFValidation(sheet, attr.combo.map { it }.toTypedArray(), 1, 100, column, column)
        }
    }

    /**
     * Add cell
     */
    fun addCell(attr: Excel, row: Row, vo: T?, field: Field, column: Int): Cell? {
        var cell: Cell? = null
        try {
            // Set row height
            row.setHeight((attr.height * 20).toInt().toShort())
            // Decide whether to export based on Excel settings, sometimes need to keep empty for user to fill.
            if (attr.isExport) {
                // Create cell
                cell = row.createCell(column)
                val align = attr.align.value()
                cell.setCellStyle(styles!!.get("data" + (if (align >= 1 && align <= 3) align else "")))

                // Used to read property in object
                val value = getTargetValue(vo, field, attr)
                val dateFormat = attr.dateFormat
                val readConverterExp = attr.readConverterExp
                val separator = attr.separator
                val dictType = attr.dictType
                if (isNotEmpty(dateFormat) && isNotNull(value)) {
                    cell.setCellValue(parseDateToStr(dateFormat, value as Date?))
                } else if (isNotEmpty(readConverterExp) && isNotNull(value)) {
                    cell.setCellValue(convertByExp(toStr(value), readConverterExp, separator))
                } else if (isNotEmpty(dictType) && isNotNull(value)) {
                    cell.setCellValue(convertDictByExp(toStr(value), dictType, separator))
                } else if (value is BigDecimal && -1 != attr.scale) {
                    cell.setCellValue((value.setScale(attr.scale, attr.roundingMode)).toString())
                } else {
                    // Set column type
                    setCellVo(value, attr, cell)
                }
                addStatisticsData(column, toStr(value), attr)
            }
        } catch (e: Exception) {
            log.error("Export Excel failed{}", e)
        }
        return cell
    }

    /**
     * Set POI XSSFSheet cell prompt
     *
     * @param sheet Form
     * @param promptTitle Prompt title
     * @param promptContent Prompt content
     * @param firstRow Start row
     * @param endRow End row
     * @param firstCol Start column
     * @param endCol End column
     */
    fun setXSSFPrompt(
        sheet: Sheet?, promptTitle: String?, promptContent: String?, firstRow: Int, endRow: Int,
        firstCol: Int, endCol: Int
    ) {
        val helper = sheet!!.getDataValidationHelper()
        val constraint = helper.createCustomConstraint("DD1")
        val regions = CellRangeAddressList(firstRow, endRow, firstCol, endCol)
        val dataValidation = helper.createValidation(constraint, regions)
        dataValidation.createPromptBox(promptTitle, promptContent)
        dataValidation.setShowPromptBox(true)
        sheet.addValidationData(dataValidation)
    }

    /**
     * Set some column values to only accept preset data, show dropdown.
     *
     * @param sheet Sheet to set.
     * @param textlist Dropdown content
     * @param firstRow Start row
     * @param endRow End row
     * @param firstCol Start column
     * @param endCol End column
     * @return Configured sheet.
     */
    fun setXSSFValidation(
        sheet: Sheet?,
        textlist: Array<String?>?,
        firstRow: Int,
        endRow: Int,
        firstCol: Int,
        endCol: Int
    ) {
        val helper = sheet!!.getDataValidationHelper()
        // Load dropdown content
        val constraint = helper.createExplicitListConstraint(textlist)
        // Set data validation on which cells, four parameters: start row, end row, start column, end column
        val regions = CellRangeAddressList(firstRow, endRow, firstCol, endCol)
        // Data validity object
        val dataValidation = helper.createValidation(constraint, regions)
        // Handle Excel compatibility issues
        if (dataValidation is XSSFDataValidation) {
            dataValidation.setSuppressDropDownArrow(true)
            dataValidation.setShowErrorBox(true)
        } else {
            dataValidation.setSuppressDropDownArrow(false)
        }

        sheet.addValidationData(dataValidation)
    }

    /**
     * Total statistics information
     */
    private fun addStatisticsData(index: Int, text: String?, entity: Excel?) {
        if (entity != null && entity.isStatistics) {
            val currentVal: kotlin.Double = statistics.getOrDefault(index, 0.0)
            try {
                val temp: kotlin.Double = text?.toDouble() ?: 0.0
                statistics[index] = currentVal + temp
            } catch (e: NumberFormatException) {
            }
        }
    }

    /**
     * Create statistics row
     */
    fun addStatisticsRow() {
        if (statistics.size > 0) {
            var cell: Cell? = null
            val row = sheet!!.createRow(sheet!!.lastRowNum + 1)
            val keys = statistics.keys
            cell = row.createCell(0)
            cell.cellStyle = styles!!["total"]!!
            cell.setCellValue("Total")

            for (key in keys) {
                cell = row.createCell(key)
                cell.cellStyle = styles!!["total"]!!
                val doubleVal = statistics[key] ?: 0.0
                cell.setCellValue(doubleVal)
            }
            statistics.clear()
        }
    }

    /**
     * Encode file name
     */
    fun encodingFilename(filename: String?): String {
        var filename = filename
        filename = UUID.randomUUID().toString() + "_" + filename + ".xlsx"
        return filename
    }

    /**
     * Get download path
     *
     * @param filename File name
     */
    fun getAbsoluteFile(filename: String?): String {
        val downloadPath = downloadPath + filename
        val desc = File(downloadPath)
        if (!desc.getParentFile().exists()) {
            desc.getParentFile().mkdirs()
        }
        return downloadPath
    }

    /**
     * Get property value in bean
     *
     * @param vo Entity object
     * @param field Field
     * @param excel Annotation
     * @return Final property value
     * @throws Exception
     */
    @Throws(Exception::class)
    private fun getTargetValue(vo: T?, field: Field, excel: Excel): Any? {
        var o = field.get(vo)
        if (isNotEmpty(excel.targetAttr)) {
            val target = excel.targetAttr
            if (target.indexOf(".") > -1) {
                val targets = target.split("[.]".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                for (name in targets) {
                    o = getValue(o, name)
                }
            } else {
                o = getValue(o, target)
            }
        }
        return o
    }

    /**
     * Get value in the form of class property get method
     *
     * @param o
     * @param name
     * @return value
     * @throws Exception
     */
    @Throws(Exception::class)
    private fun getValue(o: Any, name: String): Any {
        var o = o
        if (isNotEmpty(name)) {
            val clazz: Class<*> = o.javaClass
            val field = clazz.getDeclaredField(name)
            field.setAccessible(true)
            o = field.get(o)
        }
        return o
    }

    /**
     * Get all defined fields
     */
    private fun createExcelField() {
        this.fields = ArrayList<Array<Any?>?>()
        val tempFields: MutableList<Field> = ArrayList<Field>()
        tempFields.addAll(Arrays.asList<Field>(*clazz.getSuperclass().getDeclaredFields()))
        tempFields.addAll(Arrays.asList<Field>(*clazz.getDeclaredFields()))
        for (field in tempFields) {
            // Single Annotation
            if (field.isAnnotationPresent(Excel::class.java)) {
                putToField(field, field.getAnnotation<Excel?>(Excel::class.java))
            }

            // Multiple Annotations
            if (field.isAnnotationPresent(Excels::class.java)) {
                val attrs = field.getAnnotation<Excels>(Excels::class.java)
                val excels: Array<Excel> = attrs.value.map { it }.toTypedArray()
                for (excel in excels) {
                    putToField(field, excel)
                }
            }
        }
        this.fields = this.fields!!.stream()
            .sorted(Comparator.comparing<Array<Any?>?, Int?>(Function { objects: Array<Any?>? -> (objects!![1] as Excel).sort }))
            .collect(Collectors.toList())
    }

    /**
     * Put into Field collection
     */
    private fun putToField(field: Field, attr: Excel?) {
        if (attr != null && (attr.type == Excel.Type.ALL || attr.type == type)) {
            this.fields!!.add(arrayOf<Any?>(field, attr))
        }
    }

    /**
     * Create a Workbook
     */
    fun createWorkbook() {
        this.wb = SXSSFWorkbook(500)
    }

    /**
     * Create Sheet
     *
     * @param sheetNo Sheet count
     * @param index Index
     */
    fun createSheet(sheetNo: kotlin.Double, index: Int) {
        this.sheet = wb!!.createSheet()
        this.styles = createStyles(wb)
        // Set Sheet name.
        if (sheetNo == 0.0) {
            wb!!.setSheetName(index, sheetName)
        } else {
            wb!!.setSheetName(index, sheetName + index)
        }
    }

    /**
     * Get Cell value
     *
     * @param row Row to get
     * @param column Column number to get
     * @return Cell value
     */
    fun getCellValue(row: Row?, column: Int): Any? {
        if (row == null) {
            return row
        }
        var `val`: Any? = ""
        try {
            val cell = row.getCell(column)
            if (isNotNull(cell)) {
                if (cell.getCellType() == CellType.NUMERIC || cell.getCellType() == CellType.FORMULA) {
                    `val` = cell.getNumericCellValue()
                    if (DateUtil.isCellDateFormatted(cell)) {
                        `val` = DateUtil.getJavaDate(`val`) // POI Excel date format conversion
                    } else {
                        if (`val` % 1 > 0) {
                            `val` = BigDecimal(`val`.toString())
                        } else {
                            `val` = DecimalFormat("0").format(`val`)
                        }
                    }
                } else if (cell.getCellType() == CellType.STRING) {
                    `val` = cell.getStringCellValue()
                } else if (cell.getCellType() == CellType.BOOLEAN) {
                    `val` = cell.getBooleanCellValue()
                } else if (cell.getCellType() == CellType.ERROR) {
                    `val` = cell.getErrorCellValue()
                }
            }
        } catch (e: Exception) {
            return `val`
        }
        return `val`
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(ExcelUtil::class.java)

        /**
         * Excel sheet max rows, default 65536
         */
        const val sheetSize: Int = 65536

        /**
         * Number format
         */
        private val DOUBLE_FORMAT = DecimalFormat("######0.00")

        /**
         * Parse export value 0=Male,1=Female,2=Unknown
         *
         * @param propertyValue Parameter value
         * @param converterExp Translate Annotation
         * @param separator Separator
         * @return Parsed value
         */
        fun convertByExp(propertyValue: String?, converterExp: String, separator: String?): String {
            val propertyString = StringBuilder()
            val convertSource = converterExp.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            for (item in convertSource) {
                val itemArray = item.split("=".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                if (StringUtils.containsAny(separator, propertyValue)) {
                    for (value in propertyValue!!.split(separator!!.toRegex()).dropLastWhile { it.isEmpty() }
                        .toTypedArray()) {
                        if (itemArray[0] == value) {
                            propertyString.append(itemArray[1] + separator)
                            break
                        }
                    }
                } else {
                    if (itemArray[0] == propertyValue) {
                        return itemArray[1]
                    }
                }
            }
            return StringUtils.stripEnd(propertyString.toString(), separator) ?: ""
        }

        /**
         * Reverse parse value Male=0,Female=1,Unknown=2
         *
         * @param propertyValue Parameter value
         * @param converterExp Translate Annotation
         * @param separator Separator
         * @return Parsed value
         */
        fun reverseByExp(propertyValue: String?, converterExp: String, separator: String?): String {
            val propertyString = StringBuilder()
            val convertSource = converterExp.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            for (item in convertSource) {
                val itemArray = item.split("=".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                if (StringUtils.containsAny(separator, propertyValue)) {
                    for (value in propertyValue!!.split(separator!!.toRegex()).dropLastWhile { it.isEmpty() }
                        .toTypedArray()) {
                        if (itemArray[1] == value) {
                            propertyString.append(itemArray[0] + separator)
                            break
                        }
                    }
                } else {
                    if (itemArray[1] == propertyValue) {
                        return itemArray[0]
                    }
                }
            }
            return StringUtils.stripEnd(propertyString.toString(), separator) ?: ""
        }

        /**
         * Parse Dictionary value
         *
         * @param dictValue Dictionary value
         * @param dictType Dictionary type
         * @param separator Separator
         * @return Dictionary label
         */
        fun convertDictByExp(dictValue: String?, dictType: String?, separator: String?): String? {
            return getDictLabel(dictType, dictValue, separator)
        }

        /**
         * Reverse parse Dictionary value
         *
         * @param dictLabel Dictionary label
         * @param dictType Dictionary type
         * @param separator Separator
         * @return Dictionary value
         */
        fun reverseDictByExp(dictLabel: String?, dictType: String?, separator: String?): String? {
            return getDictValue(dictType, dictLabel, separator)
        }
    }
}