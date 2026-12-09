/*
 * Copyright 2021 FINOS and CDM Participants
 * SPDX-License-Identifier: Apache-2.0 AND Community-Spec-1.0
 */
package cdm.observable.asset.fro.functions;

import cdm.observable.asset.InterestRateIndex;
import cdm.observable.asset.calculatedrate.functions.IndexValueObservation;
import com.rosetta.model.lib.records.Date;

import java.math.BigDecimal;

/**
 * Empty data provider that can be overridden in any implementing system.
 *
 * See test data provider: cdm.observable.asset.fro.functions.IndexValueObservationTestDataProviderImpl
 */
public class IndexValueObservationEmptyDataProvider extends IndexValueObservation {
	@Override
	protected BigDecimal doEvaluate(Date observationDate, InterestRateIndex index) {
		throw new UnsupportedOperationException("IndexValueObservation not implemented");
	}
}
