package main.test;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses(ProductStockTestSuite.class)
public class ProductStockTestSuite {
    // This suite will run all tests in ProductStockTest
}
