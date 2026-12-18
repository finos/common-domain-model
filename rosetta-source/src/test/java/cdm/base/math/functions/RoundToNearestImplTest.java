package cdm.base.math.functions;

import cdm.base.math.RoundingModeEnum;
import javax.inject.Inject;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RoundToNearestTest extends AbstractFunctionTest {

	@Inject private RoundToNearest roundToNearest;

	@Test
	void shouldRoundUpToNearest() {
		assertEquals(BigDecimal.valueOf(200), roundToNearest.evaluate(BigDecimal.valueOf(100.01), BigDecimal.valueOf(100), RoundingModeEnum.UP));
		assertEquals(BigDecimal.valueOf(200), roundToNearest.evaluate(BigDecimal.valueOf(199.9), BigDecimal.valueOf(100), RoundingModeEnum.UP));
		assertEquals(BigDecimal.valueOf(123500), roundToNearest.evaluate(BigDecimal.valueOf(123456.789), BigDecimal.valueOf(100), RoundingModeEnum.UP));
		assertEquals(BigDecimal.valueOf(123457.0), roundToNearest.evaluate(BigDecimal.valueOf(123456.789), BigDecimal.valueOf(0.5), RoundingModeEnum.UP));
		assertEquals(BigDecimal.valueOf(-200), roundToNearest.evaluate(BigDecimal.valueOf(-166.5), BigDecimal.valueOf(50), RoundingModeEnum.UP));
	}

	@Test
	void shouldRoundNonTerminatingQuotients() {
		assertEquals(new BigDecimal("1002000"), roundToNearest.evaluate(new BigDecimal("1000001.23"), new BigDecimal("3000"), RoundingModeEnum.UP));
		assertEquals(new BigDecimal("999000"), roundToNearest.evaluate(new BigDecimal("1000001.23"), new BigDecimal("3000"), RoundingModeEnum.DOWN));
		assertEquals(new BigDecimal("-1002000"), roundToNearest.evaluate(new BigDecimal("-1000001.23"), new BigDecimal("3000"), RoundingModeEnum.UP));
		assertEquals(new BigDecimal("-999000"), roundToNearest.evaluate(new BigDecimal("-1000001.23"), new BigDecimal("3000"), RoundingModeEnum.DOWN));
		assertEquals(new BigDecimal("0.09"), roundToNearest.evaluate(new BigDecimal("0.08"), new BigDecimal("0.03"), RoundingModeEnum.UP));
		assertEquals(new BigDecimal("0.06"), roundToNearest.evaluate(new BigDecimal("0.08"), new BigDecimal("0.03"), RoundingModeEnum.DOWN));
	}

	@Test
	void shouldRoundDownToNearest() {
		assertEquals(BigDecimal.valueOf(100), roundToNearest.evaluate(BigDecimal.valueOf(100.01), BigDecimal.valueOf(100), RoundingModeEnum.DOWN));
		assertEquals(BigDecimal.valueOf(100), roundToNearest.evaluate(BigDecimal.valueOf(199.9), BigDecimal.valueOf(100), RoundingModeEnum.DOWN));
		assertEquals(BigDecimal.valueOf(123400), roundToNearest.evaluate(BigDecimal.valueOf(123456.789), BigDecimal.valueOf(100), RoundingModeEnum.DOWN));
		assertEquals(BigDecimal.valueOf(123456.5), roundToNearest.evaluate(BigDecimal.valueOf(123456.789), BigDecimal.valueOf(0.5), RoundingModeEnum.DOWN));
		assertEquals(BigDecimal.valueOf(-150), roundToNearest.evaluate(BigDecimal.valueOf(-166.5), BigDecimal.valueOf(50), RoundingModeEnum.DOWN));
	}
}