package cdm.base.datetime.daycount.functions;

import cdm.base.datetime.daycount.DayCountFractionEnum;
import com.rosetta.model.lib.records.Date;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import javax.inject.Inject;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests YearFraction for 30E/360 (ISDA).
 * <p>
 * 2006 ISDA Definitions 4.16(h) / 2021 ISDA Definitions 4.6.1(viii): D1 is 30 if it is the last day of
 * February or 31; D2 is 30 if it is the last day of February (but not the Termination Date) or 31.
 */
public class YearFraction30E360IsdaTest extends AbstractFunctionTest {

	@Inject
	private YearFraction func;

	private void assertDays(int expectedDays360, Date start, Date end, Date termination) {
		BigDecimal result = func.evaluate(DayCountFractionEnum._30E_360_ISDA, start, end, termination, null);
		BigDecimal expected = BigDecimal.valueOf(expectedDays360).divide(BigDecimal.valueOf(360), 20, java.math.RoundingMode.HALF_UP);
		assertEquals(0, expected.compareTo(result.setScale(20, java.math.RoundingMode.HALF_UP)),
				"expected " + expectedDays360 + "/360 but was " + result);
	}

	@Test
	void startDayShouldBeStartDateDay() {
		// D1 = 15 (not the day of the end date), D2 = 20
		assertDays(35, Date.of(2024, 1, 15), Date.of(2024, 2, 20), Date.of(2030, 1, 15));
	}

	@Test
	void endDayOnTerminationDateIsNotAdjustedUnlessFebruaryLastOr31() {
		// End date 15 Sep is the termination date: D2 stays 15, not 30
		assertDays(180, Date.of(2024, 3, 15), Date.of(2024, 9, 15), Date.of(2024, 9, 15));
	}

	@Test
	void lastDayOfFebruaryOnTerminationDateIsNotAdjusted() {
		// D1 = 30 (31 Aug), D2 = 28 (last day of February but the Termination Date)
		assertDays(178, Date.of(2025, 8, 31), Date.of(2026, 2, 28), Date.of(2026, 2, 28));
	}

	@Test
	void lastDayOfFebruaryNotOnTerminationDateIsAdjusted() {
		// D1 = 30, D2 = 30 (last day of February, not the Termination Date)
		assertDays(180, Date.of(2025, 8, 31), Date.of(2026, 2, 28), Date.of(2030, 8, 31));
	}

	@Test
	void lastDayOfFebruaryWithoutTerminationDateIsAdjusted() {
		assertDays(180, Date.of(2025, 8, 31), Date.of(2026, 2, 28), null);
	}
}
