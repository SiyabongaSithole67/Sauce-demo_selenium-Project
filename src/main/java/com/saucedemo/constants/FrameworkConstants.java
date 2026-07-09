package com.saucedemo.constants;

public class FrameworkConstants {

    private FrameworkConstants() {}

    // Config paths — used by ConfigReader
    public static final String CONFIG_PATH = "src/test/java/com/saucedemo/test/config/";
    public static final String QA_CONFIG   = CONFIG_PATH + "qa.properties";
    public static final String UAT_CONFIG  = CONFIG_PATH + "uat.properties";
    public static final String PROD_CONFIG = CONFIG_PATH + "prod.properties";

    // Test data paths — used by ExcelUtils and JsonUtils
    public static final String TEST_DATA_PATH  = "src/test/java/com/saucedemo/test/testdata/";
    public static final String LOGIN_DATA      = TEST_DATA_PATH + "loginData.json";
    public static final String CHECKOUT_DATA   = TEST_DATA_PATH + "checkoutData.xlsx";

    // Retry count — used by RetryExtension later
    public static final int RETRY_COUNT = 2;
}
