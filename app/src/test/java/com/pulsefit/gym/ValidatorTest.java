package com.pulsefit.gym;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ValidatorTest {

    @Test
    public void nameRules() {
        assertNull(Validator.name("Sara Al-Balushi"));
        assertNotNull(Validator.name(""));
        assertNotNull(Validator.name("A1"));
    }

    @Test
    public void phoneRules() {
        assertNull(Validator.phone("91234567"));
        assertNotNull(Validator.phone("12345678"));
        assertNotNull(Validator.phone("9123456"));
    }

    @Test
    public void emailRules() {
        assertNull(Validator.email("member@example.com"));
        assertNotNull(Validator.email("member@example"));
        assertNotNull(Validator.email("member.example.com"));
    }

    @Test
    public void passwordRules() {
        assertNull(Validator.password("letters123"));
        assertNotNull(Validator.password("short1"));
        assertNotNull(Validator.password("onlyletters"));
        assertNull(Validator.confirm("letters123", "letters123"));
        assertNotNull(Validator.confirm("letters123", "letters124"));
    }

    @Test
    public void memberIdRules() {
        assertNull(Validator.memberId("GYM0001"));
        assertNotNull(Validator.memberId("gym0001"));
        assertNotNull(Validator.memberId("GYM1"));
    }

    @Test
    public void monthsRules() {
        assertNull(Validator.months("1"));
        assertNull(Validator.months("24"));
        assertNotNull(Validator.months("0"));
        assertNotNull(Validator.months("25"));
        assertNotNull(Validator.months(""));
    }
}
