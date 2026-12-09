/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package cdm.product.asset.floatingrate.functions;


import cdm.observable.asset.InterestRateIndex;
import cdm.observable.asset.calculatedrate.functions.IndexValueObservation;
import cdm.product.asset.InterestRatePayout;
import cdm.product.asset.RateSpecification;
import cdm.product.asset.calculation.functions.GetNotionalAmountTest;
import cdm.product.asset.floatingrate.FloatingRateSettingDetails;
import cdm.product.common.schedule.CalculationPeriodBase;
import cdm.product.common.schedule.ResetDates;
import com.google.inject.Binder;
import javax.inject.Inject;
import com.rosetta.model.lib.records.Date;
import org.finos.cdm.functions.AbstractFunctionTest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static cdm.observable.asset.calculatedrate.functions.CalculatedRateTestHelper.period;
import static cdm.product.asset.floatingrate.functions.FloatingRateTestHelper.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class DetermineFloatingRateResetTest extends AbstractFunctionTest {

	@Inject
	private DetermineFloatingRateReset func;

	@Override
	protected void bindTestingMocks(Binder binder) {
		binder.bind(IndexValueObservation.class).toInstance(initIndexData(initFro()));
	}

	@Test
	void shouldEvaluateRate() {
		InterestRatePayout interestRatePayout = initInterestPayout(initFro());

		CalculationPeriodBase calcPeriod = period(Date.of(2020, 12, 10), Date.of(2021, 3, 10));
		check(func.evaluate(interestRatePayout, calcPeriod), 0.01, Date.of(2021, 3, 8));

		calcPeriod = period(Date.of(2021, 9, 29), Date.of(2021, 12, 29));
		check(func.evaluate(interestRatePayout, calcPeriod), 0.01, Date.of(2021, 12, 23));
	}

	private void check(FloatingRateSettingDetails result, double expectedRate, Date fixingDate) {
		assertEquals(BigDecimal.valueOf(expectedRate), result.getFloatingRate());
		assertEquals(fixingDate, result.getObservationDate());
	}

	private InterestRatePayout initInterestPayout(InterestRateIndex fro) {
		ResetDates resetDates = initResetDates("GBLO", 3, 2, false);

		return InterestRatePayout.builder()
				.setResetDates(resetDates)
				.setPriceQuantity(GetNotionalAmountTest.initNotionalSchedule())
				.setRateSpecification(RateSpecification.builder()
						.setFloatingRateSpecification(initFloatingRate(fro)).build())
				.build();
	}
}
