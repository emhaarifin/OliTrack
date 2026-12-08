package com.example.olitrack;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

@RunWith(JUnit4.class)
public class OilCalculatorTest {
    private OilCalculator mCalculator;

    @Before
    public void setUp() {
        mCalculator = new OilCalculator();
    }

    @Test
    public void remainingKm_basicFormula() {
        int result = mCalculator.calculateRemainingKm(2000, 1500, 0);
        assertThat(result, is(equalTo(500)));
    }

    @Test
    public void remainingKm_afterAddingTrip() {
        int result = mCalculator.calculateRemainingKm(2000, 1525, 0);
        assertThat(result, is(equalTo(475)));
    }

    @Test
    public void remainingKm_rightAfterOilChange_equalsInterval() {
        int result = mCalculator.calculateRemainingKm(2000, 2025, 2025);
        assertThat(result, is(equalTo(2000)));
    }

    @Test
    public void remainingKm_overdue_isNegative() {
        int result = mCalculator.calculateRemainingKm(2000, 2025, 0);
        assertThat(result, is(equalTo(-25)));
    }

    @Test
    public void nextOilChangeKm_isLastOilChangePlusInterval() {
        int result = mCalculator.calculateNextOilChangeKm(2000, 1500);
        assertThat(result, is(equalTo(3500)));
    }

    @Test
    public void status_moreThan500_isSafe() {
        assertThat(mCalculator.getOilStatus(501), is(equalTo(OilCalculator.STATUS_SAFE)));
    }

    @Test
    public void status_exactly500_isSoon() {
        assertThat(mCalculator.getOilStatus(500), is(equalTo(OilCalculator.STATUS_SOON)));
    }

    @Test
    public void status_1km_isSoon() {
        assertThat(mCalculator.getOilStatus(1), is(equalTo(OilCalculator.STATUS_SOON)));
    }

    @Test
    public void status_zero_isDue() {
        assertThat(mCalculator.getOilStatus(0), is(equalTo(OilCalculator.STATUS_DUE)));
    }

    @Test
    public void status_negative_isDue() {
        assertThat(mCalculator.getOilStatus(-25), is(equalTo(OilCalculator.STATUS_DUE)));
    }

    @Test
    public void validate_empty() {
        assertThat(mCalculator.validateKmInput(""), is(equalTo(OilCalculator.INPUT_EMPTY)));
        assertThat(mCalculator.validateKmInput("   "), is(equalTo(OilCalculator.INPUT_EMPTY)));
    }

    @Test
    public void validate_notNumber() {
        assertThat(mCalculator.validateKmInput("abc"), is(equalTo(OilCalculator.INPUT_NOT_NUMBER)));
        assertThat(mCalculator.validateKmInput("2.5"), is(equalTo(OilCalculator.INPUT_NOT_NUMBER)));
    }

    @Test
    public void validate_zeroOrNegative() {
        assertThat(mCalculator.validateKmInput("0"), is(equalTo(OilCalculator.INPUT_NOT_POSITIVE)));
        assertThat(mCalculator.validateKmInput("-10"), is(equalTo(OilCalculator.INPUT_NOT_POSITIVE)));
    }

    @Test
    public void validate_positiveNumber_isValid() {
        assertThat(mCalculator.validateKmInput("25"), is(equalTo(OilCalculator.INPUT_VALID)));
    }

    @Test
    public void formatKm_usesIndonesianThousandSeparator() {
        assertThat(OilCalculator.formatKm(1525), is(equalTo("1.525 km")));
    }
}
