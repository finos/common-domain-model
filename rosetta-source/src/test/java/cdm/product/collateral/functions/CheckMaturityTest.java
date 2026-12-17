package cdm.product.collateral.functions;

import cdm.base.datetime.Period;
import cdm.base.datetime.PeriodBound;
import cdm.base.datetime.PeriodEnum;
import cdm.base.datetime.PeriodRange;
import cdm.base.staticdata.asset.common.MaturityTypeEnum;
import cdm.product.collateral.AssetMaturity;
import cdm.product.collateral.EligibilityQuery;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import javax.inject.Inject;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the period bounds in CheckMaturity. A non-inclusive lower bound of 5Y means maturity greater than 5 years.
 */
public class CheckMaturityTest extends AbstractFunctionTest {

	@Inject
	private CheckMaturity func;

	private static PeriodBound years(int multiplier, boolean inclusive) {
		return PeriodBound.builder()
				.setPeriod(Period.builder().setPeriodMultiplier(multiplier).setPeriod(PeriodEnum.Y))
				.setInclusive(inclusive)
				.build();
	}

	private static AssetMaturity range(PeriodBound lowerBound, PeriodBound upperBound) {
		return AssetMaturity.builder()
				.setMaturityType(MaturityTypeEnum.REMAINING_MATURITY)
				.setMaturityRange(PeriodRange.builder().setLowerBound(lowerBound).setUpperBound(upperBound))
				.build();
	}

	private boolean check(AssetMaturity maturityRange, String maturityInYears) {
		return func.evaluate(maturityRange, EligibilityQuery.builder().setMaturity(new BigDecimal(maturityInYears)).build());
	}

	@Test
	void exclusiveLowerBoundAcceptsOnlyLongerMaturities() {
		AssetMaturity moreThanFiveYears = range(years(5, false), null);
		assertTrue(check(moreThanFiveYears, "7"));
		assertFalse(check(moreThanFiveYears, "5"));
		assertFalse(check(moreThanFiveYears, "3"));
	}

	@Test
	void inclusiveLowerBoundAcceptsTheBound() {
		AssetMaturity atLeastFiveYears = range(years(5, true), null);
		assertTrue(check(atLeastFiveYears, "5"));
		assertTrue(check(atLeastFiveYears, "7"));
		assertFalse(check(atLeastFiveYears, "3"));
	}

	@Test
	void exclusiveRangeAcceptsOnlyMaturitiesStrictlyInside() {
		AssetMaturity fiveToTenYears = range(years(5, false), years(10, false));
		assertTrue(check(fiveToTenYears, "7"));
		assertFalse(check(fiveToTenYears, "5"));
		assertFalse(check(fiveToTenYears, "10"));
		assertFalse(check(fiveToTenYears, "3"));
		assertFalse(check(fiveToTenYears, "12"));
	}
}
