package com.kmu.score.util;

import org.junit.Test;
import org.mindrot.jbcrypt.BCrypt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * 密码处理的单元测试：
 * 1. 同一明文两次加密结果不同（随机盐）；
 * 2. 正确密码校验通过，错一位失败；
 * 3. 库中存的必须是 BCrypt 密文前缀，不是明文。
 */
public class PasswordHashTest {

    private static final String INIT_PASSWORD = "123456";

    @Test
    public void samePasswordProducesDifferentHashes() {
        String h1 = BCrypt.hashpw(INIT_PASSWORD, BCrypt.gensalt());
        String h2 = BCrypt.hashpw(INIT_PASSWORD, BCrypt.gensalt());
        assertNotEquals(h1, h2);
    }

    @Test
    public void hashHasBcryptPrefixAndCost() {
        String hash = BCrypt.hashpw(INIT_PASSWORD, BCrypt.gensalt());
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(hash.length() == 60);
        assertFalse(hash.contains(INIT_PASSWORD));
    }

    @Test
    public void correctPasswordPassesCheck() {
        String hash = BCrypt.hashpw(INIT_PASSWORD, BCrypt.gensalt());
        assertTrue(BCrypt.checkpw(INIT_PASSWORD, hash));
    }

    @Test
    public void wrongPasswordFailsCheck() {
        String hash = BCrypt.hashpw(INIT_PASSWORD, BCrypt.gensalt());
        assertFalse(BCrypt.checkpw("1234567", hash));
        assertFalse(BCrypt.checkpw("", hash));
    }

    @Test
    public void defaultCostIsTen() {
        String hash = BCrypt.hashpw(INIT_PASSWORD, BCrypt.gensalt());
        assertEquals("10", hash.split("\\$")[2]);
    }
}
