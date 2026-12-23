package cdm.base.datetime.functions;

import cdm.base.datetime.BusinessCenters;
import cdm.base.datetime.BusinessDayAdjustments;
import cdm.base.datetime.daycount.DayCountFractionEnum;
import cdm.base.datetime.daycount.functions.DayCountBasis;
import cdm.base.datetime.daycount.functions.YearFraction;
import cdm.base.datetime.daycount.functions.YearFractionForOneDay;
import cdm.product.asset.InterestRatePayout;
import cdm.product.asset.calculation.functions.CalculateYearFraction;
import cdm.product.common.schedule.CalculationPeriod;
import cdm.product.common.schedule.CalculationPeriodBase;
import cdm.base.datetime.CalculationPeriodFrequency;
import cdm.product.common.schedule.functions.PeriodsInYear;
import cdm.product.common.schedule.CalculationPeriodDates;
import com.google.inject.Binder;
import com.rosetta.model.lib.functions.ConditionValidator;
import com.rosetta.model.lib.records.Date;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BusinessDaysBetweenTest extends AbstractFunctionTest {
    private static final List<String> BRAZIL = Collections.singletonList("BRBD");
    private static final Date START = Date.of(2024, 1, 2);
    private static final Date END = Date.of(2025, 1, 2);

    // Weekday holidays for the test interval, matching QuantLib 1.44
    // Brazil(Settlement). Weekends are deliberately not in the fixture:
    // the model's IsWeekend must exclude them itself.
    private static final List<Date> BRAZIL_HOLIDAYS = Arrays.asList(
            Date.of(2024, 1, 1), Date.of(2024, 2, 12), Date.of(2024, 2, 13),
            Date.of(2024, 3, 29), Date.of(2024, 5, 1), Date.of(2024, 5, 30),
            Date.of(2024, 11, 15), Date.of(2024, 11, 20), Date.of(2024, 12, 25),
            Date.of(2025, 1, 1));

    @Inject private BusinessDaysBetween businessDaysBetween;
    @Inject private YearFraction yearFraction;
    @Inject private CalculateYearFraction calculateYearFraction;
    @Inject private DayCountBasis dayCountBasis;
    @Inject private YearFractionForOneDay yearFractionForOneDay;

    @Override
    protected void bindTestingMocks(Binder binder) {
        // PeriodsInYear is an external codeImplementation, unrelated to CAL/252.
        binder.bind(PeriodsInYear.class).toInstance(new PeriodsInYear() {
            @Override
            protected Integer doEvaluate(CalculationPeriodFrequency frequency) {
                return 2;
            }
        });
        binder.bind(BusinessCenterHolidays.class).toInstance(new BusinessCenterHolidays() {
            @Override
            protected List<Date> doEvaluate(String businessCenter) {
                if ("BRBD".equals(businessCenter)) {
                    return BRAZIL_HOLIDAYS;
                }
                if ("TEST".equals(businessCenter)) {
                    return Collections.singletonList(Date.of(2024, 1, 3));
                }
                throw new IllegalArgumentException("Unexpected test calendar: " + businessCenter);
            }
        });
    }

    @Test
    void countsBrazilianBusinessDaysForLeapYear() {
        int count = businessDaysBetween.evaluate(START, END, BRAZIL);
        // 366 calendar days contain 262 weekdays, less 9 weekday holidays.
        assertEquals(253, count);
        assertEquals(253.0 / 252, yearFraction.evaluate(
                DayCountFractionEnum.CAL_252, START, END, null, null, count).doubleValue(), 1e-14);
    }

    @Test
    void excludesHolidayAtStart() {
        assertEquals(1, businessDaysBetween.evaluate(Date.of(2024, 1, 1), Date.of(2024, 1, 3), BRAZIL));
    }

    @Test
    void includesBusinessStartAndExcludesBusinessEnd() {
        assertEquals(1, businessDaysBetween.evaluate(START, Date.of(2024, 1, 3), BRAZIL));
    }

    @Test
    void excludesWeekendsWithoutWeekendEntriesInHolidayData() {
        assertEquals(1, businessDaysBetween.evaluate(Date.of(2024, 1, 5), Date.of(2024, 1, 8), BRAZIL));
        assertEquals(0, businessDaysBetween.evaluate(Date.of(2024, 1, 6), Date.of(2024, 1, 8), BRAZIL));
    }

    @Test
    void zeroLengthPeriodHasZeroFraction() {
        int count = businessDaysBetween.evaluate(START, START, BRAZIL);
        assertEquals(0, count);
        assertEquals(0.0, yearFraction.evaluate(
                DayCountFractionEnum.CAL_252, START, START, null, null, count).doubleValue());
    }

    @Test
    void rejectsReversedDates() {
        assertThrows(ConditionValidator.ConditionException.class,
                () -> businessDaysBetween.evaluate(END, START, BRAZIL));
    }

    @Test
    void rejectsMissingBusinessDayCountForCal252() {
        ConditionValidator.ConditionException exception = assertThrows(ConditionValidator.ConditionException.class,
                () -> yearFraction.evaluate(DayCountFractionEnum.CAL_252, START, END, null, null, null));
        assertEquals("CAL/252 requires an explicit business-day count; calendar days must not be substituted.",
                exception.getMessage());
    }

    @Test
    void otherDayCountsDoNotRequireBusinessDayCount() {
        assertEquals(366.0 / 360, yearFraction.evaluate(
                DayCountFractionEnum.ACT_360, START, END, null, null, null).doubleValue(), 1e-14);
    }

    @Test
    void combinesBusinessCentersWithoutDoubleCountingHolidays() {
        assertEquals(1, businessDaysBetween.evaluate(Date.of(2024, 1, 1), Date.of(2024, 1, 4),
                Arrays.asList("BRBD", "TEST", "BRBD")));
    }

    @Test
    void calculationResolvesReferencedBusinessCentersAndUsesAdjustedDates() {
        BusinessCenters centers = BusinessCenters.builder().addBusinessCenterValue("BRBD").build();
        InterestRatePayout payout = payout(BusinessCenters.builder().setBusinessCentersReferenceValue(centers).build());
        CalculationPeriodBase period = CalculationPeriod.builder()
                .setUnadjustedStartDate(Date.of(2024, 1, 3))
                .setUnadjustedEndDate(END)
                .setAdjustedStartDate(START).setAdjustedEndDate(END).build();
        assertEquals(253.0 / 252, calculateYearFraction.evaluate(
                payout, DayCountFractionEnum.CAL_252, period).doubleValue(), 1e-14);
    }

    @Test
    void calculationDoesNotLoadHolidayDataForOtherConventions() {
        // This calendar would throw if the holiday provider were called.
        InterestRatePayout payout = payout(BusinessCenters.builder().addBusinessCenterValue("UNUSED").build());
        CalculationPeriodBase period = CalculationPeriodBase.builder()
                .setAdjustedStartDate(START).setAdjustedEndDate(END).build();
        assertEquals(366.0 / 360, calculateYearFraction.evaluate(
                payout, DayCountFractionEnum.ACT_360, period).doubleValue(), 1e-14);
    }

    @Test
    void countsThirtyYearPeriodWithoutDeepRecursion() {
        // 10,958 calendar days; the previous recursive definition went one frame deep per day.
        // 7,828 weekdays in [2024-01-02, 2054-01-02), less the 9 weekday holidays in the fixture.
        int count = businessDaysBetween.evaluate(START, Date.of(2054, 1, 2), BRAZIL);
        assertEquals(7819, count);
    }

    @Test
    void calculationRejectsCal252WithoutBusinessCenters() {
        CalculationPeriodBase period = CalculationPeriodBase.builder()
                .setAdjustedStartDate(START).setAdjustedEndDate(END).build();
        InterestRatePayout noCenters = payout(BusinessCenters.builder().build());
        InterestRatePayout noAdjustments = InterestRatePayout.builder()
                .setCalculationPeriodDates(CalculationPeriodDates.builder()).build();
        for (InterestRatePayout payout : Arrays.asList(noCenters, noAdjustments)) {
            ConditionValidator.ConditionException exception = assertThrows(ConditionValidator.ConditionException.class,
                    () -> calculateYearFraction.evaluate(payout, DayCountFractionEnum.CAL_252, period));
            assertEquals("CAL/252 counts business days, so the calculation period dates adjustments must resolve "
                    + "to at least one business center; weekends alone would give a wrong count.", exception.getMessage());
        }
    }

    @Test
    void calculationWithoutBusinessCentersStillWorksForOtherConventions() {
        CalculationPeriodBase period = CalculationPeriodBase.builder()
                .setAdjustedStartDate(START).setAdjustedEndDate(END).build();
        InterestRatePayout noCenters = payout(BusinessCenters.builder().build());
        assertEquals(366.0 / 360, calculateYearFraction.evaluate(
                noCenters, DayCountFractionEnum.ACT_360, period).doubleValue(), 1e-14);
    }

    @Test
    void basisAndOneDayFractionRemainUnchanged() {
        assertEquals(252, dayCountBasis.evaluate(DayCountFractionEnum.CAL_252));
        assertEquals(1.0 / 252, yearFractionForOneDay.evaluate(DayCountFractionEnum.CAL_252).doubleValue(), 1e-14);
    }

    private InterestRatePayout payout(BusinessCenters centers) {
        return InterestRatePayout.builder().setCalculationPeriodDates(CalculationPeriodDates.builder()
                .setCalculationPeriodDatesAdjustments(BusinessDayAdjustments.builder()
                        .setBusinessCenters(centers))).build();
    }
}
