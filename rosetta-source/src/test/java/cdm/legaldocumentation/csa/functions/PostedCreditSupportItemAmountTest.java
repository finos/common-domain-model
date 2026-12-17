package cdm.legaldocumentation.csa.functions;

import cdm.base.math.UnitType;
import cdm.legaldocumentation.csa.PostedCreditSupportItem;
import cdm.observable.asset.Money;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import javax.inject.Inject;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests PostedCreditSupportItemAmount: Value = cash or security value
 * * (1 - (haircut + FX haircut + additional haircut)) - disputed value.
 */
public class PostedCreditSupportItemAmountTest extends AbstractFunctionTest {

	@Inject
	private PostedCreditSupportItemAmount func;

	private static Money usd(String amount) {
		return Money.builder()
				.setUnit(UnitType.builder().setCurrencyValue("USD"))
				.setValue(new BigDecimal(amount))
				.build();
	}

	private static PostedCreditSupportItem item(String haircut, String fxHaircut, String additionalHaircut, String disputed) {
		return PostedCreditSupportItem.builder()
				.setCashOrSecurityValue(usd("100000000"))
				.setHaircutPercentage(new BigDecimal(haircut))
				.setFxHaircutPercentage(new BigDecimal(fxHaircut))
				.setAdditionalHaircutPercentage(new BigDecimal(additionalHaircut))
				.setDisputedCashOrSecurityValue(usd(disputed))
				.build();
	}

	private void assertAmount(String expected, PostedCreditSupportItem postedItem) {
		Money result = func.evaluate(postedItem, "USD");
		assertEquals(0, new BigDecimal(expected).compareTo(result.getValue()),
				() -> "expected " + expected + " but was " + result.getValue());
		assertEquals("USD", result.getUnit().getCurrency().getValue());
	}

	@Test
	void appliesEachHaircutOnce() {
		// 100,000,000 * (1 - (0.02 + 0.08 + 0.01)) = 89,000,000.
		// Reading the FX haircut in place of the additional haircut gives 82,000,000.
		assertAmount("89000000", item("0.02", "0.08", "0.01", "0"));
	}

	@Test
	void additionalHaircutIsNotReplacedByFxHaircut() {
		// No FX haircut: only the 2% haircut and the 1% additional haircut apply (97,000,000, not 98,000,000).
		assertAmount("97000000", item("0.02", "0", "0.01", "0"));
	}

	@Test
	void disputedValueIsDeductedAfterHaircuts() {
		// 100,000,000 * (1 - 0.11) - 5,000,000 = 84,000,000.
		assertAmount("84000000", item("0.02", "0.08", "0.01", "5000000"));
	}
}
