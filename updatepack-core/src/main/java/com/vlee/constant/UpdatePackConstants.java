package com.vlee.constant;

public class UpdatePackConstants {

    /* 状态 */
    public static final String STATUS_PACKING = "packing";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_FAILED = "failed";

    /* 源码路径标记 */
    public static final String SRC_JAVA = "src/main/java/";
    public static final String SRC_RESOURCES = "src/main/resources/";
    public static final String SRC_WEBAPP = "src/main/webapp/";

    /* 输出路径 */
    public static final String WEB_INF_CLASSES = "WEB-INF/classes/";
    public static final String TARGET_CLASSES = "target/classes";

    /* 文件扩展名 */
    public static final String EXT_CLASS = ".class";
    public static final String README_FILE = "更新说明.txt";

    /* 日期格式 */
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIMESTAMP_FORMAT = "yyyyMMdd_HHmmss";

    /* IO */
    public static final int BUFFER_SIZE = 4096;
    public static final int MAX_LOG_LENGTH = 6000;

    /* 扫描 */
    public static final int SCAN_DEPTH = 5;
}
