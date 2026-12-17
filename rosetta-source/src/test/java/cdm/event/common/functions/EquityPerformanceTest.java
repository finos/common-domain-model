package cdm.event.common.functions;

import cdm.base.math.FinancialUnitEnum;
import cdm.base.math.NonNegativeQuantitySchedule;
import cdm.base.math.UnitType;
import cdm.event.common.Trade;
import cdm.event.common.TradeState;
import cdm.observable.asset.Price;
import cdm.observable.asset.PriceTypeEnum;
import com.rosetta.model.lib.records.Date;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.inject.Inject;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.finos.cdm.util.ResourcesUtils.getObjectAndResolveReferences;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests EquityPerformance (2018 ISDA CDM Equity Confirmation, Para 75): Rate Of Return times the Equity Notional
 * Amount, where the Equity Notional Amount is the Number Of Securities times the Initial Price (Para 74).
 * <p>
 * The trade is eqs-ex01: 760,400 shares of SHPGY.O at an initial price of 37.44 USD, an Equity Notional Amount of
 * 28,469,376 USD. The valuation date 2002-01-18 is after the first interim valuation date, so the period start
 * price is the trade price.
 */
public class EquityPerformanceTest extends AbstractFunctionTest {

	private static final Date VALUATION_DATE = Date.of(2002, 1, 18);

	@Inject
	private EquityPerformance func;

	private Trade trade;

	@BeforeEach
	void setUpTestData() throws IOException {
		TradeState tradeState = getObjectAndResolveReferences(TradeState.class,
				"ingest/output/fpml-confirmation-to-trade-state/fpml-5-10-products-equity/eqs-ex01-single-underlyer-execution-long-form.json");
		Trade.TradeBuilder builder = tradeState.getTrade().toBuilder();
		builder.getOrCreateProduct().getOrCreateEconomicTerms().getOrCreatePayout(0).getOrCreatePerformancePayout()
				.getOrCreatePriceQuantity()
				.setQuantityScheduleValue(NonNegativeQuantitySchedule.builder()
						.setValue(new BigDecimal("28469376"))
						.setUnit(UnitType.builder().setCurrencyValue("USD")));
		trade = builder.build();
	}

	private static Price sharePrice(String value) {
		return Price.builder()
				.setValue(new BigDecimal(value))
				.setUnit(UnitType.builder().setCurrencyValue("USD"))
				.setPerUnitOf(UnitType.builder().setFinancialUnit(FinancialUnitEnum.SHARE))
				.setPriceType(PriceTypeEnum.ASSET_PRICE)
				.build();
	}

	private void assertPerformance(String expected, String periodEndPrice) {
		BigDecimal result = func.evaluate(trade, sharePrice(periodEndPrice), VALUATION_DATE);
		assertEquals(0, new BigDecimal(expected).compareTo(result.setScale(6, RoundingMode.HALF_UP)),
				() -> "expected " + expected + " but was " + result);
	}

	@Test
	void priceRiseIsAppliedToTheNotionalAtTheInitialPrice() {
		// 37.44 -> 41.184 is +10%: 0.10 * 760,400 * 37.44 = 2,846,937.60.
		// Using the period end price for the notional gives 0.10 * 760,400 * 41.184 = 3,131,631.36.
		assertPerformance("2846937.6", "41.184");
	}

	@Test
	void priceFallIsAppliedToTheNotionalAtTheInitialPrice() {
		// 37.44 -> 33.696 is -10%: -0.10 * 760,400 * 37.44 = -2,846,937.60.
		// Using the period end price for the notional gives -2,562,243.84.
		assertPerformance("-2846937.6", "33.696");
	}

	@Test
	void unchangedPriceGivesZero() {
		assertPerformance("0", "37.44");
	}
}
