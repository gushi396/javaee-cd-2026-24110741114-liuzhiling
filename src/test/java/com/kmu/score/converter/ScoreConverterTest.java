package com.kmu.score.converter;

import org.apache.struts2.conversion.TypeConversionException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** 成绩类型转换器的单元测试：全角、小数位、非数字、空值、转回字符串。 */
public class ScoreConverterTest {

    private final ScoreConverter converter = new ScoreConverter();

    @Test
    public void plainNumberIsParsed() {
        assertEquals(85.0, (Double) converter.convertFromString(null, new String[]{"85"}, Double.class), 0.001);
    }

    @Test
    public void oneDecimalIsAccepted() {
        assertEquals(88.5, (Double) converter.convertFromString(null, new String[]{"88.5"}, Double.class), 0.001);
    }

    @Test
    public void fullWidthDigitsAndDotAreNormalized() {
        assertEquals(85.5, (Double) converter.convertFromString(null, new String[]{"８５．５"}, Double.class), 0.001);
    }

    @Test
    public void blankValueReturnsNull() {
        assertNull(converter.convertFromString(null, new String[]{"  "}, Double.class));
        assertNull(converter.convertFromString(null, new String[0], Double.class));
    }

    @Test
    public void lettersThrowConversionException() {
        try {
            converter.convertFromString(null, new String[]{"abc"}, Double.class);
            fail("非数字应当抛出 TypeConversionException");
        } catch (TypeConversionException expected) {
            assertTrue(true);
        }
    }

    @Test
    public void twoDecimalsThrowConversionException() {
        try {
            converter.convertFromString(null, new String[]{"88.55"}, Double.class);
            fail("超过一位小数应当抛出 TypeConversionException");
        } catch (TypeConversionException expected) {
            assertTrue(true);
        }
    }

    @Test
    public void negativeValueIsConvertedAndLeftToValidator() {
        // 转换器只负责格式，0~100 的范围由校验 XML 报错
        assertEquals(-5.0, (Double) converter.convertFromString(null, new String[]{"-5"}, Double.class), 0.001);
    }

    @Test
    public void convertToStringDropsTrailingZero() {
        assertEquals("90", converter.convertToString(null, 90.0));
        assertEquals("88.5", converter.convertToString(null, 88.5));
        assertEquals("", converter.convertToString(null, null));
    }
}
