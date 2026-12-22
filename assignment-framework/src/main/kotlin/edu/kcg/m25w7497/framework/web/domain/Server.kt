package edu.kcg.m25w7497.framework.web.domain

import edu.kcg.m25w7497.common.utils.Arith.div
import edu.kcg.m25w7497.common.utils.Arith.mul
import edu.kcg.m25w7497.common.utils.ip.IpUtils.hostIp
import edu.kcg.m25w7497.common.utils.ip.IpUtils.hostName
import edu.kcg.m25w7497.framework.web.domain.server.*
import oshi.SystemInfo
import oshi.hardware.CentralProcessor
import oshi.hardware.GlobalMemory
import oshi.software.os.OperatingSystem
import oshi.util.Util
import java.net.UnknownHostException
import java.util.*

/**
 * Server related information
 *
 */
class Server {
    /**
     * CPU related information
     */
    private var cpu = Cpu()

    /**
     * Memory related information
     */
    private var mem = Mem()

    /**
     * JVM related information
     */
    private var jvm = Jvm()

    /**
     * Server related information
     */
    private var sys = Sys()

    /**
     * Disk related information
     */
    private var sysFiles: MutableList<SysFile?> = LinkedList<SysFile?>()

    fun getCpu(): Cpu? {
        return cpu
    }

    fun setCpu(cpu: Cpu) {
        this.cpu = cpu
    }

    fun getMem(): Mem? {
        return mem
    }

    fun setMem(mem: Mem) {
        this.mem = mem
    }

    fun getJvm(): Jvm? {
        return jvm
    }

    fun setJvm(jvm: Jvm) {
        this.jvm = jvm
    }

    fun getSys(): Sys? {
        return sys
    }

    fun setSys(sys: Sys) {
        this.sys = sys
    }

    fun getSysFiles(): MutableList<SysFile?>? {
        return sysFiles
    }

    fun setSysFiles(sysFiles: MutableList<SysFile?>) {
        this.sysFiles = sysFiles
    }

    @Throws(Exception::class)
    fun copyTo() {
        val si = SystemInfo()
        val hal = si.getHardware()

        setCpuInfo(hal.getProcessor())

        setMemInfo(hal.getMemory())

        setSysInfo()

        setJvmInfo()

        setSysFiles(si.getOperatingSystem())
    }

    /**
     * Set CPU information
     */
    private fun setCpuInfo(processor: CentralProcessor) {
        // CPU information
        val prevTicks = processor.getSystemCpuLoadTicks()
        Util.sleep(OSHI_WAIT_SECOND.toLong())
        val ticks = processor.getSystemCpuLoadTicks()
        val nice = ticks[CentralProcessor.TickType.NICE.ordinal] - prevTicks[CentralProcessor.TickType.NICE.ordinal]
        val irq = ticks[CentralProcessor.TickType.IRQ.ordinal] - prevTicks[CentralProcessor.TickType.IRQ.ordinal]
        val softirq = ticks[CentralProcessor.TickType.SOFTIRQ.ordinal] - prevTicks[CentralProcessor.TickType.SOFTIRQ.ordinal]
        val steal = ticks[CentralProcessor.TickType.STEAL.ordinal] - prevTicks[CentralProcessor.TickType.STEAL.ordinal]
        val cSys = ticks[CentralProcessor.TickType.SYSTEM.ordinal] - prevTicks[CentralProcessor.TickType.SYSTEM.ordinal]
        val user = ticks[CentralProcessor.TickType.USER.ordinal] - prevTicks[CentralProcessor.TickType.USER.ordinal]
        val iowait = ticks[CentralProcessor.TickType.IOWAIT.ordinal] - prevTicks[CentralProcessor.TickType.IOWAIT.ordinal]
        val idle = ticks[CentralProcessor.TickType.IDLE.ordinal] - prevTicks[CentralProcessor.TickType.IDLE.ordinal]
        val totalCpu = user + nice + cSys + idle + iowait + irq + softirq + steal
        cpu.cpuNum = processor.getLogicalProcessorCount()
        cpu.setTotal(totalCpu.toDouble())
        cpu.sys = cSys.toDouble()
        cpu.used = user.toDouble()
        cpu.wait = iowait.toDouble()
        cpu.free = idle.toDouble()
    }

    /**
     * Set memory information
     */
    private fun setMemInfo(memory: GlobalMemory) {
        mem.setTotal(memory.getTotal())
        mem.setUsed(memory.getTotal() - memory.getAvailable())
        mem.setFree(memory.getAvailable())
    }

    /**
     * Set server information
     */
    private fun setSysInfo() {
        val props = System.getProperties()
        sys.computerName = hostName
        sys.computerIp = hostIp
        sys.osName = props.getProperty("os.name")
        sys.osArch = props.getProperty("os.arch")
        sys.userDir = props.getProperty("user.dir")
    }

    /**
     * Set Java Virtual Machine
     */
    @Throws(UnknownHostException::class)
    private fun setJvmInfo() {
        val props = System.getProperties()
        jvm.setTotal(Runtime.getRuntime().totalMemory().toDouble())
        jvm.setMax(Runtime.getRuntime().maxMemory().toDouble())
        jvm.setFree(Runtime.getRuntime().freeMemory().toDouble())
        jvm.version = props.getProperty("java.version")
        jvm.home = props.getProperty("java.home")
    }

    /**
     * Set disk information
     */
    private fun setSysFiles(os: OperatingSystem) {
        val fileSystem = os.getFileSystem()
        val fsArray = fileSystem.getFileStores()
        for (fs in fsArray) {
            val free = fs.getUsableSpace()
            val total = fs.getTotalSpace()
            val used = total - free
            val sysFile = SysFile()
            sysFile.dirName = fs.getMount()
            sysFile.sysTypeName = fs.getType()
            sysFile.typeName = fs.getName()
            sysFile.total = convertFileSize(total)
            sysFile.free = convertFileSize(free)
            sysFile.used = convertFileSize(used)
            sysFile.usage = mul(div(used.toDouble(), total.toDouble(), 4), 100.0)
            sysFiles.add(sysFile)
        }
    }

    /**
     * Byte conversion
     *
     * @param size Byte size
     * @return Converted value
     */
    fun convertFileSize(size: Long): String {
        val kb: Long = 1024
        val mb = kb * 1024
        val gb = mb * 1024
        if (size >= gb) {
            return String.format("%.1f GB", size.toFloat() / gb)
        } else if (size >= mb) {
            val f = size.toFloat() / mb
            return String.format(if (f > 100) "%.0f MB" else "%.1f MB", f)
        } else if (size >= kb) {
            val f = size.toFloat() / kb
            return String.format(if (f > 100) "%.0f KB" else "%.1f KB", f)
        } else {
            return String.format("%d B", size)
        }
    }

    companion object {
        private const val OSHI_WAIT_SECOND = 1000
    }
}
